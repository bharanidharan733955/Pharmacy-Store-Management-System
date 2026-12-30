package com.pharmacy.web.config;

import com.pharmacy.web.repository.BatchRepository;
import com.pharmacy.web.repository.MedicineRepository;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom Spring Boot Actuator HealthIndicator verifying database accessibility
 * and exposing non-sensitive operational catalog counts to authorized callers.
 */
@Component("pharmacy")
public class PharmacyHealthIndicator implements HealthIndicator {

    private final MedicineRepository medicineRepository;
    private final BatchRepository batchRepository;

    public PharmacyHealthIndicator(MedicineRepository medicineRepository, BatchRepository batchRepository) {
        this.medicineRepository = medicineRepository;
        this.batchRepository = batchRepository;
    }

    @Override
    public Health health() {
        try {
            long medicineCount = medicineRepository.count();
            long batchCount = batchRepository.count();
            return Health.up()
                    .withDetail("catalogMedicines", medicineCount)
                    .withDetail("inventoryBatches", batchCount)
                    .build();
        } catch (Exception ex) {
            return Health.down(ex)
                    .withDetail("reason", "Unable to query pharmacy database repositories")
                    .build();
        }
    }
}
