import java.nio.file.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Verifies all 3 Java Stream pipelines and all 3 SQL reports (both initial buggy drafts
 * and corrected versions) against a deterministic dataset of known answers.
 */
public class Day23VerificationRunner {

    public static void main(String[] args) throws Exception {
        StringBuilder log = new StringBuilder();
        log.append("====================================================================\n");
        log.append("   DAY 23: STREAM PIPELINES & SQL REPORTS VERIFICATION LOG\n");
        log.append("====================================================================\n");

        verifyStreamPipelines(log);
        verifySqlReports(log);

        String output = log.toString();
        System.out.println(output);
        Files.writeString(Path.of("VERIFICATION_LOG.txt"), output);
    }

    private static void verifyStreamPipelines(StringBuilder log) {
        log.append("\n--- PART 1: JAVA STREAM PIPELINES (KNOWN TEST DATASET) ---\n");

        List<StreamPipelines.SaleLine> sales = List.of(
                new StreamPipelines.SaleLine("O1", "Paracetamol",  "Analgesic",     3, 300.0, "COMPLETED"),
                new StreamPipelines.SaleLine("O1", "Paracetamol",  "Analgesic",     3, 300.0, "COMPLETED"),
                new StreamPipelines.SaleLine("O2", "Amoxicillin",  "Antibiotic",    2, 250.0, "COMPLETED"),
                new StreamPipelines.SaleLine("O3", "Cetirizine",   "Antihistamine", 3, 200.0, "COMPLETED"),
                new StreamPipelines.SaleLine("O3", "Cetirizine",   "Antihistamine", 3, 200.0, "COMPLETED"),
                new StreamPipelines.SaleLine("O4", "Cefixime",     "Antibiotic",    1, 900.0, "COMPLETED"),
                new StreamPipelines.SaleLine("O5", "Paracetamol",  "Analgesic",     3, 300.0, "CANCELLED"),
                new StreamPipelines.SaleLine("O6", "Vitamin D3",   "Vitamin",       1, 600.0, "CANCELLED")
        );

        LocalDate refDate = LocalDate.of(2026, 12, 11);
        List<StreamPipelines.BatchStock> batches = List.of(
                new StreamPipelines.BatchStock("B1", "Paracetamol",  LocalDate.of(2027, 6, 1),  50),
                new StreamPipelines.BatchStock("B2", "Amoxicillin",  LocalDate.of(2026, 12, 1), 40),
                new StreamPipelines.BatchStock("B3", "Cetirizine",   LocalDate.of(2026, 12, 11), 10),
                new StreamPipelines.BatchStock("B4", "Azithromycin", LocalDate.of(2027, 1, 10), 15),
                new StreamPipelines.BatchStock("B5", "Vitamin C",    LocalDate.of(2026, 12, 20), 0)
        );

        // Stream 1 check
        Map<String, Double> expectedRev = new TreeMap<>(Map.of(
                "Analgesic", 1800.0,
                "Antibiotic", 1400.0,
                "Antihistamine", 1200.0
        ));
        Map<String, Double> buggyRev = StreamPipelines.netRevenueByCategory_InitialDraft(sales);
        Map<String, Double> fixedRev = StreamPipelines.netRevenueByCategory_Corrected(sales);
        logMismatch(log, "Stream 1 (Initial Draft)", expectedRev, buggyRev);
        assertMatch(log, "Stream 1 (Corrected)", expectedRev, fixedRev);

        // Stream 2 check
        List<String> expectedExp = List.of("Azithromycin", "Cetirizine");
        List<String> buggyExp = StreamPipelines.expiringWithin30Days_InitialDraft(batches, refDate);
        List<String> fixedExp = StreamPipelines.expiringWithin30Days_Corrected(batches, refDate);
        logMismatch(log, "Stream 2 (Initial Draft)", expectedExp, buggyExp);
        assertMatch(log, "Stream 2 (Corrected)", expectedExp, fixedExp);

        // Stream 3 check
        List<String> expectedTop2 = List.of("Cefixime", "Paracetamol");
        List<String> buggyTop2 = StreamPipelines.topMedicinesByAvgLineValue_InitialDraft(sales, 2);
        List<String> fixedTop2 = StreamPipelines.topMedicinesByAvgLineValue_Corrected(sales, 2);
        logMismatch(log, "Stream 3 (Initial Draft)", expectedTop2, buggyTop2);
        assertMatch(log, "Stream 3 (Corrected)", expectedTop2, fixedTop2);
    }

    private static void verifySqlReports(StringBuilder log) throws Exception {
        log.append("\n--- PART 2: SQL REPORTS (H2 MODE=MySQL KNOWN DATASET) ---\n");
        String seedSql = Files.readString(Path.of("sql", "01_test_schema_and_known_data.sql"));
        List<String> buggyQueries = extractSelects(Files.readString(Path.of("sql", "02_buggy_copilot_sql.sql")));
        List<String> fixedQueries = extractSelects(Files.readString(Path.of("sql", "03_corrected_sql_reports.sql")));

        try (Connection conn = DriverManager.getConnection("jdbc:h2:mem:day23;MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
             Statement st = conn.createStatement()) {
            for (String stmt : splitStatements(seedSql)) {
                String upper = stmt.trim().toUpperCase(Locale.ROOT);
                if (upper.startsWith("CREATE DATABASE") || upper.startsWith("USE ")) continue;
                st.execute(stmt);
            }

            // Expected SQL Report 1: 5 customers with exact counts and totals
            List<String> expectedSql1 = List.of(
                    "101|Aarav Sharma|2|2500.00",
                    "102|Priya Menon|1|1200.00",
                    "103|Rohan Verma|0|0.00",
                    "104|Sneha Nair|0|0.00",
                    "105|Vikram Rao|0|0.00"
            );
            // Expected SQL Report 2: Categories with avg order spend > 1000.00
            List<String> expectedSql2 = List.of(
                    "Analgesic|1500.00",
                    "Antihistamine|1200.00"
            );
            // Expected SQL Report 3: Reorder alert medicines on 2026-12-11
            List<String> expectedSql3 = List.of(
                    "M102|Amoxicillin 250mg|0|20",
                    "M103|Cetirizine 10mg|10|25",
                    "M104|Vitamin D3 60K|0|15"
            );

            List<List<String>> expectedAll = List.of(expectedSql1, expectedSql2, expectedSql3);
            for (int i = 0; i < 3; i++) {
                List<String> buggyRows = runQueryRows(st, buggyQueries.get(i));
                List<String> fixedRows = runQueryRows(st, fixedQueries.get(i));
                logMismatch(log, "SQL Report " + (i + 1) + " (Initial Draft)", expectedAll.get(i), buggyRows);
                assertMatch(log, "SQL Report " + (i + 1) + " (Corrected)", expectedAll.get(i), fixedRows);
            }
        }
    }

    private static List<String> runQueryRows(Statement st, String sql) throws SQLException {
        List<String> rows = new ArrayList<>();
        try (ResultSet rs = st.executeQuery(sql)) {
            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                List<String> vals = new ArrayList<>();
                for (int c = 1; c <= cols; c++) vals.add(String.valueOf(rs.getObject(c)));
                rows.add(String.join("|", vals));
            }
        }
        return rows;
    }

    private static void logMismatch(StringBuilder log, String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) {
            throw new AssertionError(label + " unexpectedly matched expected output!");
        }
        log.append(String.format("CAUGHT ERROR [%s]:%n  Expected: %s%n  Actual  : %s%n", label, expected, actual));
    }

    private static void assertMatch(StringBuilder log, String label, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(label + " failed verification! Expected=" + expected + ", Actual=" + actual);
        }
        log.append(String.format("PASS [%s] -> %s%n", label, actual));
    }

    private static List<String> extractSelects(String sql) {
        return splitStatements(sql).stream()
                .filter(s -> s.trim().toUpperCase(Locale.ROOT).startsWith("SELECT"))
                .toList();
    }

    private static List<String> splitStatements(String sql) {
        StringBuilder cleaned = new StringBuilder();
        for (String line : sql.split("\r?\n")) {
            if (!line.trim().startsWith("--")) cleaned.append(line).append("\n");
        }
        List<String> out = new ArrayList<>();
        for (String part : cleaned.toString().split(";")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) out.add(trimmed);
        }
        return out;
    }
}
