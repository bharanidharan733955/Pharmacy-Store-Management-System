import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Day 23: Initial Copilot-generated Stream pipelines (with logged defects)
 * alongside their verified, corrected implementations.
 */
public final class StreamPipelines {

    public record SaleLine(String orderId, String medicineName, String category, int quantity, double unitPrice, String status) {
        public double lineTotal() {
            return quantity * unitPrice;
        }
    }

    public record BatchStock(String batchId, String medicineName, LocalDate expiryDate, int quantity) {}

    private StreamPipelines() {}

    // -------------------------------------------------------------------------
    // PIPELINE 1: Net Revenue per Category (Excluding CANCELLED orders)
    // -------------------------------------------------------------------------

    /**
     * Initial Copilot draft bug: omits CANCELLED order status filter.
     */
    public static Map<String, Double> netRevenueByCategory_InitialDraft(List<SaleLine> lines) {
        return lines.stream()
                .collect(Collectors.groupingBy(
                        SaleLine::category,
                        TreeMap::new,
                        Collectors.summingDouble(SaleLine::lineTotal)
                ));
    }

    public static Map<String, Double> netRevenueByCategory_Corrected(List<SaleLine> lines) {
        return lines.stream()
                .filter(line -> !"CANCELLED".equalsIgnoreCase(line.status()))
                .collect(Collectors.groupingBy(
                        SaleLine::category,
                        TreeMap::new,
                        Collectors.summingDouble(SaleLine::lineTotal)
                ));
    }

    // -------------------------------------------------------------------------
    // PIPELINE 2: Expiring Saleable Batches Within [refDate, refDate + 30 days]
    // -------------------------------------------------------------------------

    /**
     * Initial Copilot draft bug: uses strict isAfter/isBefore (misses today and day 30)
     * and omits quantity > 0 check.
     */
    public static List<String> expiringWithin30Days_InitialDraft(List<BatchStock> batches, LocalDate refDate) {
        LocalDate end = refDate.plusDays(30);
        return batches.stream()
                .filter(b -> b.expiryDate().isAfter(refDate) && b.expiryDate().isBefore(end))
                .map(BatchStock::medicineName)
                .distinct()
                .sorted()
                .toList();
    }

    public static List<String> expiringWithin30Days_Corrected(List<BatchStock> batches, LocalDate refDate) {
        LocalDate end = refDate.plusDays(30);
        return batches.stream()
                .filter(b -> b.quantity() > 0)
                .filter(b -> !b.expiryDate().isBefore(refDate) && !b.expiryDate().isAfter(end))
                .map(BatchStock::medicineName)
                .distinct()
                .sorted()
                .toList();
    }

    // -------------------------------------------------------------------------
    // PIPELINE 3: Top-N Medicines by Average COMPLETED Line Value (Tie-Break A-Z)
    // -------------------------------------------------------------------------

    /**
     * Initial Copilot draft bug: averages unitPrice instead of lineTotal,
     * ignores COMPLETED filter, and lacks alphabetical tie-breaker.
     */
    public static List<String> topMedicinesByAvgLineValue_InitialDraft(List<SaleLine> lines, int limit) {
        return lines.stream()
                .collect(Collectors.groupingBy(
                        SaleLine::medicineName,
                        Collectors.averagingDouble(SaleLine::unitPrice)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();
    }

    public static List<String> topMedicinesByAvgLineValue_Corrected(List<SaleLine> lines, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return lines.stream()
                .filter(line -> "COMPLETED".equalsIgnoreCase(line.status()))
                .collect(Collectors.groupingBy(
                        SaleLine::medicineName,
                        Collectors.averagingDouble(SaleLine::lineTotal)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .toList();
    }
}
