package com.pharmacy.web.repository;

import com.pharmacy.web.entity.PurchaseRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequestEntity, String> {
}
