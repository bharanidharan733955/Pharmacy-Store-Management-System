/**
 * Centralized API Service for Pharmacy Store Management System.
 * Enforces resilient error handling, session preservation on business/validation errors,
 * and correlation ID tracking.
 */

const API_BASE_URL = '/api';

export class ApiError extends Error {
  constructor(status, errorCode, message, fieldErrors = [], correlationId = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.errorCode = errorCode;
    this.fieldErrors = fieldErrors;
    this.correlationId = correlationId;
  }
}

let onUnauthorizedCallback = null;

export const setOnUnauthorizedCallback = (callback) => {
  onUnauthorizedCallback = callback;
};

export async function request(endpoint, options = {}) {
  const token = localStorage.getItem('pharmacy_token');
  const correlationId = 'req-' + Math.random().toString(36).substring(2, 11);

  const headers = {
    'Content-Type': 'application/json',
    'X-Correlation-Id': correlationId,
    ...(options.headers || {}),
  };

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const config = {
    ...options,
    headers,
  };

  try {
    const response = await fetch(`${API_BASE_URL}${endpoint}`, config);

    // Parse JSON safely
    let data;
    const contentType = response.headers.get('content-type');
    if (contentType && contentType.includes('application/json')) {
      data = await response.json();
    } else {
      data = await response.text();
    }

    if (!response.ok) {
      // 401 Unauthorized handling: only clear session if genuinely expired on an authenticated route
      if (response.status === 401 && endpoint !== '/auth/login') {
        if (typeof onUnauthorizedCallback === 'function') {
          onUnauthorizedCallback();
        }
      }

      // Extract structured error details
      const errorCode = data && data.errorCode ? data.errorCode : `HTTP_${response.status}`;
      const message = data && data.message ? data.message : `Request failed with status ${response.status}`;
      const fieldErrors = data && data.fieldErrors ? data.fieldErrors : [];
      const corrId = data && data.correlationId ? data.correlationId : correlationId;

      throw new ApiError(response.status, errorCode, message, fieldErrors, corrId);
    }

    return data;
  } catch (error) {
    if (error instanceof ApiError) {
      throw error;
    }
    // Network / connection errors
    throw new ApiError(
      0,
      'NETWORK_ERROR',
      'Unable to connect to the backend server. Please check your network or try again.',
      [],
      correlationId
    );
  }
}

export const api = {
  // Auth
  login: (username, password) => request('/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  }),
  getMe: () => request('/auth/me', { method: 'GET' }),

  // Dashboards & Reports
  getAdminDashboard: () => request('/dashboard/admin', { method: 'GET' }),
  getPharmacistDashboard: (threshold = 20) => request(`/dashboard/pharmacist?threshold=${threshold}`, { method: 'GET' }),
  getCashierDashboard: () => request('/dashboard/cashier', { method: 'GET' }),
  getReports: (filters = {}) => {
    const params = new URLSearchParams();
    if (filters?.startDate) params.set('startDate', filters.startDate);
    if (filters?.endDate) params.set('endDate', filters.endDate);
    if (filters?.category && filters.category !== 'ALL') params.set('category', filters.category);
    if (filters?.medicineId && filters.medicineId !== 'ALL') params.set('medicineId', filters.medicineId);
    const qs = params.toString();
    return request(`/dashboard/reports${qs ? `?${qs}` : ''}`, { method: 'GET' });
  },

  // Medicines
  getMedicines: () => request('/medicines', { method: 'GET' }),
  getMedicineCatalog: (includeInactive = false) => request(`/medicines/catalog?includeInactive=${includeInactive}`, { method: 'GET' }),
  getMedicineById: (id) => request(`/medicines/${id}`, { method: 'GET' }),
  addMedicine: (data) => request('/medicines', { method: 'POST', body: JSON.stringify(data) }),
  updateMedicine: (id, data) => request(`/medicines/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deactivateMedicine: (id) => request(`/medicines/${id}/deactivate`, { method: 'PATCH' }),
  activateMedicine: (id) => request(`/medicines/${id}/activate`, { method: 'PATCH' }),
  updateMedicineProfitPercentage: (id, profitPercentage) =>
    request(`/medicines/${id}/profit-percentage?profitPercentage=${encodeURIComponent(profitPercentage)}`, { method: 'PATCH' }),

  // Suppliers
  getSuppliers: () => request('/suppliers', { method: 'GET' }),
  getSupplierDirectory: (includeInactive = false) => request(`/suppliers/directory?includeInactive=${includeInactive}`, { method: 'GET' }),
  getSupplierById: (id) => request(`/suppliers/${id}`, { method: 'GET' }),
  getSupplierHistory: (id) => request(`/suppliers/${id}/history`, { method: 'GET' }),
  addSupplier: (data) => request('/suppliers', { method: 'POST', body: JSON.stringify(data) }),
  updateSupplier: (id, data) => request(`/suppliers/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deactivateSupplier: (id) => request(`/suppliers/${id}/deactivate`, { method: 'PATCH' }),
  activateSupplier: (id) => request(`/suppliers/${id}/activate`, { method: 'PATCH' }),

  // Batches, Purchases, Expiry & Adjustments
  getBatches: () => request('/batches', { method: 'GET' }),
  getBatchesDetailed: () => request('/batches/detailed', { method: 'GET' }),
  getBatchesForMedicine: (medicineId) => request(`/batches/medicine/${medicineId}`, { method: 'GET' }),
  getExpiredBatches: () => request('/batches/expired', { method: 'GET' }),
  getQuarantinedBatches: () => request('/batches/quarantined', { method: 'GET' }),
  quarantineExpiredBatches: () => request('/batches/quarantine', { method: 'POST' }),
  declareBatchExpired: (batchNumber) => request(`/batches/${encodeURIComponent(batchNumber)}/declare-expired`, { method: 'POST' }),
  moveBatchToReturn: (batchNumber) => request(`/batches/${encodeURIComponent(batchNumber)}/move-to-return`, { method: 'POST' }),
  getPurchases: () => request('/batches/purchases', { method: 'GET' }),
  recordPurchase: (data) => request('/batches/purchase', { method: 'POST', body: JSON.stringify(data) }),
  approvePurchase: (id, approved = true) => request(`/batches/purchases/${id}/approve?approved=${approved}`, { method: 'POST' }),
  getPurchaseRequests: () => request('/batches/purchase-requests', { method: 'GET' }),
  createPurchaseRequest: (data) => request('/batches/purchase-requests', { method: 'POST', body: JSON.stringify(data) }),
  rejectPurchaseRequest: (requestId, reason = '') => request(`/batches/purchase-requests/${requestId}/reject?reason=${encodeURIComponent(reason)}`, { method: 'POST' }),
  getPurchaseOrders: () => request('/batches/purchase-orders', { method: 'GET' }),
  createPurchaseOrder: (data) => request('/batches/purchase-orders', { method: 'POST', body: JSON.stringify(data) }),
  togglePurchaseOrderItemReceipt: (orderId, itemId, data) => request(`/batches/purchase-orders/${orderId}/items/${itemId}/receive`, { method: 'PATCH', body: JSON.stringify(data) }),
  confirmPurchaseOrderReceived: (orderId) => request(`/batches/purchase-orders/${orderId}/confirm-received`, { method: 'POST' }),
  getStockAdjustments: () => request('/batches/adjustments', { method: 'GET' }),
  recordStockAdjustment: (data) => request('/batches/adjustments', { method: 'POST', body: JSON.stringify(data) }),
  authorizeStockAdjustment: (id, approved = true) => request(`/batches/adjustments/${id}/authorize?approved=${approved}`, { method: 'POST' }),

  // Invoices & Billing
  getInvoices: () => request('/invoices', { method: 'GET' }),
  getInvoiceDetails: () => request('/invoices/details', { method: 'GET' }),
  createInvoice: (data) => request('/invoices', { method: 'POST', body: JSON.stringify(data) }),
  createCartInvoice: (data) => request('/invoices/cart', { method: 'POST', body: JSON.stringify(data) }),
  cancelInvoice: (id, reason = '') => request(`/invoices/${id}/cancel?reason=${encodeURIComponent(reason)}`, { method: 'POST' }),
  refundInvoice: (id, reason = '') => request(`/invoices/${id}/refund?reason=${encodeURIComponent(reason)}`, { method: 'POST' }),
  partialRefundInvoice: (id, data) => request(`/invoices/${id}/partial-refund`, { method: 'POST', body: JSON.stringify(data) }),

  // Staff & Audit Management (Admin Only)
  getStaff: () => request('/admin/staff', { method: 'GET' }),
  createStaff: (data) => request('/admin/staff', { method: 'POST', body: JSON.stringify(data) }),
  updateStaffRole: (username, role) => request(`/admin/staff/${username}/role?role=${encodeURIComponent(role)}`, { method: 'PATCH' }),
  setStaffActive: (username, active) => request(`/admin/staff/${username}/status?active=${active}`, { method: 'PATCH' }),
  getStaffActivity: (username) => request(`/admin/staff/${username}/activity`, { method: 'GET' }),
  getAuditLogs: () => request('/admin/audit', { method: 'GET' }),
  getAuditLogsPaged: (page = 0, size = 20) =>
    request(`/admin/audit/paged?page=${page}&size=${size}`, { method: 'GET' }),
};
