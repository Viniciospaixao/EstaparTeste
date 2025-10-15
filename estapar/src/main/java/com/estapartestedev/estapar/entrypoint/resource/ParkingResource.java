package com.estapartestedev.estapar.entrypoint.resource;

import com.estapartestedev.estapar.core.dto.ParkingEventDTO;
import com.estapartestedev.estapar.core.dto.RevenueRequestDTO;
import com.estapartestedev.estapar.core.dto.RevenueResponseDTO;
import com.estapartestedev.estapar.core.service.ParkingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class ParkingResource {

    private final ParkingService parkingService;

    public ParkingResource(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(@RequestBody ParkingEventDTO event) {
        try {
            switch (event.getEventType()) {
                case "ENTRY" -> parkingService.handleEntry(event);
                case "PARKED" -> parkingService.handleParked(event);
                case "EXIT" -> parkingService.handleExit(event);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Erro ao processar evento", e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/revenue")
    public ResponseEntity<RevenueResponseDTO> getRevenue(@RequestBody RevenueRequestDTO request) {
        return ResponseEntity.ok(parkingService.getRevenue(request));
    }

}
