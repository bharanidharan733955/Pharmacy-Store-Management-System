import React, { useState, useEffect } from 'react';
import { Plus, SlidersHorizontal, Check, X, ClipboardList, Trash2, Lock, Send } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../context/ToastContext';

export function PurchasesPage({ role }) {
  const { addToast } = useToast();
  const [purchaseRequests, setPurchaseRequests] = useState([]);
  const [purchaseOrders, setPurchaseOrders] = useState([]);
  const [purchases, setPurchases] = useState([]);
  const [adjustments, setAdjustments] = useState([]);
  const [suppliersList, setSuppliersList] = useState([]);
  const [medicinesList, setMedicinesList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const [showRequestModal, setShowRequestModal] = useState(false);
  const [showOrderModal, setShowOrderModal] = useState(false);
  const [showAddModal, setShowAddModal] = useState(false);
  const [showAdjModal, setShowAdjModal] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [togglingItemKey, setTogglingItemKey] = useState(null);
  const [confirmOrderModal, setConfirmOrderModal] = useState(null);
  const [confirmingOrder, setConfirmingOrder] = useState(false);

  // Per-item optional batch/expiry overrides typed by Pharmacist before clicking checkbox
  const [itemReceiptInputs, setItemReceiptInputs] = useState({});

  // Pharmacist Purchase Request form state
  const [requestForm, setRequestForm] = useState({
    medicineId: '',
    quantity: 50,
    reason: '',
  });

  // Admin Create Purchase Order form state
  const [orderForm, setOrderForm] = useState({
    supplierId: '',
    requestId: '',
    selectedMedicineId: '',
    quantity: 50,
    unitCost: '',
    items: [],
  });

  const [form, setForm] = useState({
    supplierId: 'S101',
    medicineId: 'M101',
    batchNumber: '',
    quantity: 50,
    unitCost: 12.0,
    expiryDate: new Date(Date.now() + 365 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
    requiresApproval: false,
  });

  const [adjForm, setAdjForm] = useState({
    batchNumber: '',
    adjustmentType: 'DAMAGED',
    quantityDelta: '-5',
    reason: '',
  });

  const isAdmin = role === 'ADMIN';
  const isPharmacist = role === 'PHARMACIST';
  const canRecord = isAdmin || isPharmacist;

  const fetchAll = async () => {
    setLoading(true);
    setError(null);
    try {
      const [reqData, orderData, purchaseData, adjData, supData, medData] = await Promise.all([
        api.getPurchaseRequests ? api.getPurchaseRequests().catch(() => []) : Promise.resolve([]),
        api.getPurchaseOrders ? api.getPurchaseOrders().catch(() => []) : Promise.resolve([]),
        api.getPurchases ? api.getPurchases().catch(() => []) : Promise.resolve([]),
        api.getStockAdjustments ? api.getStockAdjustments().catch(() => []) : Promise.resolve([]),
        api.getSuppliers ? api.getSuppliers().catch(() => []) : Promise.resolve([]),
        api.getMedicines ? api.getMedicines().catch(() => []) : Promise.resolve([]),
      ]);
      setPurchaseRequests(reqData);
      setPurchaseOrders(orderData);
      setPurchases(purchaseData);
      setAdjustments(adjData);
      setSuppliersList(supData);
      setMedicinesList(medData);
      setRequestForm((prev) => ({
        ...prev,
        medicineId: prev.medicineId || medData[0]?.id || '',
      }));
      setOrderForm((prev) => ({
        ...prev,
        supplierId: prev.supplierId || supData[0]?.id || '',
        selectedMedicineId: prev.selectedMedicineId || medData[0]?.id || '',
      }));
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAll();
  }, [role]);

  const handleAddMedicineToOrder = () => {
    const med = medicinesList.find((m) => m.id === orderForm.selectedMedicineId);
    if (!med) return;
    const qty = Math.max(1, parseInt(orderForm.quantity, 10) || 1);
    const unitCost = orderForm.unitCost !== '' ? parseFloat(orderForm.unitCost) : undefined;

    setOrderForm((prev) => {
      const existingIdx = prev.items.findIndex((i) => i.medicineId === med.id);
      if (existingIdx >= 0) {
        const updated = prev.items.map((item, idx) =>
          idx === existingIdx ? { ...item, quantity: item.quantity + qty } : item
        );
        return { ...prev, items: updated };
      }
      return {
        ...prev,
        items: [
          ...prev.items,
          {
            medicineId: med.id,
            medicineName: med.name,
            quantity: qty,
            unitCost,
          },
        ],
      };
    });
  };

  const handleRemoveOrderLine = (medicineId) => {
    setOrderForm((prev) => ({
      ...prev,
      items: prev.items.filter((i) => i.medicineId !== medicineId),
    }));
  };

  const handleCreatePurchaseRequest = async (e) => {
    e.preventDefault();
    if (!requestForm.medicineId) {
      addToast({ type: 'error', message: 'Please select a medicine to request.' });
      return;
    }
    setSubmitting(true);
    try {
      const created = await api.createPurchaseRequest({
        medicineId: requestForm.medicineId,
        quantity: Math.max(1, parseInt(requestForm.quantity, 10) || 1),
        reason: requestForm.reason,
      });
      addToast({
        type: 'success',
        message: `Purchase request ${created.requestId} sent to Admin for supplier ordering.`,
      });
      setShowRequestModal(false);
      setRequestForm((prev) => ({ ...prev, quantity: 50, reason: '' }));
      fetchAll();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleRejectPurchaseRequest = async (requestId) => {
    try {
      await api.rejectPurchaseRequest(requestId, 'Declined by Admin');
      addToast({ type: 'success', message: `Purchase request ${requestId} rejected.` });
      fetchAll();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    }
  };

  const openOrderModalForRequest = (req) => {
    setOrderForm((prev) => ({
      ...prev,
      requestId: req.requestId,
      selectedMedicineId: req.medicineId,
      quantity: req.requestedQuantity,
      unitCost: '',
      items: [
        {
          medicineId: req.medicineId,
          medicineName: req.medicineName,
          quantity: req.requestedQuantity,
          unitCost: undefined,
        },
      ],
    }));
    setShowOrderModal(true);
  };

  const handleCreatePurchaseOrder = async (e) => {
    e.preventDefault();
    const itemsToSubmit =
      orderForm.items.length > 0
        ? orderForm.items.map((i) => ({
            medicineId: i.medicineId,
            quantity: i.quantity,
            unitCost: i.unitCost,
          }))
        : orderForm.selectedMedicineId
          ? [
              {
                medicineId: orderForm.selectedMedicineId,
                quantity: Math.max(1, parseInt(orderForm.quantity, 10) || 1),
                unitCost: orderForm.unitCost !== '' ? parseFloat(orderForm.unitCost) : undefined,
              },
            ]
          : [];

    if (!orderForm.supplierId || itemsToSubmit.length === 0) {
      addToast({ type: 'error', message: 'Select a supplier and at least one medicine.' });
      return;
    }

    setSubmitting(true);
    try {
      const payload = {
        supplierId: orderForm.supplierId,
        items: itemsToSubmit,
        ...(orderForm.requestId ? { requestId: orderForm.requestId } : {}),
      };
      const created = await api.createPurchaseOrder(payload);
      addToast({
        type: 'success',
        message: `Purchase Order ${created.orderId} created (${created.totalItems} medicine item(s), Waiting receipt).`,
      });
      setShowOrderModal(false);
      setOrderForm((prev) => ({ ...prev, requestId: '', items: [], quantity: 50, unitCost: '' }));
      fetchAll();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggleOrderItem = async (orderId, item) => {
    if (!isPharmacist) return;
    const key = `${orderId}-${item.itemId}`;
    const nextReceived = !item.received;
    const custom = itemReceiptInputs[key] || {};
    setTogglingItemKey(key);
    try {
      const updatedOrder = await api.togglePurchaseOrderItemReceipt(orderId, item.itemId, {
        received: nextReceived,
        batchNumber: custom.batchNumber || undefined,
        expiryDate: custom.expiryDate || undefined,
      });
      addToast({
        type: 'success',
        message: nextReceived
          ? `Checked ${item.medicineName} as received.`
          : `Unchecked ${item.medicineName}.`,
      });
      await fetchAll();

      const total = updatedOrder?.totalItems ?? updatedOrder?.items?.length ?? 0;
      const checked = updatedOrder?.receivedCount ?? 0;
      if (nextReceived && total > 0 && checked === total && updatedOrder?.status !== 'RECEIVED') {
        setConfirmOrderModal(updatedOrder);
      }
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setTogglingItemKey(null);
    }
  };

  const handleConfirmOrderReceived = async () => {
    if (!confirmOrderModal || !isPharmacist) return;
    setConfirmingOrder(true);
    try {
      const updated = await api.confirmPurchaseOrderReceived(confirmOrderModal.orderId);
      addToast({
        type: 'success',
        message: `Order ${updated.orderId} confirmed and marked as RECEIVED.`,
      });
      setConfirmOrderModal(null);
      await fetchAll();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setConfirmingOrder(false);
    }
  };

  const handleRecordPurchase = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const res = await api.recordPurchase(form);
      addToast({
        type: 'success',
        message:
          res.approvalStatus === 'PENDING_APPROVAL'
            ? `Recorded purchase ${res.purchaseId} (awaiting Admin approval).`
            : `Recorded batch ${form.batchNumber} (${form.quantity} units).`,
      });
      setShowAddModal(false);
      setForm({ ...form, batchNumber: '' });
      fetchAll();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleRecordAdjustment = async (e) => {
    e.preventDefault();
    const parsedDelta = parseInt(String(adjForm.quantityDelta).trim(), 10);
    if (Number.isNaN(parsedDelta) || parsedDelta === 0) {
      addToast({ type: 'error', message: 'Enter a valid non-zero quantity delta (e.g. -5).' });
      return;
    }
    setSubmitting(true);
    try {
      const res = await api.recordStockAdjustment({ ...adjForm, quantityDelta: parsedDelta });
      addToast({
        type: 'success',
        message:
          (res.status === 'PENDING' || res.status === 'PENDING_AUTHORIZATION')
            ? `Submitted adjustment ${res.adjustmentId} for Admin authorization.`
            : `Stock adjustment ${res.adjustmentId} applied.`,
      });
      setShowAdjModal(false);
      setAdjForm({ batchNumber: '', adjustmentType: 'DAMAGED', quantityDelta: '-5', reason: '' });
      fetchAll();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleApprovePurchase = async (purchaseId, approved) => {
    try {
      await api.approvePurchase(purchaseId, approved);
      addToast({
        type: 'success',
        message: `Purchase ${purchaseId} ${approved ? 'approved' : 'rejected'}.`,
      });
      fetchAll();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    }
  };

  const handleAuthorizeAdjustment = async (adjustmentId, approved) => {
    try {
      await api.authorizeStockAdjustment(adjustmentId, approved);
      addToast({
        type: 'success',
        message: `Adjustment ${adjustmentId} ${approved ? 'authorized' : 'rejected'}.`,
      });
      fetchAll();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    }
  };

  return (
    <div data-testid="purchases-page" className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">
            Purchase Entry, Orders & Reconciliation
          </h2>
          <p className="text-sm text-slate-500">
            {isAdmin
              ? 'Order required medicines from suppliers, monitor Waiting/Received checklist status, and approve stock.'
              : 'Request medicines from Admin, verify incoming Purchase Order medicines with checkboxes, and reconcile stock.'}
          </p>
        </div>
        {canRecord && (
          <div className="flex flex-wrap items-center gap-2">
            {isPharmacist && (
              <button
                onClick={() => setShowRequestModal(true)}
                data-testid="request-medicine-btn"
                className="inline-flex items-center gap-2 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold rounded-xl shadow-xs transition"
              >
                <Send className="w-4 h-4" />
                Request Medicine to Admin
              </button>
            )}
            {isAdmin && (
              <button
                onClick={() => {
                  setOrderForm((prev) => ({ ...prev, requestId: '', items: [] }));
                  setShowOrderModal(true);
                }}
                data-testid="create-purchase-order-btn"
                className="inline-flex items-center gap-2 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-xs font-bold rounded-xl shadow-xs transition"
              >
                <ClipboardList className="w-4 h-4" />
                Order Required Medicines
              </button>
            )}
            <button
              onClick={() => setShowAdjModal(true)}
              data-testid="record-adjustment-btn"
              className="inline-flex items-center gap-2 px-3.5 py-2 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 text-xs font-bold rounded-xl shadow-xs transition"
            >
              <SlidersHorizontal className="w-4 h-4 text-amber-600" />
              Stock Adjustment
            </button>
            {isAdmin && (
              <button
                onClick={() => setShowAddModal(true)}
                data-testid="record-purchase-btn"
                className="inline-flex items-center gap-2 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold rounded-xl shadow-xs transition"
              >
                <Plus className="w-4 h-4" />
                Record Purchase
              </button>
            )}
          </div>
        )}
      </div>

      {error && <ErrorBanner title="Failed to Load Stock Data" message={error.message} onRetry={fetchAll} />}

      {/* Medicine Purchase Requests (Pharmacist -> Admin) */}
      <div data-testid="purchase-requests-section" className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <div>
            <h3 className="text-sm font-bold text-slate-800 uppercase tracking-wider">
              Medicine Purchase Requests ({purchaseRequests.length})
            </h3>
            <p className="text-xs text-slate-500">
              {isPharmacist
                ? 'Submit medicine replenishment requests to Admin before Admin places the order with a supplier.'
                : 'Review medicine requests submitted by Pharmacist and click "Order from Supplier" to create a supplier Purchase Order.'}
            </p>
          </div>
        </div>

        {loading ? (
          <LoadingSpinner text="Loading purchase requests..." />
        ) : purchaseRequests.length === 0 ? (
          <EmptyState
            title="No purchase requests yet"
            message={
              isPharmacist
                ? 'Click "Request Medicine to Admin" to request stock replenishment.'
                : 'Pharmacist medicine requests will appear here for supplier ordering.'
            }
          />
        ) : (
          <div
            data-testid="purchase-requests-scroll-box"
            className="max-h-[340px] overflow-y-auto overflow-x-auto rounded-xl border border-slate-100 bg-slate-50/30 p-3"
          >
            <table className="w-full text-left text-xs">
              <thead className="sticky top-0 bg-slate-50 border-b border-slate-100 text-slate-400 font-medium">
                <tr>
                  <th className="py-2 px-2">Request ID</th>
                  <th className="py-2 px-2">Medicine</th>
                  <th className="py-2 px-2 text-right">Requested Qty</th>
                  <th className="py-2 px-2">Notes / Reason</th>
                  <th className="py-2 px-2">Requested By</th>
                  <th className="py-2 px-2 text-center">Status</th>
                  <th className="py-2 px-2">Supplier Order</th>
                  {isAdmin && <th className="py-2 px-2 text-right">Admin Action</th>}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {purchaseRequests.map((req) => (
                  <tr key={req.requestId} className="hover:bg-slate-50/70">
                    <td className="py-2.5 font-mono font-bold text-slate-800">{req.requestId}</td>
                    <td className="py-2.5 font-semibold text-slate-800">
                      {req.medicineName}{' '}
                      <span className="font-mono text-[11px] text-slate-400">({req.medicineId})</span>
                    </td>
                    <td className="py-2.5 text-right font-bold text-slate-900">{req.requestedQuantity}</td>
                    <td className="py-2.5 text-slate-600">{req.reason}</td>
                    <td className="py-2.5 text-slate-500">{req.requestedBy}</td>
                    <td className="py-2.5 text-center">
                      <span
                        data-testid={`req-status-badge-${req.requestId}`}
                        className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                          req.status === 'PENDING_ORDER'
                            ? 'bg-amber-100 text-amber-800'
                            : req.status === 'REJECTED'
                              ? 'bg-rose-100 text-rose-800'
                              : 'bg-emerald-100 text-emerald-800'
                        }`}
                      >
                        {req.status}
                      </span>
                    </td>
                    <td className="py-2.5 font-mono text-xs text-blue-700 font-semibold">
                      {req.orderId || '-'}
                    </td>
                    {isAdmin && (
                      <td className="py-2.5 text-right space-x-1">
                        {req.status === 'PENDING_ORDER' && (
                          <>
                            <button
                              type="button"
                              onClick={() => openOrderModalForRequest(req)}
                              data-testid={`order-from-supplier-btn-${req.requestId}`}
                              className="inline-flex items-center gap-1 px-2.5 py-1 rounded bg-blue-600 hover:bg-blue-700 text-white font-bold"
                            >
                              <ClipboardList className="w-3 h-3" />
                              Order from Supplier
                            </button>
                            <button
                              type="button"
                              onClick={() => handleRejectPurchaseRequest(req.requestId)}
                              data-testid={`reject-request-btn-${req.requestId}`}
                              className="inline-flex items-center gap-0.5 px-2 py-1 rounded bg-rose-600 hover:bg-rose-700 text-white font-bold"
                            >
                              <X className="w-3 h-3" />
                              Reject
                            </button>
                          </>
                        )}
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Purchase Orders & Receipt Checklist Verification Section */}
      <div data-testid="purchase-orders-section" className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <div>
            <h3 className="text-sm font-bold text-slate-800 uppercase tracking-wider">
              Purchase Orders & Receipt Verification ({purchaseOrders.length})
            </h3>
            <p className="text-xs text-slate-500">
              {isPharmacist
                ? 'Check each received medicine below to update stock and flip the order status bar to Received.'
                : 'Live receipt checklist progress (checkboxes are visible to Admin and interactive for Pharmacist only).'}
            </p>
          </div>
        </div>

        {loading ? (
          <LoadingSpinner text="Loading purchase orders..." />
        ) : purchaseOrders.length === 0 ? (
          <EmptyState
            title="No purchase orders yet"
            message={
              isAdmin
                ? 'Click "Order Required Medicines" to create a supplier purchase order.'
                : 'Purchase orders created by Admin will appear here for receipt verification.'
            }
          />
        ) : (
          <div
            data-testid="purchase-orders-scroll-box"
            className="max-h-[460px] overflow-y-auto pr-2 space-y-4 rounded-xl border border-slate-100 bg-slate-50/30 p-3"
          >
            {purchaseOrders.map((order) => {
              const totalItems = order.totalItems ?? order.items?.length ?? 0;
              const receivedCount =
                order.receivedCount ?? (order.items || []).filter((i) => i.received).length;
              const allItemsChecked =
                Boolean(order.allItemsChecked) || (totalItems > 0 && receivedCount === totalItems);
              const isOrderReceived = order.status === 'RECEIVED';
              const pct = totalItems > 0 ? Math.round((receivedCount / totalItems) * 100) : 0;

              return (
                <div
                  key={order.orderId}
                  data-testid={`purchase-order-card-${order.orderId}`}
                  className="border border-slate-200 rounded-2xl p-4 space-y-3 bg-slate-50/40"
                >
                  {/* Header + Waiting / Received Bar */}
                  <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-3">
                    <div>
                      <div className="flex items-center gap-2.5 flex-wrap">
                        <span className="font-mono font-bold text-sm text-slate-900">{order.orderId}</span>
                        <span className="text-xs font-semibold text-blue-700 bg-blue-50 px-2.5 py-0.5 rounded-full border border-blue-200">
                          {order.supplierName} ({order.supplierId})
                        </span>
                        <span className="text-[11px] text-slate-500">
                          Ordered by <strong>{order.orderedBy}</strong> • {order.createdAt}
                        </span>
                      </div>
                    </div>

                    {/* Waiting / Received Status Bar */}
                    <div
                      data-testid={`po-status-bar-${order.orderId}`}
                      className="flex flex-wrap items-center gap-3 min-w-[260px]"
                    >
                      <div className="flex-1 min-w-[140px]">
                        <div className="flex items-center justify-between text-[11px] font-bold mb-1">
                          <span className={isOrderReceived ? 'text-emerald-700' : 'text-amber-700'}>
                            {isOrderReceived
                              ? 'Received'
                              : allItemsChecked
                                ? 'Waiting Confirmation'
                                : 'Waiting'}
                          </span>
                          <span className="text-slate-500">
                            {receivedCount} / {totalItems} checked
                          </span>
                        </div>
                        <div className="w-full h-2.5 bg-slate-200 rounded-full overflow-hidden">
                          <div
                            className={`h-full transition-all duration-300 ${
                              isOrderReceived ? 'bg-emerald-500' : 'bg-amber-500'
                            }`}
                            style={{ width: `${Math.max(isOrderReceived ? 100 : pct, pct > 0 ? pct : 8)}%` }}
                          />
                        </div>
                      </div>
                      <span
                        data-testid={`po-status-badge-${order.orderId}`}
                        className={`px-3 py-1 rounded-full text-[11px] font-bold uppercase tracking-wide border shrink-0 ${
                          isOrderReceived
                            ? 'bg-emerald-100 text-emerald-800 border-emerald-200'
                            : 'bg-amber-100 text-amber-800 border-amber-200'
                        }`}
                      >
                        {isOrderReceived ? 'RECEIVED' : 'WAITING'}
                      </span>
                      {isPharmacist && allItemsChecked && !isOrderReceived && (
                        <button
                          type="button"
                          onClick={() => setConfirmOrderModal(order)}
                          data-testid={`confirm-order-received-btn-${order.orderId}`}
                          className="inline-flex items-center gap-1 px-3 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white text-[11px] font-bold rounded-lg shadow-xs transition shrink-0"
                        >
                          <Check className="w-3.5 h-3.5" />
                          Confirm Order Received
                        </button>
                      )}
                    </div>
                  </div>

                  {/* Line Items Checklist */}
                  <div className="overflow-x-auto bg-white rounded-xl border border-slate-200/80 p-3">
                    <table className="w-full text-left text-xs">
                      <thead className="border-b border-slate-100 text-slate-400 font-medium">
                        <tr>
                          <th className="pb-2 w-28">
                            Received
                            {!isPharmacist && (
                              <span className="ml-1 inline-flex items-center text-[10px] text-slate-400 font-normal">
                                <Lock className="w-2.5 h-2.5 mr-0.5" />
                                Pharmacist
                              </span>
                            )}
                          </th>
                          <th className="pb-2">Medicine</th>
                          <th className="pb-2 text-right">Ordered Qty</th>
                          <th className="pb-2 text-right">Unit Cost</th>
                          <th className="pb-2">Batch & Expiry</th>
                          <th className="pb-2 text-right">Verification</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-50">
                        {(order.items || []).map((item) => {
                          const key = `${order.orderId}-${item.itemId}`;
                          const custom = itemReceiptInputs[key] || {};
                          const isBusy = togglingItemKey === key;

                          return (
                            <tr key={key} className="hover:bg-slate-50/70">
                              <td className="py-2.5">
                                <label
                                  className={`inline-flex items-center gap-2 ${
                                    isPharmacist ? 'cursor-pointer' : 'cursor-not-allowed opacity-80'
                                  }`}
                                  title={
                                    isPharmacist
                                      ? 'Click to mark medicine received'
                                      : 'Visible to Admin; only Pharmacist can verify receipt'
                                  }
                                >
                                  <input
                                    type="checkbox"
                                    data-testid={`po-item-checkbox-${order.orderId}-${item.itemId}`}
                                    checked={!!item.received}
                                    disabled={!isPharmacist || isBusy}
                                    onChange={() => handleToggleOrderItem(order.orderId, item)}
                                    className="w-4 h-4 rounded border-slate-300 text-emerald-600 focus:ring-emerald-500 disabled:cursor-not-allowed"
                                  />
                                  <span
                                    className={`text-[11px] font-semibold ${
                                      item.received ? 'text-emerald-700' : 'text-slate-500'
                                    }`}
                                  >
                                    {item.received ? 'Checked' : 'Pending'}
                                  </span>
                                </label>
                              </td>
                              <td className="py-2.5 font-semibold text-slate-800">
                                {item.medicineName}{' '}
                                <span className="font-mono text-[11px] text-slate-400">({item.medicineId})</span>
                              </td>
                              <td className="py-2.5 text-right font-bold text-slate-900">{item.orderedQuantity}</td>
                              <td className="py-2.5 text-right text-slate-600">
                                {item.expectedUnitCost != null ? `₹${Number(item.expectedUnitCost).toFixed(2)}` : '-'}
                              </td>
                              <td className="py-2.5">
                                {item.received ? (
                                  <span className="font-mono text-[11px] text-emerald-700">
                                    {item.batchNumber} (Exp: {item.expiryDate})
                                  </span>
                                ) : isPharmacist ? (
                                  <div className="flex items-center gap-1.5">
                                    <input
                                      type="text"
                                      placeholder="Auto batch #"
                                      value={custom.batchNumber || ''}
                                      onChange={(e) =>
                                        setItemReceiptInputs((prev) => ({
                                          ...prev,
                                          [key]: { ...prev[key], batchNumber: e.target.value },
                                        }))
                                      }
                                      className="w-28 px-2 py-1 text-[11px] border border-slate-200 rounded bg-slate-50 focus:bg-white focus:outline-none font-mono"
                                    />
                                    <input
                                      type="date"
                                      value={custom.expiryDate || ''}
                                      onChange={(e) =>
                                        setItemReceiptInputs((prev) => ({
                                          ...prev,
                                          [key]: { ...prev[key], expiryDate: e.target.value },
                                        }))
                                      }
                                      className="px-2 py-1 text-[11px] border border-slate-200 rounded bg-slate-50 focus:bg-white focus:outline-none"
                                    />
                                  </div>
                                ) : (
                                  <span className="text-[11px] text-slate-400">Awaiting delivery</span>
                                )}
                              </td>
                              <td className="py-2.5 text-right">
                                {item.received ? (
                                  <span className="text-[11px] font-medium text-emerald-700">
                                    By {item.receivedBy}
                                  </span>
                                ) : (
                                  <span className="text-[11px] text-amber-600 font-semibold">Waiting</span>
                                )}
                              </td>
                            </tr>
                          );
                        })}
                      </tbody>
                    </table>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>

      {/* Purchase Records & Approvals */}
      <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
        <h3 className="text-sm font-bold text-slate-800 uppercase tracking-wider mb-3">
          Incoming Purchase Records ({purchases.length})
        </h3>
        {purchases.length === 0 ? (
          <EmptyState title="No purchase records" message="Incoming supplier deliveries appear here." />
        ) : (
          <div
            data-testid="incoming-purchases-scroll-box"
            className="max-h-[360px] overflow-y-auto overflow-x-auto rounded-xl border border-slate-100 bg-slate-50/30 p-3"
          >
            <table className="w-full text-left text-xs">
              <thead className="sticky top-0 bg-slate-50 border-b border-slate-100 text-slate-400 font-medium">
                <tr>
                  <th className="py-2 px-2">Purchase ID</th>
                  <th className="py-2 px-2">Supplier</th>
                  <th className="py-2 px-2">Medicine</th>
                  <th className="py-2 px-2">Batch</th>
                  <th className="py-2 px-2 text-right">Qty</th>
                  <th className="py-2 px-2 text-right">Unit Cost</th>
                  <th className="py-2 px-2">Recorded By</th>
                  <th className="py-2 px-2 text-center">Approval</th>
                  {isAdmin && <th className="py-2 px-2 text-right">Actions</th>}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {purchases.map((p) => (
                  <tr key={p.purchaseId} className="hover:bg-slate-50/70">
                    <td className="py-2.5 font-mono font-bold text-slate-700">{p.purchaseId}</td>
                    <td className="py-2.5 text-slate-700">{p.supplierName}</td>
                    <td className="py-2.5 font-semibold text-slate-800">{p.medicineName}</td>
                    <td className="py-2.5 font-mono text-slate-600">{p.batchNumber}</td>
                    <td className="py-2.5 text-right font-bold">{p.quantity}</td>
                    <td className="py-2.5 text-right text-slate-600">
                      {p.unitCost != null ? `₹${Number(p.unitCost).toFixed(2)}` : '-'}
                    </td>
                    <td className="py-2.5 text-slate-500">{p.recordedBy || '-'}</td>
                    <td className="py-2.5 text-center">
                      <span
                        className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                          p.approvalStatus === 'PENDING_APPROVAL'
                            ? 'bg-amber-100 text-amber-800'
                            : p.approvalStatus === 'REJECTED'
                              ? 'bg-rose-100 text-rose-800'
                              : 'bg-emerald-100 text-emerald-800'
                        }`}
                      >
                        {p.approvalStatus || 'APPROVED'}
                      </span>
                    </td>
                    {isAdmin && (
                      <td className="py-2.5 text-right space-x-1">
                        {p.approvalStatus === 'PENDING_APPROVAL' && (
                          <>
                            <button
                              onClick={() => handleApprovePurchase(p.purchaseId, true)}
                              data-testid={`approve-purchase-${p.purchaseId}`}
                              className="inline-flex items-center gap-0.5 px-2 py-1 rounded bg-emerald-600 hover:bg-emerald-700 text-white font-bold"
                            >
                              <Check className="w-3 h-3" />
                              Approve
                            </button>
                            <button
                              onClick={() => handleApprovePurchase(p.purchaseId, false)}
                              className="inline-flex items-center gap-0.5 px-2 py-1 rounded bg-rose-600 hover:bg-rose-700 text-white font-bold"
                            >
                              <X className="w-3 h-3" />
                              Reject
                            </button>
                          </>
                        )}
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Stock Adjustments & Damaged/Returned Stock */}
      <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
        <h3 className="text-sm font-bold text-slate-800 uppercase tracking-wider mb-3">
          Stock Reconciliation, Damaged & Returned Log ({adjustments.length})
        </h3>
        {adjustments.length === 0 ? (
          <EmptyState
            title="No stock adjustments"
            message="Damaged stock, vendor returns, and physical stock reconciliations appear here."
          />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400 font-medium">
                <tr>
                  <th className="pb-2">Adjustment ID</th>
                  <th className="pb-2">Batch</th>
                  <th className="pb-2">Medicine</th>
                  <th className="pb-2">Type</th>
                  <th className="pb-2 text-right">Delta</th>
                  <th className="pb-2">Reason</th>
                  <th className="pb-2">Requested By</th>
                  <th className="pb-2 text-center">Status</th>
                  {isAdmin && <th className="pb-2 text-right">Authorize</th>}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {adjustments.map((adj) => (
                  <tr key={adj.adjustmentId} className="hover:bg-slate-50/70">
                    <td className="py-2.5 font-mono font-bold text-slate-700">{adj.adjustmentId}</td>
                    <td className="py-2.5 font-mono text-slate-600">{adj.batchNumber}</td>
                    <td className="py-2.5 text-slate-800">{adj.medicineId}</td>
                    <td className="py-2.5 font-semibold text-slate-700">{adj.adjustmentType}</td>
                    <td
                      className={`py-2.5 text-right font-bold ${
                        adj.quantityDelta < 0 ? 'text-rose-700' : 'text-emerald-700'
                      }`}
                    >
                      {adj.quantityDelta > 0 ? `+${adj.quantityDelta}` : adj.quantityDelta}
                    </td>
                    <td className="py-2.5 text-slate-600">{adj.reason}</td>
                    <td className="py-2.5 text-slate-500">{adj.requestedBy}</td>
                    <td className="py-2.5 text-center">
                      <span
                        className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                          (adj.status === 'PENDING' || adj.status === 'PENDING_AUTHORIZATION')
                            ? 'bg-amber-100 text-amber-800'
                            : adj.status === 'REJECTED'
                              ? 'bg-rose-100 text-rose-800'
                              : 'bg-emerald-100 text-emerald-800'
                        }`}
                      >
                        {adj.status}
                      </span>
                    </td>
                    {isAdmin && (
                      <td className="py-2.5 text-right space-x-1">
                        {(adj.status === 'PENDING' || adj.status === 'PENDING_AUTHORIZATION') && (
                          <>
                            <button
                              onClick={() => handleAuthorizeAdjustment(adj.adjustmentId, true)}
                              data-testid={`authorize-adjustment-${adj.adjustmentId}`}
                              className="inline-flex items-center gap-0.5 px-2 py-1 rounded bg-emerald-600 hover:bg-emerald-700 text-white font-bold"
                            >
                              <Check className="w-3 h-3" />
                              Authorize
                            </button>
                            <button
                              onClick={() => handleAuthorizeAdjustment(adj.adjustmentId, false)}
                              className="inline-flex items-center gap-0.5 px-2 py-1 rounded bg-rose-600 hover:bg-rose-700 text-white font-bold"
                            >
                              <X className="w-3 h-3" />
                              Reject
                            </button>
                          </>
                        )}
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Pharmacist Request Medicine Modal */}
      {showRequestModal && (
        <div data-testid="purchase-request-modal" className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200">
            <h3 className="text-base font-bold text-slate-900 mb-1">Request Medicine to Admin</h3>
            <p className="text-xs text-slate-500 mb-4">
              Select the medicine and quantity needed. Admin will order it from an authorized supplier.
            </p>

            <form onSubmit={handleCreatePurchaseRequest} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Medicine</label>
                <select
                  data-testid="req-medicine-select"
                  required
                  value={requestForm.medicineId}
                  onChange={(e) => setRequestForm({ ...requestForm, medicineId: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                >
                  {medicinesList.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.name} ({m.id}) — Price ₹{Number(m.unitPrice).toFixed(2)}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Requested Quantity</label>
                <input
                  type="number"
                  min="1"
                  required
                  data-testid="req-qty-input"
                  value={requestForm.quantity}
                  onChange={(e) => setRequestForm({ ...requestForm, quantity: parseInt(e.target.value, 10) || 1 })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Reason / Notes</label>
                <input
                  type="text"
                  data-testid="req-reason-input"
                  value={requestForm.reason}
                  onChange={(e) => setRequestForm({ ...requestForm, reason: e.target.value })}
                  placeholder="e.g. Low stock replenishment needed"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowRequestModal(false)}
                  className="px-3 py-2 text-slate-600 hover:bg-slate-100 rounded-lg"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  data-testid="req-submit-btn"
                  className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-lg disabled:opacity-50"
                >
                  {submitting ? 'Sending...' : 'Send Request to Admin'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Admin Create Purchase Order Modal */}
      {showOrderModal && (
        <div data-testid="purchase-order-modal" className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-xl border border-slate-200 max-h-[90vh] overflow-y-auto">
            <h3 className="text-base font-bold text-slate-900 mb-1">Order Required Medicines</h3>
            <p className="text-xs text-slate-500 mb-4">
              {orderForm.requestId
                ? `Ordering from supplier for Pharmacist request ${orderForm.requestId}.`
                : 'Select a supplier and medicines to order. The order remains in Waiting status until Pharmacist checks off all medicines received.'}
            </p>

            <form onSubmit={handleCreatePurchaseOrder} className="space-y-3.5 text-xs">
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Select Supplier</label>
                <select
                  data-testid="po-supplier-select"
                  required
                  value={orderForm.supplierId}
                  onChange={(e) => setOrderForm({ ...orderForm, supplierId: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                >
                  {suppliersList.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.name} ({s.id})
                    </option>
                  ))}
                </select>
              </div>

              <div className="p-3 bg-slate-50 border border-slate-200 rounded-xl space-y-2.5">
                <div className="font-bold text-slate-800">Select Medicine & Quantity</div>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Medicine</label>
                  <select
                    data-testid="po-medicine-select"
                    value={orderForm.selectedMedicineId}
                    onChange={(e) => setOrderForm({ ...orderForm, selectedMedicineId: e.target.value })}
                    className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg focus:outline-none"
                  >
                    {medicinesList.map((m) => (
                      <option key={m.id} value={m.id}>
                        {m.name} ({m.id}) — Retail ₹{Number(m.unitPrice).toFixed(2)}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="grid grid-cols-3 gap-2 items-end">
                  <div>
                    <label className="font-semibold text-slate-700 block mb-1">Order Qty</label>
                    <input
                      type="number"
                      min="1"
                      data-testid="po-qty-input"
                      value={orderForm.quantity}
                      onChange={(e) => setOrderForm({ ...orderForm, quantity: parseInt(e.target.value, 10) || 1 })}
                      className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg focus:outline-none"
                    />
                  </div>
                  <div>
                    <label className="font-semibold text-slate-700 block mb-1">Unit Cost (₹)</label>
                    <input
                      type="number"
                      step="0.01"
                      min="0"
                      placeholder="Auto"
                      data-testid="po-cost-input"
                      value={orderForm.unitCost}
                      onChange={(e) => setOrderForm({ ...orderForm, unitCost: e.target.value })}
                      className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg focus:outline-none"
                    />
                  </div>
                  <button
                    type="button"
                    data-testid="po-add-item-btn"
                    onClick={handleAddMedicineToOrder}
                    className="px-3 py-2 bg-blue-50 hover:bg-blue-100 text-blue-700 font-bold rounded-lg"
                  >
                    + Add Item
                  </button>
                </div>
              </div>

              {orderForm.items.length > 0 && (
                <div data-testid="po-items-preview" className="border border-slate-200 rounded-xl p-3 space-y-1.5">
                  <div className="font-bold text-slate-800">Medicines in Order ({orderForm.items.length})</div>
                  {orderForm.items.map((item) => (
                    <div key={item.medicineId} className="flex items-center justify-between py-1 border-b border-slate-100 last:border-0">
                      <span className="font-medium text-slate-800">
                        {item.medicineName} ({item.medicineId}) × <strong>{item.quantity}</strong>
                      </span>
                      <button
                        type="button"
                        onClick={() => handleRemoveOrderLine(item.medicineId)}
                        className="text-rose-600 hover:bg-rose-50 p-1 rounded"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  ))}
                </div>
              )}

              <div className="pt-2 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowOrderModal(false)}
                  className="px-3 py-2 text-slate-600 hover:bg-slate-100 rounded-lg"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  data-testid="po-submit-btn"
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-bold rounded-lg disabled:opacity-50"
                >
                  {submitting ? 'Creating Order...' : 'Submit Purchase Order'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Record Purchase Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200">
            <h3 className="text-base font-bold text-slate-900 mb-1">Record Inward Stock Batch</h3>
            <p className="text-xs text-slate-500 mb-4">Enter purchase receipt and cost price from supplier.</p>

            <form onSubmit={handleRecordPurchase} className="space-y-3 text-xs">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Supplier ID</label>
                  <input
                    type="text"
                    required
                    value={form.supplierId}
                    onChange={(e) => setForm({ ...form, supplierId: e.target.value })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Medicine ID</label>
                  <input
                    type="text"
                    required
                    value={form.medicineId}
                    onChange={(e) => setForm({ ...form, medicineId: e.target.value })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Batch Number</label>
                <input
                  type="text"
                  required
                  value={form.batchNumber}
                  onChange={(e) => setForm({ ...form, batchNumber: e.target.value })}
                  placeholder="e.g. B2027-C"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div className="grid grid-cols-3 gap-2">
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Quantity</label>
                  <input
                    type="number"
                    min="1"
                    required
                    value={form.quantity}
                    onChange={(e) => setForm({ ...form, quantity: parseInt(e.target.value, 10) || 1 })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Purchase Price (₹)</label>
                  <input
                    type="number"
                    step="0.01"
                    min="0"
                    value={form.unitCost}
                    onChange={(e) => setForm({ ...form, unitCost: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Expiry Date</label>
                  <input
                    type="date"
                    required
                    value={form.expiryDate}
                    onChange={(e) => setForm({ ...form, expiryDate: e.target.value })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
              </div>

              <div className="flex items-center gap-2 pt-1">
                <input
                  type="checkbox"
                  id="req-approval"
                  checked={form.requiresApproval}
                  onChange={(e) => setForm({ ...form, requiresApproval: e.target.checked })}
                  className="w-4 h-4 text-emerald-600 rounded border-slate-300"
                />
                <label htmlFor="req-approval" className="font-semibold text-slate-700">
                  Require Admin approval before activating stock
                </label>
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  className="px-3 py-2 text-slate-600 hover:bg-slate-100 rounded-lg"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-lg disabled:opacity-50"
                >
                  {submitting ? 'Recording...' : 'Save Inward Batch'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Stock Adjustment Modal */}
      {showAdjModal && (
        <div data-testid="stock-adjustment-modal" className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200">
            <h3 className="text-base font-bold text-slate-900 mb-1">Record Stock Adjustment</h3>
            <p className="text-xs text-slate-500 mb-4">
              {isAdmin
                ? 'Authorized Admin adjustments apply immediately.'
                : 'Pharmacist adjustments are logged and queued for Admin authorization.'}
            </p>

            <form onSubmit={handleRecordAdjustment} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Batch Number</label>
                <input
                  type="text"
                  required
                  value={adjForm.batchNumber}
                  onChange={(e) => setAdjForm({ ...adjForm, batchNumber: e.target.value })}
                  placeholder="e.g. B2026-A"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Adjustment Type</label>
                  <select
                    value={adjForm.adjustmentType}
                    onChange={(e) => setAdjForm({ ...adjForm, adjustmentType: e.target.value })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  >
                    <option value="DAMAGED">DAMAGED</option>
                    <option value="RETURNED">RETURNED</option>
                    <option value="RECONCILE">RECONCILE</option>
                  </select>
                </div>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Quantity Delta</label>
                  <input
                    type="text"
                    inputMode="numeric"
                    required
                    data-testid="adj-qty-input"
                    value={adjForm.quantityDelta}
                    onChange={(e) => {
                      const raw = e.target.value;
                      if (/^-?\d*$/.test(raw)) {
                        setAdjForm({ ...adjForm, quantityDelta: raw });
                      }
                    }}
                    placeholder="-5"
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Reason / Notes</label>
                <input
                  type="text"
                  required
                  value={adjForm.reason}
                  onChange={(e) => setAdjForm({ ...adjForm, reason: e.target.value })}
                  placeholder="e.g. Blister strip damaged in storage"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowAdjModal(false)}
                  className="px-3 py-2 text-slate-600 hover:bg-slate-100 rounded-lg"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="px-4 py-2 bg-amber-600 hover:bg-amber-700 text-white font-bold rounded-lg disabled:opacity-50"
                >
                  {submitting ? 'Submitting...' : 'Submit Adjustment'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Confirmation Modal to mark Purchase Order as RECEIVED */}
      {confirmOrderModal && (
        <div
          data-testid="confirm-order-received-modal"
          className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4"
        >
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200 space-y-4">
            <h3 className="text-base font-bold text-slate-900">
              Confirm Purchase Order Received
            </h3>
            <p className="text-xs text-slate-600 leading-relaxed">
              All <strong>{confirmOrderModal.totalItems ?? confirmOrderModal.items?.length ?? 0}</strong> medicine item(s) in order{' '}
              <span className="font-mono font-bold text-slate-900">{confirmOrderModal.orderId}</span>{' '}
              from <strong>{confirmOrderModal.supplierName}</strong> have been checked. Do you want to mark this order as{' '}
              <strong className="text-emerald-700">RECEIVED</strong>?
            </p>
            <div className="flex items-center justify-end gap-2 pt-2 text-xs">
              <button
                type="button"
                data-testid="cancel-confirm-order-btn"
                onClick={() => setConfirmOrderModal(null)}
                disabled={confirmingOrder}
                className="px-3.5 py-2 text-slate-600 hover:bg-slate-100 rounded-lg font-medium"
              >
                Keep Waiting
              </button>
              <button
                type="button"
                data-testid="confirm-order-modal-btn"
                onClick={handleConfirmOrderReceived}
                disabled={confirmingOrder}
                className="inline-flex items-center gap-1.5 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-lg disabled:opacity-50"
              >
                <Check className="w-4 h-4" />
                {confirmingOrder ? 'Confirming...' : 'Yes, Mark Order Received'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
