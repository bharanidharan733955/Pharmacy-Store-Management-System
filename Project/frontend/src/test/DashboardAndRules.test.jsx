import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import App from '../App';
import { api, ApiError } from '../services/api';
import { ErrorBoundary } from '../components/common/ErrorBoundary';

describe('Frontend Role Dashboards, Business Rules & Navigation Recovery Tests', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.restoreAllMocks();
  });

  // Helper to set authenticated user in localStorage
  const setAuthUser = (username, role, fullName) => {
    localStorage.setItem('pharmacy_token', 'mock-valid-jwt-token');
    localStorage.setItem(
      'pharmacy_user',
      JSON.stringify({
        username,
        role,
        fullName,
        permissions: ['ALL'],
      })
    );
  };

  it('Test 1: ADMIN sees the Admin dashboard and permitted menu', async () => {
    setAuthUser('admin', 'ADMIN', 'Dr. Alice Morgan');

    vi.spyOn(api, 'getAdminDashboard').mockResolvedValue({
      totalActiveMedicines: 10,
      totalSuppliers: 5,
      totalAvailableStock: 500,
      stockUnitMeasure: 'Units (Tablets / Bottles)',
      medicinesExpiringWithin30Days: 2,
      todaySalesTotal: 1550.0,
      todayInvoiceCount: 8,
      recentPurchases: [],
      recentInvoices: [],
      quickActions: ['Manage Medicines', 'Manage Suppliers'],
    });

    render(<App />);

    // Admin Dashboard is rendered
    await waitFor(() => {
      expect(screen.getByTestId('admin-dashboard')).toBeInTheDocument();
    });

    // Permitted Admin Menu items
    expect(screen.getByTestId('menu-item-dashboard')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-medicines')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-suppliers')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-purchases')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-reports')).toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-billing')).not.toBeInTheDocument();

    // Verify stock measure unit is clearly defined
    expect(screen.getByText(/Units \(Tablets \/ Bottles\)/i)).toBeInTheDocument();
  });

  it('Test 2: PHARMACIST sees the Pharmacist dashboard and permitted menu', async () => {
    setAuthUser('pharmacist', 'PHARMACIST', 'John Doe');

    vi.spyOn(api, 'getPharmacistDashboard').mockResolvedValue({
      totalCatalogMedicines: 12,
      lowStockThreshold: 20,
      lowStockMedicines: [],
      batchesExpiringWithin30Days: [],
      expiredBatchesRequiringAttention: [],
      totalSaleableStock: 450,
      totalQuarantinedExpiredStock: 30,
      recentPurchases: [],
      quickActions: ['Record Incoming Purchase'],
    });

    render(<App />);

    await waitFor(() => {
      expect(screen.getByTestId('pharmacist-dashboard')).toBeInTheDocument();
    });

    // Pharmacist permitted menu items
    expect(screen.getByTestId('menu-item-dashboard')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-medicines')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-purchases')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-expiry')).toBeInTheDocument();

    // Pharmacist sees read-only Suppliers menu, and must NOT see Admin-only menus
    expect(screen.getByTestId('menu-item-suppliers')).toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-reports')).not.toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-staff')).not.toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-audit')).not.toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-billing')).not.toBeInTheDocument();
  });

  it('Test 3: CASHIER sees the Cashier dashboard and permitted menu', async () => {
    setAuthUser('cashier', 'CASHIER', 'Emily Watson');

    vi.spyOn(api, 'getCashierDashboard').mockResolvedValue({
      todaySalesTotal: 450.0,
      todayInvoiceCount: 3,
      recentInvoices: [],
      quickSearchMedicines: [
        { id: 'M101', name: 'Paracetamol 500mg', category: 'Analgesic', unitPrice: 15.5, requiresPrescription: false },
      ],
      quickActions: ['Start New Bill'],
    });

    render(<App />);

    await waitFor(() => {
      expect(screen.getByTestId('cashier-dashboard')).toBeInTheDocument();
    });

    // Cashier permitted menus (Dashboard already hosts POS Billing, so duplicate POS Billing link is hidden)
    expect(screen.getByTestId('menu-item-dashboard')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-medicines')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-invoices')).toBeInTheDocument();

    // Cashier must NOT see duplicate POS Billing or admin/pharmacist menus
    expect(screen.queryByTestId('menu-item-billing')).not.toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-suppliers')).not.toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-purchases')).not.toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-reports')).not.toBeInTheDocument();
  });

  it('Test 4: An expired-stock error is shown without hiding the menu', async () => {
    setAuthUser('cashier', 'CASHIER', 'Emily Watson');

    vi.spyOn(api, 'getCashierDashboard').mockResolvedValue({
      todaySalesTotal: 0,
      todayInvoiceCount: 0,
      recentInvoices: [],
      quickSearchMedicines: [
        { id: 'M103', name: 'Cetirizine 10mg', category: 'Antihistamine', unitPrice: 12.0, requiresPrescription: false },
      ],
      quickActions: [],
    });

    // Simulate backend throwing EXPIRED_BATCH error on billing attempt
    vi.spyOn(api, 'createInvoice').mockRejectedValue(
      new ApiError(
        409,
        'EXPIRED_BATCH',
        "Cannot dispense expired medicine. Batch 'B2024-EXP' for medicine 'M103' expired on 2026-10-02."
      )
    );

    render(<App />);

    await waitFor(() => {
      expect(screen.getByTestId('cashier-dashboard')).toBeInTheDocument();
    });

    // Open Billing Modal
    fireEvent.click(screen.getByTestId('cashier-start-bill-btn'));
    expect(screen.getByTestId('billing-modal')).toBeInTheDocument();

    // Set batch to expired batch and submit
    fireEvent.change(screen.getByTestId('billing-batch-input'), {
      target: { value: 'B2024-EXP' },
    });
    fireEvent.click(screen.getByTestId('billing-submit-btn'));

    // Wait for business rule error banner
    await waitFor(() => {
      const errorBanner = screen.getByTestId('billing-error-banner');
      expect(errorBanner).toBeInTheDocument();
      expect(errorBanner).toHaveTextContent(/Cannot dispense expired medicine/i);
      expect(errorBanner).toHaveTextContent('EXPIRED_BATCH');
    });

    // CRITICAL: Sidebar and navigation must remain visible and fully functional!
    expect(screen.getByTestId('sidebar')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-dashboard')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-invoices')).toBeInTheDocument();
  });

  it('Test 5: A missing-prescription error is shown without hiding the menu', async () => {
    setAuthUser('cashier', 'CASHIER', 'Emily Watson');

    vi.spyOn(api, 'getCashierDashboard').mockResolvedValue({
      todaySalesTotal: 0,
      todayInvoiceCount: 0,
      recentInvoices: [],
      quickSearchMedicines: [
        { id: 'M102', name: 'Amoxicillin 250mg', category: 'Antibiotic', unitPrice: 45.0, requiresPrescription: true },
      ],
      quickActions: [],
    });

    // Simulate backend rejecting sale due to missing prescription reference
    vi.spyOn(api, 'createInvoice').mockRejectedValue(
      new ApiError(
        409,
        'PRESCRIPTION_REFERENCE_REQUIRED',
        "Medicine 'Amoxicillin 250mg' (M102) is a scheduled drug requiring a valid doctor prescription reference."
      )
    );

    render(<App />);

    await waitFor(() => {
      expect(screen.getByTestId('cashier-dashboard')).toBeInTheDocument();
    });

    // Click Bill Item on M102
    fireEvent.click(screen.getByTestId('bill-med-btn-M102'));
    expect(screen.getByTestId('billing-modal')).toBeInTheDocument();

    // Submit without prescription reference
    fireEvent.click(screen.getByTestId('billing-submit-btn'));

    // Error must appear in both banner and inline validation
    await waitFor(() => {
      const errorBanner = screen.getByTestId('billing-error-banner');
      expect(errorBanner).toBeInTheDocument();
      expect(errorBanner).toHaveTextContent('PRESCRIPTION_REFERENCE_REQUIRED');
      expect(screen.getByTestId('prescription-inline-error')).toBeInTheDocument();
    });

    // CRITICAL: Sidebar and navigation remain visible!
    expect(screen.getByTestId('sidebar')).toBeInTheDocument();
    expect(screen.getByTestId('menu-item-invoices')).toBeInTheDocument();
  });

  it('Test 6: A failed API request clears the loading state and allows retry', async () => {
    setAuthUser('admin', 'ADMIN', 'Dr. Alice Morgan');

    const apiSpy = vi
      .spyOn(api, 'getAdminDashboard')
      .mockRejectedValueOnce(new ApiError(500, 'INTERNAL_SERVER_ERROR', 'Database connection timeout.'))
      .mockResolvedValueOnce({
        totalActiveMedicines: 8,
        totalSuppliers: 3,
        totalAvailableStock: 300,
        stockUnitMeasure: 'Units (Tablets / Bottles)',
        medicinesExpiringWithin30Days: 1,
        todaySalesTotal: 800.0,
        todayInvoiceCount: 4,
        recentPurchases: [],
        recentInvoices: [],
        quickActions: [],
      });

    render(<App />);

    // 1. Loading state should appear and then clear
    await waitFor(() => {
      expect(screen.queryByTestId('loading-spinner')).not.toBeInTheDocument();
      expect(screen.getByTestId('error-banner')).toBeInTheDocument();
    });

    // 2. Refresh button is re-enabled (not permanently loading or disabled)
    const refreshBtn = screen.getByTestId('admin-refresh-btn');
    expect(refreshBtn).not.toBeDisabled();

    // 3. Retry option works
    const retryBtn = screen.getByTestId('error-retry-btn');
    fireEvent.click(retryBtn);

    // 4. Successful recovery after retry
    await waitFor(() => {
      expect(screen.queryByTestId('error-banner')).not.toBeInTheDocument();
      expect(screen.getByText('300 Units')).toBeInTheDocument();
    });
  });

  it('Test 7: A dashboard widget error does not crash the complete dashboard', () => {
    const ProblematicWidget = () => {
      throw new Error('Crash inside isolated chart widget');
    };

    render(
      <div>
        <div data-testid="dashboard-header">Main Dashboard Header</div>
        <ErrorBoundary title="Widget Error">
          <ProblematicWidget />
        </ErrorBoundary>
        <div data-testid="dashboard-footer">Operational Navigation & Controls</div>
      </div>
    );

    // The header and footer outside the error boundary remain fully operational!
    expect(screen.getByTestId('dashboard-header')).toBeInTheDocument();
    expect(screen.getByTestId('dashboard-footer')).toBeInTheDocument();
    expect(screen.getByTestId('error-boundary-fallback')).toBeInTheDocument();
    expect(screen.getByText(/Crash inside isolated chart widget/i)).toBeInTheDocument();
  });

  it('Test 8: Pharmacist can open Expiry Management and quarantine expired batches', async () => {
    setAuthUser('pharmacist', 'PHARMACIST', 'John Doe');

    vi.spyOn(api, 'getPharmacistDashboard').mockResolvedValue({
      totalCatalogMedicines: 4,
      lowStockThreshold: 20,
      lowStockMedicines: [],
      batchesExpiringWithin30Days: [],
      expiredBatchesRequiringAttention: [],
      totalSaleableStock: 400,
      totalQuarantinedExpiredStock: 30,
      recentPurchases: [],
      quickActions: [],
    });

    vi.spyOn(api, 'getBatches').mockResolvedValue([
      { batchNumber: 'B2024-EXP', medicineId: 'M103', expiryDate: '2025-01-01', quantity: 30 },
    ]);

    const quarantineSpy = vi.spyOn(api, 'quarantineExpiredBatches').mockResolvedValue({
      quarantinedCount: 1,
      quarantinedUnits: 30,
      batches: [],
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('pharmacist-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-expiry'));

    await waitFor(() => {
      expect(screen.getByTestId('expiry-management-page')).toBeInTheDocument();
      expect(screen.getByText('B2024-EXP')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('quarantine-expired-btn'));

    await waitFor(() => {
      expect(quarantineSpy).toHaveBeenCalledTimes(1);
    });
  });

  it('Test 9: Admin can open Sales & Inventory Reports page', async () => {
    setAuthUser('admin', 'ADMIN', 'Dr. Alice Morgan');

    vi.spyOn(api, 'getAdminDashboard').mockResolvedValue({
      totalActiveMedicines: 4,
      totalSuppliers: 2,
      totalAvailableStock: 400,
      stockUnitMeasure: 'Units (Tablets / Bottles)',
      medicinesExpiringWithin30Days: 0,
      todaySalesTotal: 155.0,
      todayInvoiceCount: 1,
      recentPurchases: [],
      recentInvoices: [],
      quickActions: [],
    });

    vi.spyOn(api, 'getReports').mockResolvedValue({
      totalRevenue: 1550.0,
      totalInvoices: 5,
      totalPurchases: 2,
      totalMedicines: 4,
      totalSuppliers: 2,
      saleableUnits: 480,
      expiredUnits: 30,
      categoryStock: { Analgesic: 200, Antibiotic: 280 },
      recentInvoices: [],
      recentPurchases: [],
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('admin-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-reports'));

    await waitFor(() => {
      expect(screen.getByTestId('reports-page')).toBeInTheDocument();
      expect(screen.getByText('Analgesic')).toBeInTheDocument();
      expect(screen.getByText('200 units')).toBeInTheDocument();
      expect(screen.getByText('280 units')).toBeInTheDocument();
    });
  });

  it('Test 10: Admin can navigate to Staff Management and Audit Logs pages', async () => {
    setAuthUser('admin', 'ADMIN', 'Dr. Alice Morgan');

    vi.spyOn(api, 'getAdminDashboard').mockResolvedValue({
      totalActiveMedicines: 4,
      totalSuppliers: 2,
      totalAvailableStock: 400,
      stockUnitMeasure: 'Units',
      lowStockMedicineCount: 1,
      stockValuation: 8000,
      pendingApprovalsCount: 1,
      medicinesExpiringWithin30Days: 0,
      todaySalesTotal: 155.0,
      todayInvoiceCount: 1,
      recentPurchases: [],
      recentInvoices: [],
      quickActions: [],
    });

    vi.spyOn(api, 'getStaff').mockResolvedValue([
      {
        username: 'admin',
        fullName: 'Dr. Alice Morgan',
        role: 'ADMIN',
        active: true,
        permissions: ['STAFF_MANAGE'],
      },
    ]);

    vi.spyOn(api, 'getStaffActivity').mockResolvedValue({
      auditActionsByUser: { admin: 3 },
      recentActivity: [],
    });

    vi.spyOn(api, 'getAuditLogs').mockResolvedValue([
      {
        id: 1,
        username: 'admin',
        role: 'ADMIN',
        action: 'MEDICINE_UPDATED',
        targetType: 'MEDICINE',
        targetId: 'M101',
        details: 'Updated price',
        timestamp: '2026-12-14 10:00:00',
      },
    ]);

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('admin-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-staff'));
    await waitFor(() => {
      expect(screen.getByTestId('staff-page')).toBeInTheDocument();
      expect(screen.getByTestId('create-staff-btn')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-audit'));
    await waitFor(() => {
      expect(screen.getByTestId('audit-logs-page')).toBeInTheDocument();
      expect(screen.getByText('MEDICINE_UPDATED')).toBeInTheDocument();
    });
  });

  it('Test 11: Pharmacist has read-only Suppliers access and cannot access Admin menus', async () => {
    setAuthUser('pharmacist', 'PHARMACIST', 'John Doe');

    vi.spyOn(api, 'getPharmacistDashboard').mockResolvedValue({
      totalCatalogMedicines: 4,
      lowStockThreshold: 20,
      lowStockMedicines: [],
      reorderSuggestions: [],
      batchesExpiringWithin30Days: [],
      expiredBatchesRequiringAttention: [],
      quarantinedBatches: [],
      totalSaleableStock: 400,
      totalQuarantinedExpiredStock: 30,
      recentPurchases: [],
      quickActions: [],
    });

    vi.spyOn(api, 'getSuppliers').mockResolvedValue([
      { id: 'S101', name: 'Apex Pharma Dist', contactPerson: 'Rajesh Kumar', phone: '+91 9876543210' },
    ]);

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('pharmacist-dashboard')).toBeInTheDocument();
    });

    // Restricted Admin menus must not be rendered for Pharmacist
    expect(screen.queryByTestId('menu-item-reports')).not.toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-staff')).not.toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-audit')).not.toBeInTheDocument();
    expect(screen.queryByTestId('menu-item-billing')).not.toBeInTheDocument();

    // Permitted read-only Suppliers access
    fireEvent.click(screen.getByTestId('menu-item-suppliers'));
    await waitFor(() => {
      expect(screen.getByTestId('suppliers-page')).toBeInTheDocument();
      expect(screen.getByText('Apex Pharma Dist')).toBeInTheDocument();
    });
    expect(screen.queryByTestId('add-supplier-btn')).not.toBeInTheDocument();
  });

  it('Test 12: Cashier uses multi-item POS cart with GST & payment method while POS Billing stays hidden from sidebar', async () => {
    setAuthUser('cashier', 'CASHIER', 'Emily Watson');

    vi.spyOn(api, 'getCashierDashboard').mockResolvedValue({
      todaySalesTotal: 155.0,
      todayInvoiceCount: 1,
      recentInvoices: [],
      quickSearchMedicines: [
        { id: 'M101', name: 'Paracetamol 500mg', category: 'Analgesic', unitPrice: 15.5, gstPercent: 12.0, requiresPrescription: false },
      ],
      quickActions: [],
    });

    const cartSpy = vi.spyOn(api, 'createCartInvoice').mockResolvedValue({
      invoiceId: 'INV-1009',
      medicineName: 'Paracetamol 500mg',
      itemsSummary: 'Paracetamol 500mg x 2',
      quantity: 2,
      subtotalAmount: 31.0,
      gstAmount: 3.72,
      totalAmount: 34.72,
      paymentMethod: 'UPI',
      status: 'PAID',
      timestamp: '2026-12-14 14:00:00',
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('cashier-dashboard')).toBeInTheDocument();
    });

    // Sidebar keeps POS Billing hidden for Cashier
    expect(screen.queryByTestId('menu-item-billing')).not.toBeInTheDocument();

    // Add item to POS Cart directly from Cashier Dashboard
    fireEvent.click(screen.getByTestId('add-cart-med-btn-M101'));
    expect(screen.getByTestId('pos-cart-section')).toBeInTheDocument();
    expect(screen.getByTestId('gst-summary-box')).toBeInTheDocument();

    fireEvent.click(screen.getByTestId('cart-qty-inc-M101'));
    fireEvent.change(screen.getByTestId('payment-method-select'), { target: { value: 'UPI' } });
    fireEvent.click(screen.getByTestId('billing-submit-btn'));

    await waitFor(() => {
      expect(cartSpy).toHaveBeenCalledWith({
        items: [{ medicineId: 'M101', quantity: 2, batchNumber: undefined }],
        paymentMethod: 'UPI',
        prescriptionReference: undefined,
      });
      expect(screen.queryByTestId('billing-modal')).not.toBeInTheDocument();
      expect(screen.getByTestId('billing-success-card')).toBeInTheDocument();
      expect(screen.getByTestId('print-receipt-btn')).toBeInTheDocument();
    });
  });

  it('Test 13: Admin can order required medicines and sees disabled Pharmacist-only receipt checkboxes with Waiting bar', async () => {
    setAuthUser('admin', 'ADMIN', 'Dr. Alice Morgan');

    vi.spyOn(api, 'getAdminDashboard').mockResolvedValue({
      totalActiveMedicines: 4,
      totalSuppliers: 2,
      totalAvailableStock: 400,
      stockUnitMeasure: 'Units',
      lowStockMedicineCount: 1,
      stockValuation: 8000,
      pendingApprovalsCount: 0,
      medicinesExpiringWithin30Days: 0,
      todaySalesTotal: 155.0,
      todayInvoiceCount: 1,
      recentPurchases: [],
      recentInvoices: [],
      quickActions: [],
    });

    vi.spyOn(api, 'getPurchaseOrders').mockResolvedValue([
      {
        orderId: 'PO-1001',
        supplierId: 'S101',
        supplierName: 'Apex Pharma Dist',
        orderedBy: 'admin',
        status: 'WAITING',
        createdAt: '2026-12-14 15:00:00',
        totalItems: 2,
        receivedCount: 1,
        items: [
          { itemId: 1, medicineId: 'M101', medicineName: 'Paracetamol 500mg', orderedQuantity: 50, expectedUnitCost: 10.5, received: true, batchNumber: 'B-PO-1', expiryDate: '2027-12-14', receivedBy: 'pharmacist' },
          { itemId: 2, medicineId: 'M102', medicineName: 'Amoxicillin 250mg', orderedQuantity: 30, expectedUnitCost: 31.5, received: false },
        ],
      },
    ]);
    vi.spyOn(api, 'getBatchesDetailed').mockResolvedValue([]);
    vi.spyOn(api, 'getPurchases').mockResolvedValue([]);
    vi.spyOn(api, 'getStockAdjustments').mockResolvedValue([
      {
        adjustmentId: 'ADJ-1001',
        batchNumber: 'B2025-X',
        medicineId: 'M101',
        adjustmentType: 'DAMAGED',
        quantityDelta: -5,
        reason: 'Damaged pack',
        requestedBy: 'pharmacist',
        status: 'PENDING',
      },
    ]);
    const authorizeAdjSpy = vi.spyOn(api, 'authorizeStockAdjustment').mockResolvedValue({
      adjustmentId: 'ADJ-1001',
      status: 'APPROVED',
    });
    vi.spyOn(api, 'getSuppliers').mockResolvedValue([
      { id: 'S101', name: 'Apex Pharma Dist', contactPerson: 'Rajesh Kumar', phone: '+91 9876543210' },
    ]);
    vi.spyOn(api, 'getMedicines').mockResolvedValue([
      { id: 'M101', name: 'Paracetamol 500mg', category: 'Analgesic', unitPrice: 15.5, requiresPrescription: false },
      { id: 'M102', name: 'Amoxicillin 250mg', category: 'Antibiotic', unitPrice: 45.0, requiresPrescription: true },
    ]);
    const createOrderSpy = vi.spyOn(api, 'createPurchaseOrder').mockResolvedValue({
      orderId: 'PO-1002',
      status: 'WAITING',
      totalItems: 1,
      receivedCount: 0,
      items: [],
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('admin-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-purchases'));
    await waitFor(() => {
      expect(screen.getByTestId('purchase-orders-section')).toBeInTheDocument();
      expect(screen.getByTestId('po-status-badge-PO-1001')).toHaveTextContent('WAITING');
    });

    // Checkboxes are visible to Admin but strictly disabled (Pharmacist-only)
    const cb1 = screen.getByTestId('po-item-checkbox-PO-1001-1');
    const cb2 = screen.getByTestId('po-item-checkbox-PO-1001-2');
    expect(cb1).toBeChecked();
    expect(cb1).toBeDisabled();
    expect(cb2).not.toBeChecked();
    expect(cb2).toBeDisabled();

    // Admin creates a new Purchase Order
    fireEvent.click(screen.getByTestId('create-purchase-order-btn'));
    expect(screen.getByTestId('purchase-order-modal')).toBeInTheDocument();
    fireEvent.click(screen.getByTestId('po-add-item-btn'));
    fireEvent.click(screen.getByTestId('po-submit-btn'));

    await waitFor(() => {
      expect(createOrderSpy).toHaveBeenCalledWith({
        supplierId: 'S101',
        items: [{ medicineId: 'M101', quantity: 50, unitCost: undefined }],
      });
    });

    // Admin authorizes PENDING Pharmacist stock adjustment
    const authBtn = screen.getByTestId('authorize-adjustment-ADJ-1001');
    expect(authBtn).toBeInTheDocument();
    fireEvent.click(authBtn);
    await waitFor(() => {
      expect(authorizeAdjSpy).toHaveBeenCalledWith('ADJ-1001', true);
    });
  });

  it('Test 14: Pharmacist clicks received checkboxes and transitions order bar from WAITING to RECEIVED', async () => {
    setAuthUser('pharmacist', 'PHARMACIST', 'John Doe');

    vi.spyOn(api, 'getPharmacistDashboard').mockResolvedValue({
      totalCatalogMedicines: 4,
      lowStockThreshold: 20,
      lowStockMedicines: [],
      reorderSuggestions: [],
      batchesExpiringWithin30Days: [],
      expiredBatchesRequiringAttention: [],
      quarantinedBatches: [],
      totalSaleableStock: 400,
      totalQuarantinedExpiredStock: 30,
      recentPurchases: [],
      quickActions: [],
    });

    const getOrdersSpy = vi.spyOn(api, 'getPurchaseOrders')
      .mockResolvedValueOnce([
        {
          orderId: 'PO-1001',
          supplierId: 'S101',
          supplierName: 'Apex Pharma Dist',
          orderedBy: 'admin',
          status: 'WAITING',
          createdAt: '2026-12-14 15:00:00',
          totalItems: 1,
          receivedCount: 0,
          allItemsChecked: false,
          items: [
            { itemId: 1, medicineId: 'M101', medicineName: 'Paracetamol 500mg', orderedQuantity: 50, expectedUnitCost: 10.5, received: false },
          ],
        },
      ])
      .mockResolvedValueOnce([
        {
          orderId: 'PO-1001',
          supplierId: 'S101',
          supplierName: 'Apex Pharma Dist',
          orderedBy: 'admin',
          status: 'WAITING',
          createdAt: '2026-12-14 15:00:00',
          totalItems: 1,
          receivedCount: 1,
          allItemsChecked: true,
          items: [
            { itemId: 1, medicineId: 'M101', medicineName: 'Paracetamol 500mg', orderedQuantity: 50, expectedUnitCost: 10.5, received: true, batchNumber: 'B-PO-1001-M101-1', expiryDate: '2027-12-14', receivedBy: 'pharmacist' },
          ],
        },
      ])
      .mockResolvedValueOnce([
        {
          orderId: 'PO-1001',
          supplierId: 'S101',
          supplierName: 'Apex Pharma Dist',
          orderedBy: 'admin',
          status: 'RECEIVED',
          createdAt: '2026-12-14 15:00:00',
          totalItems: 1,
          receivedCount: 1,
          allItemsChecked: true,
          items: [
            { itemId: 1, medicineId: 'M101', medicineName: 'Paracetamol 500mg', orderedQuantity: 50, expectedUnitCost: 10.5, received: true, batchNumber: 'B-PO-1001-M101-1', expiryDate: '2027-12-14', receivedBy: 'pharmacist' },
          ],
        },
      ]);

    vi.spyOn(api, 'getBatchesDetailed').mockResolvedValue([]);
    vi.spyOn(api, 'getPurchases').mockResolvedValue([]);
    vi.spyOn(api, 'getStockAdjustments').mockResolvedValue([
      {
        adjustmentId: 'ADJ-1001',
        batchNumber: 'B2025-X',
        medicineId: 'M101',
        adjustmentType: 'DAMAGED',
        quantityDelta: -5,
        reason: 'Damaged pack',
        requestedBy: 'pharmacist',
        status: 'PENDING',
      },
    ]);
    const authorizeAdjSpy = vi.spyOn(api, 'authorizeStockAdjustment').mockResolvedValue({
      adjustmentId: 'ADJ-1001',
      status: 'APPROVED',
    });
    vi.spyOn(api, 'getSuppliers').mockResolvedValue([]);
    vi.spyOn(api, 'getMedicines').mockResolvedValue([]);

    const toggleSpy = vi.spyOn(api, 'togglePurchaseOrderItemReceipt').mockResolvedValue({
      orderId: 'PO-1001',
      supplierName: 'Apex Pharma Dist',
      status: 'WAITING',
      totalItems: 1,
      receivedCount: 1,
      allItemsChecked: true,
    });
    const confirmSpy = vi.spyOn(api, 'confirmPurchaseOrderReceived').mockResolvedValue({
      orderId: 'PO-1001',
      status: 'RECEIVED',
      totalItems: 1,
      receivedCount: 1,
      allItemsChecked: true,
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('pharmacist-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-purchases'));
    await waitFor(() => {
      expect(screen.getByTestId('po-status-badge-PO-1001')).toHaveTextContent('WAITING');
    });

    // Pharmacist cannot see Admin's Order Required Medicines button
    expect(screen.queryByTestId('create-purchase-order-btn')).not.toBeInTheDocument();

    const checkbox = screen.getByTestId('po-item-checkbox-PO-1001-1');
    expect(checkbox).not.toBeDisabled();
    fireEvent.click(checkbox);

    await waitFor(() => {
      expect(toggleSpy).toHaveBeenCalledWith('PO-1001', 1, {
        received: true,
        batchNumber: undefined,
        expiryDate: undefined,
      });
      // Still WAITING until confirmation modal is confirmed
      expect(screen.getByTestId('po-status-badge-PO-1001')).toHaveTextContent('WAITING');
      expect(screen.getByTestId('confirm-order-received-modal')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('confirm-order-modal-btn'));

    await waitFor(() => {
      expect(confirmSpy).toHaveBeenCalledWith('PO-1001');
      expect(getOrdersSpy).toHaveBeenCalledTimes(3);
      expect(screen.getByTestId('po-status-badge-PO-1001')).toHaveTextContent('RECEIVED');
    });
  });

  it('Test 15: Pharmacist declares a medicine batch expired and sees Waiting for Admin Return', async () => {
    setAuthUser('pharmacist', 'PHARMACIST', 'John Doe');

    vi.spyOn(api, 'getPharmacistDashboard').mockResolvedValue({
      totalCatalogMedicines: 4,
      lowStockThreshold: 20,
      lowStockMedicines: [],
      reorderSuggestions: [],
      batchesExpiringWithin30Days: [],
      expiredBatchesRequiringAttention: [],
      quarantinedBatches: [],
      totalSaleableStock: 400,
      totalQuarantinedExpiredStock: 30,
      recentPurchases: [],
      quickActions: [],
    });

    const batchesSpy = vi.spyOn(api, 'getBatchesDetailed')
      .mockResolvedValueOnce([
        {
          batchNumber: 'B2025-X',
          medicineId: 'M101',
          medicineName: 'Paracetamol 500mg',
          expiryDate: '2027-02-01',
          quantity: 50,
          quarantined: false,
          expired: false,
          expiryDisposition: 'ACTIVE',
        },
      ])
      .mockResolvedValueOnce([
        {
          batchNumber: 'B2025-X',
          medicineId: 'M101',
          medicineName: 'Paracetamol 500mg',
          expiryDate: '2027-02-01',
          quantity: 50,
          quarantined: true,
          expired: false,
          expiryDisposition: 'DECLARED_EXPIRED',
          declaredExpiredBy: 'pharmacist',
        },
      ]);
    vi.spyOn(api, 'getQuarantinedBatches').mockResolvedValue([]);
    const declareSpy = vi.spyOn(api, 'declareBatchExpired').mockResolvedValue({
      batchNumber: 'B2025-X',
      expiryDisposition: 'DECLARED_EXPIRED',
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('pharmacist-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-expiry'));
    await waitFor(() => {
      expect(screen.getByTestId('declare-expired-btn-B2025-X')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('declare-expired-btn-B2025-X'));
    await waitFor(() => {
      expect(declareSpy).toHaveBeenCalledWith('B2025-X');
      expect(batchesSpy).toHaveBeenCalledTimes(2);
      expect(screen.getByText('Waiting for Admin Return')).toBeInTheDocument();
      expect(screen.queryByTestId('move-to-return-btn-B2025-X')).not.toBeInTheDocument();
    });
  });

  it('Test 16: Admin moves Pharmacist-declared expired batch to vendor return and cannot declare expired', async () => {
    setAuthUser('admin', 'ADMIN', 'Dr. Alice Morgan');

    vi.spyOn(api, 'getAdminDashboard').mockResolvedValue({
      totalActiveMedicines: 4,
      totalSuppliers: 2,
      totalAvailableStock: 400,
      stockUnitMeasure: 'Units',
      lowStockMedicineCount: 1,
      stockValuation: 8000,
      pendingApprovalsCount: 0,
      medicinesExpiringWithin30Days: 0,
      todaySalesTotal: 155.0,
      todayInvoiceCount: 1,
      recentPurchases: [],
      recentInvoices: [],
      quickActions: [],
    });

    const batchesSpy = vi.spyOn(api, 'getBatchesDetailed')
      .mockResolvedValueOnce([
        {
          batchNumber: 'B2024-EXP',
          medicineId: 'M103',
          medicineName: 'Cetirizine 10mg',
          expiryDate: '2026-12-01',
          quantity: 30,
          quarantined: true,
          expired: true,
          expiryDisposition: 'DECLARED_EXPIRED',
          declaredExpiredBy: 'pharmacist',
        },
      ])
      .mockResolvedValueOnce([
        {
          batchNumber: 'B2024-EXP',
          medicineId: 'M103',
          medicineName: 'Cetirizine 10mg',
          expiryDate: '2026-12-01',
          quantity: 0,
          returnedQuantity: 30,
          quarantined: true,
          expired: true,
          expiryDisposition: 'MOVED_TO_RETURN',
          declaredExpiredBy: 'pharmacist',
          returnedBy: 'admin',
        },
      ]);
    vi.spyOn(api, 'getQuarantinedBatches').mockResolvedValue([]);
    const returnSpy = vi.spyOn(api, 'moveBatchToReturn').mockResolvedValue({
      batchNumber: 'B2024-EXP',
      expiryDisposition: 'MOVED_TO_RETURN',
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('admin-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-expiry'));
    await waitFor(() => {
      expect(screen.getByTestId('move-to-return-btn-B2024-EXP')).toBeInTheDocument();
    });

    // Admin cannot quarantine or declare expired
    expect(screen.queryByTestId('quarantine-expired-btn')).not.toBeInTheDocument();
    expect(screen.queryByTestId('declare-expired-btn-B2024-EXP')).not.toBeInTheDocument();

    fireEvent.click(screen.getByTestId('move-to-return-btn-B2024-EXP'));
    await waitFor(() => {
      expect(returnSpy).toHaveBeenCalledWith('B2024-EXP');
      expect(batchesSpy).toHaveBeenCalledTimes(2);
      expect(screen.getByText('MOVED TO RETURN')).toBeInTheDocument();
    });
  });

  it('Test 17: Pharmacist submits medicine purchase request to Admin in Purchase Entry', async () => {
    setAuthUser('pharmacist', 'PHARMACIST', 'John Doe');
    vi.spyOn(api, 'getPharmacistDashboard').mockResolvedValue({
      totalCatalogMedicines: 12,
      lowStockThreshold: 20,
      lowStockMedicines: [],
      batchesExpiringWithin30Days: [],
      expiredBatchesRequiringAttention: [],
      totalSaleableStock: 450,
      totalQuarantinedExpiredStock: 30,
      recentPurchases: [],
      quickActions: ['Request Medicine to Admin'],
    });
    vi.spyOn(api, 'getMedicines').mockResolvedValue([
      { id: 'M101', name: 'Paracetamol 500mg', category: 'Analgesic', unitPrice: 15.5, requiresPrescription: false }
    ]);
    vi.spyOn(api, 'getSuppliers').mockResolvedValue([
      { id: 'S101', name: 'Apex Pharma Dist' }
    ]);
    vi.spyOn(api, 'getBatchesDetailed').mockResolvedValue([]);
    vi.spyOn(api, 'getPurchases').mockResolvedValue([]);
    vi.spyOn(api, 'getPurchaseOrders').mockResolvedValue([]);
    vi.spyOn(api, 'getStockAdjustments').mockResolvedValue([]);
    vi.spyOn(api, 'getPurchaseRequests').mockResolvedValue([]);
    const createReqSpy = vi.spyOn(api, 'createPurchaseRequest').mockResolvedValue({
      requestId: 'REQ-1002',
      medicineId: 'M101',
      medicineName: 'Paracetamol 500mg',
      requestedQuantity: 45,
      reason: 'Low shelf stock',
      status: 'PENDING_ORDER'
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('pharmacist-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-purchases'));
    await waitFor(() => {
      expect(screen.getByTestId('request-medicine-btn')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('request-medicine-btn'));
    expect(screen.getByTestId('purchase-request-modal')).toBeInTheDocument();

    fireEvent.change(screen.getByTestId('req-qty-input'), { target: { value: '45' } });
    fireEvent.change(screen.getByTestId('req-reason-input'), { target: { value: 'Low shelf stock' } });
    fireEvent.click(screen.getByTestId('req-submit-btn'));

    await waitFor(() => {
      expect(createReqSpy).toHaveBeenCalledWith({
        medicineId: 'M101',
        quantity: 45,
        reason: 'Low shelf stock'
      });
    });
  });

  it('Test 18: Admin orders requested medicine from supplier and links requestId', async () => {
    setAuthUser('admin', 'ADMIN', 'Dr. Alice Morgan');
    vi.spyOn(api, 'getAdminDashboard').mockResolvedValue({
      totalActiveMedicines: 10,
      totalSuppliers: 5,
      totalAvailableStock: 500,
      stockUnitMeasure: 'Units (Tablets / Bottles)',
      medicinesExpiringWithin30Days: 2,
      todaySalesTotal: 1550.0,
      todayInvoiceCount: 8,
      recentPurchases: [],
      recentInvoices: [],
      quickActions: ['Manage Medicines'],
    });
    vi.spyOn(api, 'getMedicines').mockResolvedValue([
      { id: 'M103', name: 'Cetirizine 10mg', category: 'Antihistamine', unitPrice: 12.0, requiresPrescription: false }
    ]);
    vi.spyOn(api, 'getSuppliers').mockResolvedValue([
      { id: 'S101', name: 'Apex Pharma Dist' }
    ]);
    vi.spyOn(api, 'getBatchesDetailed').mockResolvedValue([]);
    vi.spyOn(api, 'getPurchases').mockResolvedValue([]);
    vi.spyOn(api, 'getPurchaseOrders').mockResolvedValue([]);
    vi.spyOn(api, 'getStockAdjustments').mockResolvedValue([]);
    vi.spyOn(api, 'getPurchaseRequests').mockResolvedValue([
      {
        requestId: 'REQ-1001',
        medicineId: 'M103',
        medicineName: 'Cetirizine 10mg',
        requestedQuantity: 60,
        reason: 'Expired batch replacement needed',
        requestedBy: 'pharmacist',
        status: 'PENDING_ORDER',
        orderId: null
      }
    ]);
    const createOrderSpy = vi.spyOn(api, 'createPurchaseOrder').mockResolvedValue({
      orderId: 'PO-1003',
      status: 'WAITING'
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('admin-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-purchases'));
    await waitFor(() => {
      expect(screen.getByTestId('order-from-supplier-btn-REQ-1001')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('order-from-supplier-btn-REQ-1001'));
    expect(screen.getByTestId('purchase-order-modal')).toBeInTheDocument();

    fireEvent.click(screen.getByTestId('po-submit-btn'));

    await waitFor(() => {
      expect(createOrderSpy).toHaveBeenCalledWith({
        supplierId: 'S101',
        items: [{ medicineId: 'M103', quantity: 60 }],
        requestId: 'REQ-1001'
      });
    });
  });

  it('Test 19: Medicines Catalog displays total medicines count, total available units, and per-medicine stock', async () => {
    setAuthUser('pharmacist', 'PHARMACIST', 'John Doe');
    vi.spyOn(api, 'getPharmacistDashboard').mockResolvedValue({
      totalCatalogMedicines: 3,
      lowStockThreshold: 20,
      lowStockMedicines: [],
      batchesExpiringWithin30Days: [],
      expiredBatchesRequiringAttention: [],
      totalSaleableStock: 350,
      totalQuarantinedExpiredStock: 0,
      recentPurchases: [],
      quickActions: [],
    });
    vi.spyOn(api, 'getMedicineCatalog').mockResolvedValue([
      { id: 'M101', name: 'Paracetamol 500mg', category: 'Analgesic', unitPrice: 15.5, gstPercent: 12, reorderLevel: 20, saleableStock: 150, active: true, requiresPrescription: false },
      { id: 'M102', name: 'Amoxicillin 250mg', category: 'Antibiotic', unitPrice: 45.0, gstPercent: 12, reorderLevel: 20, saleableStock: 200, active: true, requiresPrescription: true },
      { id: 'M103', name: 'Cetirizine 10mg', category: 'Antihistamine', unitPrice: 12.0, gstPercent: 12, reorderLevel: 20, saleableStock: 0, active: true, requiresPrescription: false },
    ]);

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('pharmacist-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-medicines'));
    await waitFor(() => {
      expect(screen.getByTestId('medicines-page')).toBeInTheDocument();
    });

    expect(screen.getByTestId('catalog-total-medicines')).toHaveTextContent('3');
    expect(screen.getByTestId('catalog-total-units')).toHaveTextContent('350');
    expect(screen.getByTestId('medicine-stock-M101')).toHaveTextContent('150 units');
    expect(screen.getByTestId('medicine-stock-M102')).toHaveTextContent('200 units');
    expect(screen.getByTestId('medicine-stock-M103')).toHaveTextContent('0 units');
    expect(screen.getByTestId('catalog-batch-inventory')).toBeInTheDocument();
  });

  it('Test 20: Batch Inventory renders inside Medicines Catalog for Admin & Pharmacist and not for Cashier', async () => {
    setAuthUser('admin', 'ADMIN', 'Dr. Alice Morgan');
    vi.spyOn(api, 'getAdminDashboard').mockResolvedValue({
      totalActiveMedicines: 2,
      totalSuppliers: 2,
      totalAvailableStock: 200,
      stockUnitMeasure: 'Units',
      medicinesExpiringWithin30Days: 0,
      todaySalesTotal: 0,
      todayInvoiceCount: 0,
      recentPurchases: [],
      recentInvoices: [],
      quickActions: [],
    });
    vi.spyOn(api, 'getMedicineCatalog').mockResolvedValue([
      { id: 'M101', name: 'Paracetamol 500mg', category: 'Analgesic', unitPrice: 15.5, saleableStock: 150, active: true, requiresPrescription: false },
    ]);
    vi.spyOn(api, 'getBatchesDetailed').mockResolvedValue([
      { batchNumber: 'B2026-A', medicineId: 'M101', expiryDate: '2027-06-01', quantity: 150, quarantined: false, expired: false },
    ]);

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('admin-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-medicines'));
    await waitFor(() => {
      expect(screen.getByTestId('catalog-batch-inventory')).toBeInTheDocument();
      expect(screen.getByText('B2026-A')).toBeInTheDocument();
    });
  });

  it('Test 21: Pharmacist dashboard displays live Stock Monitor, FEFO batches, POs, and quick Request modal', async () => {
    setAuthUser('pharmacist', 'PHARMACIST', 'John Doe');
    vi.spyOn(api, 'getPharmacistDashboard').mockResolvedValue({
      totalCatalogMedicines: 5,
      lowStockThreshold: 20,
      lowStockMedicines: [],
      catalogStockSnapshot: [
        { medicineId: 'M101', medicineName: 'Paracetamol 500mg', category: 'Analgesic', saleableStock: 150, reorderLevel: 20, suggestedOrderQty: 50, status: 'IN_STOCK' },
      ],
      batchesExpiringWithin30Days: [],
      activeFefoBatches: [
        { batchNumber: 'B2025-X', medicineId: 'M101', medicineName: 'Paracetamol 500mg', expiryDate: '2027-02-15', quantity: 50, daysToExpiry: 62 },
      ],
      expiredBatchesRequiringAttention: [],
      quarantinedBatches: [],
      totalSaleableStock: 450,
      totalQuarantinedExpiredStock: 0,
      recentPurchases: [
        { purchaseId: 'PUR-1001', medicineName: 'Paracetamol 500mg', batchNumber: 'B2026-A', quantity: 150, approvalStatus: 'APPROVED' },
      ],
      waitingPurchaseOrders: [],
      recentPurchaseOrders: [
        { orderId: 'PO-1005', supplierName: 'Med Life Logistics', status: 'RECEIVED', totalItems: 2, receivedCount: 2 },
      ],
      pendingPurchaseRequestsCount: 0,
    });
    vi.spyOn(api, 'getMedicines').mockResolvedValue([
      { id: 'M101', name: 'Paracetamol 500mg', category: 'Analgesic' },
    ]);

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('pharmacist-reorder-queue')).toHaveTextContent('Paracetamol 500mg');
      expect(screen.getByTestId('pharmacist-expiring-watchlist')).toHaveTextContent('B2025-X');
      expect(screen.getByTestId('pharmacist-waiting-pos')).toHaveTextContent('PO-1005');
      expect(screen.getByTestId('pharmacist-compliance-and-deliveries')).toHaveTextContent('PUR-1001');
    });

    fireEvent.click(screen.getByTestId('quick-request-btn-M101'));
    expect(screen.getByTestId('dashboard-purchase-request-modal')).toBeInTheDocument();
  });

  it('Test 22: Record Stock Adjustment accepts manual minus sign and negative integer in Quantity Delta', async () => {
    setAuthUser('pharmacist', 'PHARMACIST', 'John Doe');
    vi.spyOn(api, 'getPharmacistDashboard').mockResolvedValue({
      totalCatalogMedicines: 1,
      lowStockThreshold: 20,
      lowStockMedicines: [],
      catalogStockSnapshot: [],
      batchesExpiringWithin30Days: [],
      activeFefoBatches: [],
      expiredBatchesRequiringAttention: [],
      quarantinedBatches: [],
      totalSaleableStock: 150,
      totalQuarantinedExpiredStock: 0,
      recentPurchases: [],
      waitingPurchaseOrders: [],
      recentPurchaseOrders: [],
      pendingPurchaseRequestsCount: 0,
    });
    vi.spyOn(api, 'getMedicineCatalog').mockResolvedValue([
      { id: 'M101', name: 'Paracetamol 500mg', category: 'Analgesic', unitPrice: 15.5, saleableStock: 150, active: true, requiresPrescription: false },
    ]);
    vi.spyOn(api, 'getBatchesDetailed').mockResolvedValue([
      { batchNumber: 'B2026-A', medicineId: 'M101', expiryDate: '2027-06-01', quantity: 150, quarantined: false, expired: false },
    ]);
    const adjSpy = vi.spyOn(api, 'recordStockAdjustment').mockResolvedValue({
      adjustmentId: 'ADJ-1005',
      status: 'PENDING',
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('pharmacist-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-medicines'));
    await waitFor(() => {
      expect(screen.getByTestId('adjust-batch-B2026-A')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('adjust-batch-B2026-A'));
    expect(screen.getByTestId('catalog-adjustment-modal')).toBeInTheDocument();

    const qtyInput = screen.getByTestId('catalog-adj-qty-input');
    fireEvent.change(qtyInput, { target: { value: '' } });
    expect(qtyInput.value).toBe('');
    fireEvent.change(qtyInput, { target: { value: '-' } });
    expect(qtyInput.value).toBe('-');
    fireEvent.change(qtyInput, { target: { value: '-12' } });
    expect(qtyInput.value).toBe('-12');

    const reasonInput = screen.getByPlaceholderText('e.g. Blister strip damaged in storage');
    fireEvent.change(reasonInput, { target: { value: 'Damaged strips' } });
    fireEvent.click(screen.getByText('Submit Adjustment'));

    await waitFor(() => {
      expect(adjSpy).toHaveBeenCalledWith({
        batchNumber: 'B2026-A',
        adjustmentType: 'DAMAGED',
        quantityDelta: -12,
        reason: 'Damaged strips',
      });
    });
  });

  it('Test 23: AuditLogsPage loads paginated audit logs and switches pages with Next/Previous controls', async () => {
    localStorage.setItem('pharmacy_token', 'fake-admin-token');
    localStorage.setItem('pharmacy_user', JSON.stringify({
      username: 'admin',
      role: 'ADMIN',
      fullName: 'Dr. Alice Morgan',
      permissions: ['STAFF_MANAGE'],
    }));

    vi.spyOn(api, 'getAdminDashboard').mockResolvedValue({
      totalActiveMedicines: 5,
      totalSuppliers: 2,
      totalAvailableStock: 200,
      lowStockMedicines: [],
      expiringWithin30Days: [],
      todaySalesRevenue: 0,
      todayInvoiceCount: 0,
      stockValuation: 1000,
      pendingApprovalsCount: 0,
      recentPurchases: [],
      recentInvoices: [],
    });

    const pagedSpy = vi.spyOn(api, 'getAuditLogsPaged').mockImplementation(async (page, size) => ({
      content: [
        {
          id: page === 0 ? 86 : 66,
          username: 'admin',
          role: 'ADMIN',
          action: page === 0 ? 'USER_LOGIN' : 'PURCHASE_APPROVED',
          targetType: 'USER',
          targetId: page === 0 ? 'admin' : 'PO-1001',
          details: page === 0 ? 'Page 1 log entry' : 'Page 2 log entry',
          timestamp: '2026-12-16 08:57:14',
        },
      ],
      number: page,
      size,
      totalElements: 86,
      totalPages: 5,
      first: page === 0,
      last: page === 4,
    }));

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('admin-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-audit'));
    await waitFor(() => {
      expect(screen.getByTestId('audit-logs-page')).toBeInTheDocument();
      expect(screen.getByText('Page 1 log entry')).toBeInTheDocument();
    });

    expect(pagedSpy).toHaveBeenCalledWith(0, 20);
    expect(screen.getByTestId('audit-prev-page-btn')).toBeDisabled();
    expect(screen.getByTestId('audit-next-page-btn')).not.toBeDisabled();

    fireEvent.click(screen.getByTestId('audit-next-page-btn'));
    await waitFor(() => {
      expect(pagedSpy).toHaveBeenCalledWith(1, 20);
      expect(screen.getByText('Page 2 log entry')).toBeInTheDocument();
    });

    expect(screen.getByTestId('audit-prev-page-btn')).not.toBeDisabled();
  });

  it('Test 24: ReportsPage displays Gross Profit KPI cards, COGS charts, medicine profit table, missing-cost alert, and filters', async () => {
    localStorage.setItem('pharmacy_token', 'fake-admin-token');
    localStorage.setItem('pharmacy_user', JSON.stringify({
      username: 'admin',
      role: 'ADMIN',
      fullName: 'Dr. Alice Morgan',
      permissions: ['REPORTS_VIEW'],
    }));

    vi.spyOn(api, 'getAdminDashboard').mockResolvedValue({
      totalActiveMedicines: 4,
      totalSuppliers: 2,
      totalAvailableStock: 300,
      lowStockMedicines: [],
      expiringWithin30Days: [],
      todaySalesRevenue: 155,
      todayInvoiceCount: 1,
      stockValuation: 5000,
      pendingApprovalsCount: 0,
      recentPurchases: [],
      recentInvoices: [],
    });

    const reportsSpy = vi.spyOn(api, 'getReports').mockResolvedValue({
      totalNetSales: 1000.0,
      totalCOGS: 600.0,
      grossProfit: 400.0,
      grossMarginPercentage: 40.0,
      totalGstCollected: 120.0,
      totalPurchaseSpend: 2500.0,
      stockValuation: 4000.0,
      missingCostRecordsCount: 1,
      totalRevenue: 1120.0,
      paidInvoicesCount: 2,
      cancelledOrRefundedCount: 0,
      cancelledOrRefundedTotal: 0,
      totalAuditLogs: 10,
      availableCategories: ['Analgesic', 'Antibiotic'],
      availableMedicines: [
        { id: 'M101', name: 'Paracetamol 500mg', category: 'Analgesic' },
      ],
      categoryProfit: [
        { category: 'Analgesic', soldQuantity: 10, netSales: 1000, cogs: 600, grossProfit: 400, grossMarginPercentage: 40 },
      ],
      medicineProfit: [
        { medicineId: 'M101', medicineName: 'Paracetamol 500mg', category: 'Analgesic', soldQuantity: 10, netSales: 1000, cogs: 600, grossProfit: 400, grossMarginPercentage: 40, costMissing: false },
      ],
      dailyProfit: [
        { date: '2026-12-16', netSales: 1000, cogs: 600, grossProfit: 400, grossMarginPercentage: 40 },
      ],
      monthlyProfit: [
        { month: '2026-12', netSales: 1000, cogs: 600, grossProfit: 400, grossMarginPercentage: 40 },
      ],
      categoryStock: { Analgesic: 150 },
      categoryValuation: { Analgesic: 2325 },
      paymentMethodBreakdown: { CASH: 1120 },
      recentInvoices: [],
      recentPurchases: [],
    });

    render(<App />);
    await waitFor(() => {
      expect(screen.getByTestId('admin-dashboard')).toBeInTheDocument();
    });

    fireEvent.click(screen.getByTestId('menu-item-reports'));
    await waitFor(() => {
      expect(screen.getByTestId('reports-page')).toBeInTheDocument();
      expect(screen.getAllByText('Gross Profit').length).toBeGreaterThan(0);
      expect(screen.getByText('Gross Margin %')).toBeInTheDocument();
      expect(screen.getAllByText('Net Sales').length).toBeGreaterThan(0);
      expect(screen.getByText('Cost of Goods Sold')).toBeInTheDocument();
      expect(screen.getByTestId('missing-cost-warning')).toBeInTheDocument();
      expect(screen.getByTestId('chart-daily-profit')).toBeInTheDocument();
      expect(screen.getByTestId('chart-monthly-profit')).toBeInTheDocument();
      expect(screen.getByTestId('chart-medicine-profit')).toBeInTheDocument();
      expect(screen.getByTestId('chart-category-profit')).toBeInTheDocument();
      expect(screen.getByTestId('medicine-profit-table-card')).toBeInTheDocument();
    });

    fireEvent.change(screen.getByLabelText('Filter by category'), { target: { value: 'Analgesic' } });
    fireEvent.click(screen.getByTestId('apply-report-filters-btn'));
    await waitFor(() => {
      expect(reportsSpy).toHaveBeenCalledWith(expect.objectContaining({ category: 'Analgesic' }));
    });
  });
});
