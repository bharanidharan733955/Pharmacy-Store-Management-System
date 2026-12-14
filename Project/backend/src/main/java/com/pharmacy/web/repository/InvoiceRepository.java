package com.pharmacy.web.repository;

import com.pharmacy.web.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, String> {
    Optional<InvoiceEntity> findByInvoiceIdIgnoreCase(String invoiceId);
}
