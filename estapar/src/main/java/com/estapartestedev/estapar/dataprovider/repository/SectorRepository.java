package com.estapartestedev.estapar.dataprovider.repository;

import com.estapartestedev.estapar.core.model.Sector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectorRepository extends JpaRepository<Sector, String> {
}
