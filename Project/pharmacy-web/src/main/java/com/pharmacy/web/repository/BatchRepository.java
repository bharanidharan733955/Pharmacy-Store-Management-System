package com.pharmacy.web.repository;

import com.pharmacy.web.entity.BatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BatchRepository extends JpaRepository<BatchEntity, String> {
    List<BatchEntity> findByMedicineIdIgnoreCase(String medicineId);
    Optional<BatchEntity> findByBatchNumberIgnoreCase(String batchNumber);
    List<BatchEntity> findByQuarantinedFalseOrderByExpiryDateAsc();
    List<BatchEntity> findByQuarantinedTrue();
}
