package com.pharmacy.web.repository;

import com.pharmacy.web.entity.InvoiceItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItemEntity, Long> {
    List<InvoiceItemEntity> findByInvoice_InvoiceIdIgnoreCase(String invoiceId);
}
