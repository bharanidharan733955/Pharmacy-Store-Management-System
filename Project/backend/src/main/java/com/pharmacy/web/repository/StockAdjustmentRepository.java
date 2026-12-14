package com.pharmacy.web.repository;

import com.pharmacy.web.entity.StockAdjustmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockAdjustmentRepository extends JpaRepository<StockAdjustmentEntity, String> {
    List<StockAdjustmentEntity> findAllByOrderByCreatedAtDesc();
}
