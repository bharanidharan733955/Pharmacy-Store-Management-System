package com.pharmacy.web.repository;

import com.pharmacy.web.entity.PurchaseLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseLogRepository extends JpaRepository<PurchaseLogEntity, String> {
    List<PurchaseLogEntity> findByBatchNumberIgnoreCaseAndApprovalStatusIgnoreCase(String batchNumber, String approvalStatus);
}
