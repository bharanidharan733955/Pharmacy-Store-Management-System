package com.pharmacy.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharmacy.web.dto.AuthRequest;
import com.pharmacy.web.dto.CreateInvoiceRequest;
import com.pharmacy.web.dto.CreateSupplierRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityAndExceptionHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Test 8: Validation failures return the expected structured error")
    @WithMockUser(username = "cashier", roles = {"CASHIER"})
    public void testValidationFailuresReturnStructuredError() throws Exception {
        // Quantity <= 0 and empty medicine ID violates bean validation
        CreateInvoiceRequest invalidRequest = new CreateInvoiceRequest("", -5, null, null);

        mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.correlationId", notNullValue()))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    @DisplayName("Test 9a: Unauthenticated access returns HTTP 401 with structured JSON")
    public void testUnauthenticatedAccessReturns401() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.correlationId", notNullValue()));
    }

    @Test
    @DisplayName("Test 9b: Role-protected APIs reject unauthorized access with HTTP 403")
    @WithMockUser(username = "cashier", roles = {"CASHIER"})
    public void testCashierForbiddenFromAdminDashboard() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.errorCode").value("FORBIDDEN"))
                .andExpect(jsonPath("$.correlationId", notNullValue()));
    }

    @Test
    @DisplayName("Test 9c: Cashier forbidden from supplier creation")
    @WithMockUser(username = "cashier", roles = {"CASHIER"})
    public void testCashierForbiddenFromSupplierCreation() throws Exception {
        CreateSupplierRequest request = new CreateSupplierRequest("S999", "Illegal Supplies", "Bad Actor", "0000000000");

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.errorCode").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("Test 9d: Admin can access Admin dashboard")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testAdminCanAccessAdminDashboard() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalActiveMedicines", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.stockUnitMeasure", notNullValue()));
    }

    @Test
    @DisplayName("Test 9e: Pharmacist can access Pharmacist dashboard")
    @WithMockUser(username = "pharmacist", roles = {"PHARMACIST"})
    public void testPharmacistCanAccessPharmacistDashboard() throws Exception {
        mockMvc.perform(get("/api/dashboard/pharmacist?threshold=25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCatalogMedicines", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.lowStockThreshold").value(25));
    }

    @Test
    @DisplayName("Test 9f: Admin can access sales and inventory reports endpoint")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testAdminCanAccessReports() throws Exception {
        mockMvc.perform(get("/api/dashboard/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMedicines", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.categoryStock", notNullValue()));
    }

    @Test
    @DisplayName("Test 9g: Pharmacist can inspect and quarantine expired batches")
    @WithMockUser(username = "pharmacist", roles = {"PHARMACIST"})
    public void testPharmacistCanQuarantineExpiredBatches() throws Exception {
        mockMvc.perform(get("/api/batches/expired"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/batches/quarantine"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quarantinedCount", greaterThanOrEqualTo(0)));
    }

    @Test
    @DisplayName("Test 9h: Pharmacist can view suppliers and record stock reconciliation, but cannot deactivate medicine or refund")
    @WithMockUser(username = "pharmacist", roles = {"PHARMACIST"})
    public void testPharmacistRBACBoundaries() throws Exception {
        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/medicines/M101/deactivate"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/invoices/INV-1001/refund"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/audit"))
                .andExpect(status().isForbidden());

        String adjBody = "{\"batchNumber\":\"B2026-A\",\"adjustmentType\":\"RECONCILE\",\"quantityDelta\":-1,\"reason\":\"Count variance\"}";
        mockMvc.perform(post("/api/batches/adjustments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adjBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("Test 9i: Cashier can create multi-item GST cart invoice and is blocked from batches, cancel, and staff endpoints")
    @WithMockUser(username = "cashier", roles = {"CASHIER"})
    public void testCashierCartGstAndRestrictions() throws Exception {
        mockMvc.perform(get("/api/batches"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/invoices/INV-1001/cancel"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/staff"))
                .andExpect(status().isForbidden());

        String cartJson = "{\"items\":[{\"medicineId\":\"M101\",\"quantity\":2}],\"paymentMethod\":\"UPI\"}";
        mockMvc.perform(post("/api/invoices/cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cartJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentMethod").value("UPI"))
                .andExpect(jsonPath("$.gstAmount", greaterThan(0.0)))
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @DisplayName("Test 9j: Admin can manage staff, authorize adjustments, and inspect audit logs")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    public void testAdminStaffAndAuditFlow() throws Exception {
        String staffBody = "{\"username\":\"cashier2\",\"password\":\"pass123\",\"fullName\":\"Sam Cashier\",\"role\":\"CASHIER\"}";
        mockMvc.perform(post("/api/admin/staff")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staffBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("cashier2"))
                .andExpect(jsonPath("$.role").value("CASHIER"));

        mockMvc.perform(get("/api/admin/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(post("/api/batches/adjustments/ADJ-1001/authorize?approved=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    @DisplayName("Test 9k: Admin creates purchase order in WAITING state and only Pharmacist checks items to mark RECEIVED")
    public void testPurchaseOrderCreationAndPharmacistCheckboxReceipt() throws Exception {
        String orderBody = "{\"supplierId\":\"S101\",\"items\":[{\"medicineId\":\"M101\",\"quantity\":25},{\"medicineId\":\"M102\",\"quantity\":15}]}";

        // Pharmacist cannot create purchase orders
        mockMvc.perform(post("/api/batches/purchase-orders")
                        .with(user("pharmacist").roles("PHARMACIST"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody))
                .andExpect(status().isForbidden());

        // Admin creates purchase order -> WAITING (0/2 received)
        String createdJson = mockMvc.perform(post("/api/batches/purchase-orders")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.receivedCount").value(0))
                .andReturn()
                .getResponse()
                .getContentAsString();

        var createdNode = objectMapper.readTree(createdJson);
        String orderId = createdNode.get("orderId").asText();
        long item1Id = createdNode.get("items").get(0).get("itemId").asLong();
        long item2Id = createdNode.get("items").get(1).get("itemId").asLong();

        // Admin can view the order & checkboxes, but CANNOT toggle receipt checkbox
        mockMvc.perform(get("/api/batches/purchase-orders")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(orderId));

        mockMvc.perform(patch("/api/batches/purchase-orders/" + orderId + "/items/" + item1Id + "/receive")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"received\":true}"))
                .andExpect(status().isForbidden());

        // Pharmacist checks item 1 -> status remains WAITING (1/2)
        mockMvc.perform(patch("/api/batches/purchase-orders/" + orderId + "/items/" + item1Id + "/receive")
                        .with(user("pharmacist").roles("PHARMACIST"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"received\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.receivedCount").value(1));

        // Pharmacist checks item 2 -> all items checked, but status stays WAITING until confirmation
        mockMvc.perform(patch("/api/batches/purchase-orders/" + orderId + "/items/" + item2Id + "/receive")
                        .with(user("pharmacist").roles("PHARMACIST"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"received\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.receivedCount").value(2))
                .andExpect(jsonPath("$.allItemsChecked").value(true));

        // Admin cannot confirm receipt -> 403 Forbidden
        mockMvc.perform(post("/api/batches/purchase-orders/" + orderId + "/confirm-received")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());

        // Pharmacist confirms receipt -> status transitions to RECEIVED
        mockMvc.perform(post("/api/batches/purchase-orders/" + orderId + "/confirm-received")
                        .with(user("pharmacist").roles("PHARMACIST")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.receivedCount").value(2));
    }

    @Test
    @DisplayName("Test 9l: Pharmacist declares batch expired and only Admin moves declared batch to return")
    public void testExpiryDeclarationByPharmacistAndReturnByAdmin() throws Exception {
        // Admin cannot declare batch expired
        mockMvc.perform(post("/api/batches/B2025-X/declare-expired")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());

        // Admin cannot move active batch to return before Pharmacist declares it expired
        mockMvc.perform(post("/api/batches/B2025-X/move-to-return")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isConflict());

        // Pharmacist declares B2025-X expired
        mockMvc.perform(post("/api/batches/B2025-X/declare-expired")
                        .with(user("pharmacist").roles("PHARMACIST")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiryDisposition").value("DECLARED_EXPIRED"))
                .andExpect(jsonPath("$.quarantined").value(true));

        // Pharmacist cannot move batch to return
        mockMvc.perform(post("/api/batches/B2025-X/move-to-return")
                        .with(user("pharmacist").roles("PHARMACIST")))
                .andExpect(status().isForbidden());

        // Admin moves declared batch to return
        mockMvc.perform(post("/api/batches/B2025-X/move-to-return")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiryDisposition").value("MOVED_TO_RETURN"))
                .andExpect(jsonPath("$.returnedQuantity", greaterThan(0)))
                .andExpect(jsonPath("$.quantity").value(0));
    }
}
