package com.pharmacy.web.repository;

import com.pharmacy.web.entity.MedicineEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicineRepository extends JpaRepository<MedicineEntity, String> {
    Optional<MedicineEntity> findByIdIgnoreCase(String id);
}
