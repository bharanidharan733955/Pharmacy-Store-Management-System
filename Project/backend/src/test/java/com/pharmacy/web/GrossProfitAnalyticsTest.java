package com.pharmacy.web;

import com.pharmacy.web.dto.CartInvoiceRequest;
import com.pharmacy.web.dto.CreateMedicineRequest;
import com.pharmacy.web.dto.CreatePurchaseOrderRequest;
import com.pharmacy.web.dto.PartialRefundRequest;
import com.pharmacy.web.dto.PurchaseEntryRequest;
import com.pharmacy.web.dto.ReceiveOrderItemRequest;
import com.pharmacy.web.entity.BatchEntity;
import com.pharmacy.web.entity.PurchaseLogEntity;
import com.pharmacy.web.repository.BatchRepository;
import com.pharmacy.web.repository.InvoiceRepository;
import com.pharmacy.web.repository.PurchaseLogRepository;
import com.pharmacy.web.service.PharmacyWebService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class GrossProfitAnalyticsTest {

    @Autowired
    private PharmacyWebService pharmacyWebService;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private PurchaseLogRepository purchaseLogRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private MockMvc mockMvc;

    private String createTestMedicine(String id, String name, String category, double price, double gstPct) {
        CreateMedicineRequest req = new CreateMedicineRequest();
        req.setId(id);
        req.setName(name);
        req.setCategory(category);
        req.setUnitPrice(price);
        req.setRequiresPrescription(false);
        req.setGstPercent(gstPct);
        pharmacyWebService.addMedicine(req);
        return id;
    }

    private void recordApprovedPurchase(String medId, String batchNumber, int qty, double unitCost, LocalDate expiry) {
        PurchaseEntryRequest req = new PurchaseEntryRequest();
        req.setSupplierId("S101");
        req.setMedicineId(medId);
        req.setBatchNumber(batchNumber);
        req.setQuantity(qty);
        req.setUnitCost(unitCost);
        req.setExpiryDate(expiry);
        req.setRequiresApproval(false);
        pharmacyWebService.recordPurchase(req);
    }

    private Map<String, Object> sellCart(String medId, int qty, String batchNumber) {
        CartInvoiceRequest.CartLineItem line = new CartInvoiceRequest.CartLineItem();
        line.setMedicineId(medId);
        line.setQuantity(qty);
        line.setBatchNumber(batchNumber);
        CartInvoiceRequest req = new CartInvoiceRequest();
        req.setPaymentMethod("CASH");
        req.setItems(List.of(line));
        return pharmacyWebService.createCartInvoice(req);
    }

    private Map<String, Object> getMedicineProfitRow(Map<String, Object> report, String medId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = (List<Map<String, Object>>) report.get("medicineProfit");
        return rows.stream()
                .filter(r -> medId.equalsIgnoreCase(String.valueOf(r.get("medicineId"))))
                .findFirst()
                .orElse(null);
    }

    @Test
    @DisplayName("1. Normal paid invoice calculates exact Net Sales (excl GST), COGS, Gross Profit, and Margin %")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testNormalPaidInvoice() throws Exception {
        String medId = createTestMedicine("M-GP-01", "Ibuprofen 400mg", "Analgesic", 100.00, 12.0);
        recordApprovedPurchase(medId, "B-GP-01", 50, 60.00, LocalDate.now().plusMonths(12));

        // Sell 10 units @ 100 (Net Sales = 1000.00, GST = 120.00, COGS = 600.00, Gross Profit = 400.00)
        sellCart(medId, 10, "B-GP-01");

        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(new BigDecimal("1000.00"), report.get("totalNetSales"));
        assertEquals(new BigDecimal("600.00"), report.get("totalCOGS"));
        assertEquals(new BigDecimal("400.00"), report.get("grossProfit"));
        assertEquals(new BigDecimal("40.00"), report.get("grossMarginPercentage"));
        assertEquals(new BigDecimal("120.00"), report.get("totalGstCollected"));
        assertEquals(0L, ((Number) report.get("missingCostRecordsCount")).longValue());

        mockMvc.perform(get("/api/dashboard/reports").param("medicineId", medId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalNetSales").value(1000.0))
                .andExpect(jsonPath("$.totalCOGS").value(600.0))
                .andExpect(jsonPath("$.grossProfit").value(400.0))
                .andExpect(jsonPath("$.grossMarginPercentage").value(40.0));
    }

    @Test
    @DisplayName("2. Two batches with different purchase costs allocate FEFO COGS accurately")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testTwoBatchesDifferentCosts() {
        String medId = createTestMedicine("M-GP-02", "Azithromycin 500mg", "Antibiotic", 100.00, 12.0);
        // Earlier expiry batch costs 40, later expiry batch costs 70
        recordApprovedPurchase(medId, "B-GP-02A", 5, 40.00, LocalDate.now().plusMonths(2));
        recordApprovedPurchase(medId, "B-GP-02B", 10, 70.00, LocalDate.now().plusMonths(10));

        // FEFO sells 5 from B-GP-02A (5*40=200) and 3 from B-GP-02B (3*70=210) -> COGS = 410.00
        sellCart(medId, 8, null);

        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(new BigDecimal("800.00"), report.get("totalNetSales"));
        assertEquals(new BigDecimal("410.00"), report.get("totalCOGS"));
        assertEquals(new BigDecimal("390.00"), report.get("grossProfit"));
    }

    @Test
    @DisplayName("3. Partial batch sales only include COGS for sold units, not unsold inventory")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testPartialBatchSalesExcludesUnsoldInventory() {
        String medId = createTestMedicine("M-GP-03", "Metformin 500mg", "Diabetes", 50.00, 12.0);
        // Purchase 100 units @ 20 = 2000 purchase spend, sell only 10 units -> COGS must be 200, not 2000
        recordApprovedPurchase(medId, "B-GP-03", 100, 20.00, LocalDate.now().plusMonths(12));
        sellCart(medId, 10, "B-GP-03");

        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(new BigDecimal("500.00"), report.get("totalNetSales"));
        assertEquals(new BigDecimal("200.00"), report.get("totalCOGS"));
        assertEquals(new BigDecimal("300.00"), report.get("grossProfit"));
    }

    @Test
    @DisplayName("4. Full invoice cancellation excludes revenue & COGS and restores batch stock")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testFullInvoiceCancellation() {
        String medId = createTestMedicine("M-GP-04", "Atorvastatin 10mg", "Cardiac", 80.00, 12.0);
        recordApprovedPurchase(medId, "B-GP-04", 20, 30.00, LocalDate.now().plusMonths(12));

        Map<String, Object> inv = sellCart(medId, 5, "B-GP-04");
        pharmacyWebService.cancelOrRefundInvoice(String.valueOf(inv.get("invoiceId")), "CANCELLED", "Customer cancelled");

        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(new BigDecimal("0.00"), report.get("totalNetSales"));
        assertEquals(new BigDecimal("0.00"), report.get("totalCOGS"));
        assertEquals(new BigDecimal("0.00"), report.get("grossProfit"));
        assertEquals(20, batchRepository.findByBatchNumberIgnoreCase("B-GP-04").orElseThrow().getQuantity());
    }

    @Test
    @DisplayName("5. Full refund excludes revenue & COGS and restores batch stock without double counting")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testFullRefund() {
        String medId = createTestMedicine("M-GP-05", "Losartan 50mg", "Cardiac", 90.00, 12.0);
        recordApprovedPurchase(medId, "B-GP-05", 25, 45.00, LocalDate.now().plusMonths(12));

        Map<String, Object> inv = sellCart(medId, 10, "B-GP-05");
        pharmacyWebService.cancelOrRefundInvoice(String.valueOf(inv.get("invoiceId")), "REFUNDED", "Full return");

        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(new BigDecimal("0.00"), report.get("totalNetSales"));
        assertEquals(new BigDecimal("0.00"), report.get("totalCOGS"));
        assertEquals(new BigDecimal("0.00"), report.get("grossProfit"));
        assertEquals(25, batchRepository.findByBatchNumberIgnoreCase("B-GP-05").orElseThrow().getQuantity());
    }

    @Test
    @DisplayName("6 & 7. Partial refund and returned stock reverse proportional revenue & COGS and restock once")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testPartialRefundAndReturnedStock() {
        String medId = createTestMedicine("M-GP-06", "Omeprazole 20mg", "Gastro", 100.00, 12.0);
        recordApprovedPurchase(medId, "B-GP-06", 30, 60.00, LocalDate.now().plusMonths(12));

        // Sell 10 units -> 20 left in stock
        Map<String, Object> inv = sellCart(medId, 10, "B-GP-06");
        String invoiceId = String.valueOf(inv.get("invoiceId"));

        // Return 4 units back to inventory
        PartialRefundRequest.ReturnLine line = new PartialRefundRequest.ReturnLine();
        line.setMedicineId(medId);
        line.setBatchNumber("B-GP-06");
        line.setReturnQuantity(4);
        PartialRefundRequest refundReq = new PartialRefundRequest();
        refundReq.setReason("Partial strip return");
        refundReq.setRestockReturned(true);
        refundReq.setItems(List.of(line));

        Map<String, Object> refunded = pharmacyWebService.partialRefundInvoice(invoiceId, refundReq);
        assertEquals("PARTIALLY_REFUNDED", refunded.get("status"));
        assertEquals(24, batchRepository.findByBatchNumberIgnoreCase("B-GP-06").orElseThrow().getQuantity());

        // Remaining net sold = 6 units -> Net Sales = 600.00, COGS = 6*60 = 360.00, Gross Profit = 240.00
        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(new BigDecimal("600.00"), report.get("totalNetSales"));
        assertEquals(new BigDecimal("360.00"), report.get("totalCOGS"));
        assertEquals(new BigDecimal("240.00"), report.get("grossProfit"));

        // Now cancel/refund the remaining 6 units -> must only restore 6 units (total 30), not 10!
        pharmacyWebService.cancelOrRefundInvoice(invoiceId, "REFUNDED", "Remaining returned");
        assertEquals(30, batchRepository.findByBatchNumberIgnoreCase("B-GP-06").orElseThrow().getQuantity());
    }

    @Test
    @DisplayName("8. Medicine selling price changes after sale do not alter historical Net Sales or Gross Profit")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testMedicinePriceChangeAfterSaleDoesNotAlterHistory() {
        String medId = createTestMedicine("M-GP-08", "Pantoprazole 40mg", "Gastro", 100.00, 12.0);
        recordApprovedPurchase(medId, "B-GP-08", 20, 50.00, LocalDate.now().plusMonths(12));

        // Sell 5 units @ 100 -> Net Sales = 500, COGS = 250, Gross Profit = 250
        sellCart(medId, 5, "B-GP-08");

        // Update medicine selling price to 200.00
        CreateMedicineRequest updateReq = new CreateMedicineRequest();
        updateReq.setName("Pantoprazole 40mg");
        updateReq.setCategory("Gastro");
        updateReq.setUnitPrice(200.00);
        updateReq.setRequiresPrescription(false);
        updateReq.setGstPercent(12.0);
        pharmacyWebService.updateMedicine(medId, updateReq);

        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(new BigDecimal("500.00"), report.get("totalNetSales"));
        assertEquals(new BigDecimal("250.00"), report.get("totalCOGS"));
        assertEquals(new BigDecimal("250.00"), report.get("grossProfit"));
    }

    @Test
    @DisplayName("9. Missing historical purchase cost is flagged via missingCostRecordsCount instead of assuming zero")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testMissingHistoricalPurchaseCostIsFlagged() {
        String medId = createTestMedicine("M-GP-09", "Legacy Syrup", "General", 120.00, 12.0);
        // Batch exists without any PurchaseLogEntity cost record
        batchRepository.save(new BatchEntity("B-GP-09-NOCOST", medId, LocalDate.now().plusMonths(6), 15, false));

        sellCart(medId, 3, "B-GP-09-NOCOST");

        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(1L, ((Number) report.get("missingCostRecordsCount")).longValue());
        Map<String, Object> row = getMedicineProfitRow(report, medId);
        assertNotNull(row);
        assertEquals(Boolean.TRUE, row.get("costMissing"));
    }

    @Test
    @DisplayName("10. Multiple purchase receipts for the same batch compute weighted-average historical cost cleanly")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testMultiplePurchaseReceiptsForSameBatch() {
        String medId = createTestMedicine("M-GP-10", "Cetirizine Plus", "Antihistamine", 50.00, 12.0);
        // Receipt 1: 10 units @ 10.00
        recordApprovedPurchase(medId, "B-GP-10-MULTI", 10, 10.00, LocalDate.now().plusMonths(12));
        // Receipt 2 for SAME batch: 10 units @ 20.00 (weighted avg = 15.00)
        BatchEntity existingBatch = batchRepository.findByBatchNumberIgnoreCase("B-GP-10-MULTI").orElseThrow();
        existingBatch.setQuantity(existingBatch.getQuantity() + 10);
        batchRepository.save(existingBatch);

        PurchaseLogEntity receipt2 = new PurchaseLogEntity(
                "PUR-MULTI-2", "S101", "Apex Pharma Dist", medId, "Cetirizine Plus",
                "B-GP-10-MULTI", 10, LocalDate.now().plusMonths(12).toString(), "2026-12-16 09:00:00"
        );
        receipt2.setUnitCost(20.00);
        receipt2.setApprovalStatus("APPROVED");
        purchaseLogRepository.save(receipt2);

        // Sell 4 units -> unitCostAtSale = 15.0000 -> COGS = 60.00, Net Sales = 200.00, Gross Profit = 140.00
        sellCart(medId, 4, "B-GP-10-MULTI");

        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(new BigDecimal("200.00"), report.get("totalNetSales"));
        assertEquals(new BigDecimal("60.00"), report.get("totalCOGS"));
        assertEquals(new BigDecimal("140.00"), report.get("grossProfit"));
    }

    @Test
    @DisplayName("11. Admin alters medicine Profit % at any time and orders without entering unit price")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testAdminAltersMedicineProfitPercentageAnyTime() {
        String medId = createTestMedicine("M-GP-11", "Vitamin D3 60K", "Supplement", 100.00, 12.0);
        recordApprovedPurchase(medId, "B-GP-11-INIT", 10, 80.00, LocalDate.now().plusMonths(12));

        // Admin alters medicine profit % to 50% -> retail price becomes 80 * 1.50 = 120.00
        Map<String, Object> updatedMed = pharmacyWebService.updateMedicineProfitPercentage(medId, 50.0);
        assertEquals(50.0, ((Number) updatedMed.get("profitPercentage")).doubleValue(), 0.001);
        assertEquals(120.00, pharmacyWebService.getMedicineById(medId).getUnitPrice(), 0.001);

        // Admin places a purchase order WITHOUT entering unitCost
        CreatePurchaseOrderRequest.OrderLineItem line = new CreatePurchaseOrderRequest.OrderLineItem();
        line.setMedicineId(medId);
        line.setQuantity(10);

        CreatePurchaseOrderRequest poReq = new CreatePurchaseOrderRequest();
        poReq.setSupplierId("S101");
        poReq.setItems(List.of(line));

        Map<String, Object> createdPo = pharmacyWebService.createPurchaseOrder(poReq);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> poItems = (List<Map<String, Object>>) createdPo.get("items");
        Long itemId = ((Number) poItems.get(0).get("itemId")).longValue();

        ReceiveOrderItemRequest receiveReq = new ReceiveOrderItemRequest();
        receiveReq.setReceived(true);
        receiveReq.setBatchNumber("B-GP-11-PO");
        receiveReq.setExpiryDate(LocalDate.now().plusMonths(12));
        pharmacyWebService.togglePurchaseOrderItemReceipt(String.valueOf(createdPo.get("orderId")), itemId, receiveReq);

        // Sell 5 units from B-GP-11-PO -> Net Sales = 5 * 120 = 600.00, derived COGS = 5 * 80 = 400.00, Gross Profit = 200.00
        sellCart(medId, 5, "B-GP-11-PO");
        Map<String, Object> report = pharmacyWebService.getSalesAndInventoryReport(null, null, null, medId);
        assertEquals(new BigDecimal("600.00"), report.get("totalNetSales"));
        assertEquals(new BigDecimal("400.00"), report.get("totalCOGS"));
        assertEquals(new BigDecimal("200.00"), report.get("grossProfit"));
    }
}
