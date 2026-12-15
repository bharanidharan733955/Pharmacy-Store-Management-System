package com.pharmacy.web.repository;

import com.pharmacy.web.entity.AuditLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {
    List<AuditLogEntity> findByUsernameIgnoreCaseOrderByIdDesc(String username);
    List<AuditLogEntity> findAllByOrderByIdDesc();
    Page<AuditLogEntity> findAllByOrderByIdDesc(Pageable pageable);
}
