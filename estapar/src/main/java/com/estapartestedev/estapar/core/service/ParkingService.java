package com.estapartestedev.estapar.core.service;


import com.estapartestedev.estapar.core.dto.GarageConfigDTO;
import com.estapartestedev.estapar.core.dto.ParkingEventDTO;
import com.estapartestedev.estapar.core.dto.RevenueRequestDTO;
import com.estapartestedev.estapar.core.dto.RevenueResponseDTO;
import com.estapartestedev.estapar.core.enums.ParkingStatus;
import com.estapartestedev.estapar.core.exception.ParkingFullException;
import com.estapartestedev.estapar.core.model.ParkingRecord;
import com.estapartestedev.estapar.core.model.ParkingSpot;
import com.estapartestedev.estapar.core.model.Sector;
import com.estapartestedev.estapar.dataprovider.repository.ParkingRecordRepository;
import com.estapartestedev.estapar.dataprovider.repository.ParkingSpotRepository;
import com.estapartestedev.estapar.dataprovider.repository.SectorRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

@Service
@Slf4j
public class ParkingService {
    private final SectorRepository sectorRepository;
    private final ParkingSpotRepository spotRepository;
    private final ParkingRecordRepository recordRepository;
    private final RestTemplate restTemplate;

    @Value("${simulator.api.url}")
    private String simulatorApiUrl;

    public ParkingService(
            SectorRepository sectorRepository,
            ParkingSpotRepository spotRepository,
            ParkingRecordRepository recordRepository,
            RestTemplate restTemplate) {
        this.sectorRepository = sectorRepository;
        this.spotRepository = spotRepository;
        this.recordRepository = recordRepository;
        this.restTemplate = restTemplate;
    }


    @PostConstruct
    public void init() {
        try {
            String apiUrl = simulatorApiUrl + "/garage";
            GarageConfigDTO config = restTemplate.getForObject(apiUrl, GarageConfigDTO.class);
            if (config != null) {
                saveGarageConfig(config);
                log.info("Configuração inicial da garagem carregada com sucesso");
            }
        } catch (Exception e) {
            log.warn("Erro ao carregar configuração do simulador. Usando dados de teste...");

        }
    }

//    private void createTestData() {
//
//        Sector sector = new Sector();
//        sector.setName("A");
//        sector.setBasePrice(new BigDecimal("10.00"));
//        sector.setMaxCapacity(10);
//        sector.setCurrentOccupancy(0);
//        sectorRepository.save(sector);
//
//
//        ParkingSpot spot1 = new ParkingSpot();
//        spot1.setId(1L);
//        spot1.setSector("A");
//        spot1.setLat(-23.550520);
//        spot1.setLng(-46.633308);
//        spot1.setOccupied(false);
//        spotRepository.save(spot1);
//    }

    public void handleEntry(ParkingEventDTO event) {
        Sector sector = findAvailableSector();
        if (sector == null) {
            throw new ParkingFullException("Estacionamento lotado");
        }

        BigDecimal price = calculateDynamicPrice(sector);

        ParkingRecord record = new ParkingRecord();
        record.setLicensePlate(event.getLicensePlate());
        record.setEntryTime(event.getEntryTime());
        record.setSector(sector.getName());
        record.setAppliedRate(price);
        record.setStatus(ParkingStatus.ENTRY);

        recordRepository.save(record);
        updateSectorOccupancy(sector.getName(), 1);
    }

    public void handleParked(ParkingEventDTO event) {
        ParkingRecord record = findActiveRecord(event.getLicensePlate());
        record.setStatus(ParkingStatus.PARKED);

        ParkingSpot spot = findNearestSpot(event.getLat(), event.getLng());
        spot.setOccupied(true);

        spotRepository.save(spot);
        recordRepository.save(record);
    }

    public void handleExit(ParkingEventDTO event) {
        ParkingRecord record = findActiveRecord(event.getLicensePlate());
        record.setExitTime(event.getExitTime());
        record.setPrice(calculateFinalPrice(record));
        record.setStatus(ParkingStatus.EXIT);

        recordRepository.save(record);
        updateSectorOccupancy(record.getSector(), -1);
    }

    public RevenueResponseDTO getRevenue(RevenueRequestDTO request) {
        BigDecimal amount = recordRepository.sumRevenueByDateAndSector(
                request.getDate(), request.getSector());

        return new RevenueResponseDTO(amount, "BRL", LocalDateTime.now());
    }

    private BigDecimal calculateDynamicPrice(Sector sector) {
        double occupancyRate = sector.getOccupancyRate();
        BigDecimal basePrice = sector.getBasePrice();

        if (occupancyRate < 0.25) return basePrice.multiply(new BigDecimal("0.90"));
        if (occupancyRate < 0.50) return basePrice;
        if (occupancyRate < 0.75) return basePrice.multiply(new BigDecimal("1.10"));
        return basePrice.multiply(new BigDecimal("1.25"));
    }

    private BigDecimal calculateFinalPrice(ParkingRecord record) {
        long minutes = ChronoUnit.MINUTES.between(record.getEntryTime(), record.getExitTime());
        if (minutes <= 30) return BigDecimal.ZERO;

        long hours = (long) Math.ceil(minutes / 60.0);
        return record.getAppliedRate().multiply(BigDecimal.valueOf(hours));
    }
    private void saveGarageConfig(GarageConfigDTO config) {
        // Salva setores
        config.getGarage().forEach(sectorDTO -> {
            Sector sector = new Sector();
            sector.setName(sectorDTO.getSector());
            sector.setBasePrice(sectorDTO.getBasePrice());
            sector.setMaxCapacity(sectorDTO.getMax_capacity());
            sector.setCurrentOccupancy(0);
            sectorRepository.save(sector);
        });

        // Salva vagas
        config.getSpots().forEach(spotDTO -> {
            ParkingSpot spot = new ParkingSpot();
            spot.setId(spotDTO.getId());
            spot.setSector(spotDTO.getSector());
            spot.setLat(spotDTO.getLat());
            spot.setLng(spotDTO.getLng());
            spot.setOccupied(false);
            spotRepository.save(spot);
        });
    }

    private Sector findAvailableSector() {
        return sectorRepository.findAll().stream()
                .filter(sector -> sector.getCurrentOccupancy() < sector.getMaxCapacity())
                .findFirst()
                .orElse(null);
    }

    private void updateSectorOccupancy(String sectorName, int delta) {
        Sector sector = sectorRepository.findById(sectorName)
                .orElseThrow(() -> new RuntimeException("Setor não encontrado"));
        sector.setCurrentOccupancy(sector.getCurrentOccupancy() + delta);
        sectorRepository.save(sector);
    }

    private ParkingRecord findActiveRecord(String licensePlate) {
        return recordRepository.findByLicensePlateAndStatusNot(licensePlate, ParkingStatus.EXIT)
                .orElseThrow(() -> new RuntimeException("Registro ativo não encontrado"));
    }

    private ParkingSpot findNearestSpot(Double lat, Double lng) {
        return spotRepository.findAll().stream()
                .filter(spot -> !spot.isOccupied())
                .min(Comparator.comparingDouble(spot ->
                        calculateDistance(lat, lng, spot.getLat(), spot.getLng())))
                .orElseThrow(() -> new RuntimeException("Nenhuma vaga disponível"));
    }

    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        // Implementação simplificada da distância euclidiana
        return Math.sqrt(Math.pow(lat2 - lat1, 2) + Math.pow(lng2 - lng1, 2));
    }

}