package com.pharmacy.web.repository;

import com.pharmacy.web.entity.PurchaseLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseLogRepository extends JpaRepository<PurchaseLogEntity, String> {
}
