package com.estapartestedev.estapar.dataprovider.repository;

import com.estapartestedev.estapar.core.enums.ParkingStatus;
import com.estapartestedev.estapar.core.model.ParkingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ParkingRecordRepository extends JpaRepository<ParkingRecord, Long> {
    @Query("""
    SELECT COALESCE(SUM(p.price), 0)
    FROM ParkingRecord p
    WHERE CAST(p.exitTime AS date) = :date
      AND p.sector = :sector
    """)
    BigDecimal sumRevenueByDateAndSector(LocalDate date, String sector);

    Optional<ParkingRecord> findByLicensePlateAndStatusNot(String licensePlate, ParkingStatus status);
}