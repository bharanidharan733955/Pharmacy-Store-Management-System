import React, { useState, useEffect } from 'react';
import {
  Pill,
  AlertTriangle,
  Calendar,
  ArchiveX,
  Boxes,
  RotateCcw,
  SlidersHorizontal,
  ShieldCheck,
  ClipboardList,
  Send,
  Truck,
  ArrowRight,
  Clock,
} from 'lucide-react';
import { api } from '../services/api';
import { StatCard } from '../components/common/StatCard';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { EmptyState } from '../components/common/EmptyState';
import { ErrorBoundary } from '../components/common/ErrorBoundary';
import { useToast } from '../context/ToastContext';

export function PharmacistDashboard({ onNavigate }) {
  const [data, setData] = useState(null);
  const [catalogMedicines, setCatalogMedicines] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [threshold, setThreshold] = useState(20);
  const [activityTab, setActivityTab] = useState('deliveries');
  const [showRequestModal, setShowRequestModal] = useState(false);
  const [requestForm, setRequestForm] = useState({
    medicineId: 'M101',
    quantity: 50,
    reason: '',
  });
  const [submittingRequest, setSubmittingRequest] = useState(false);
  const { addToast } = useToast();

  const fetchDashboardData = async (thresh = threshold) => {
    setLoading(true);
    setError(null);
    try {
      const res = await api.getPharmacistDashboard(thresh);
      setData(res);
      // Automatically focus Expired & Quarantine tab if expired or quarantined batches exist
      const hasComplianceItems =
        (res?.expiredBatchesRequiringAttention?.length ?? 0) > 0 ||
        (res?.quarantinedBatches?.length ?? 0) > 0;
      setActivityTab(hasComplianceItems ? 'compliance' : 'deliveries');
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboardData(threshold);
  }, [threshold]);

  const openQuickRequest = (medicineId, suggestedQty = 50, reason = 'Stock replenishment') => {
    setRequestForm({
      medicineId: medicineId || catalogMedicines[0]?.id || data?.catalogStockSnapshot?.[0]?.medicineId || 'M101',
      quantity: Math.max(1, Number(suggestedQty) || 50),
      reason,
    });
    setShowRequestModal(true);
    if (catalogMedicines.length === 0 && api.getMedicines) {
      api.getMedicines()
        .then((meds) => {
          if (Array.isArray(meds) && meds.length > 0) {
            setCatalogMedicines(meds);
            if (!medicineId) {
              setRequestForm((prev) => ({ ...prev, medicineId: meds[0].id }));
            }
          }
        })
        .catch(() => { });
    }
  };

  const handleSubmitRequest = async (e) => {
    e.preventDefault();
    if (!api.createPurchaseRequest) return;
    setSubmittingRequest(true);
    try {
      const created = await api.createPurchaseRequest({
        medicineId: requestForm.medicineId,
        quantity: Math.max(1, parseInt(requestForm.quantity, 10) || 1),
        reason: requestForm.reason || 'Stock replenishment',
      });
      addToast({
        type: 'success',
        message: `Purchase request ${created.requestId} sent to Admin.`,
      });
      setShowRequestModal(false);
      fetchDashboardData(threshold);
    } catch (err) {
      addToast({
        type: 'error',
        errorCode: err.errorCode,
        message: err.message || 'Failed to send purchase request.',
      });
    } finally {
      setSubmittingRequest(false);
    }
  };

  const totalSaleable = Number(data?.totalSaleableStock ?? 0);
  const totalQuarantined = Number(data?.totalQuarantinedExpiredStock ?? 0);
  const totalTrackedUnits = totalSaleable + totalQuarantined;
  const healthyStockPct = totalTrackedUnits > 0 ? Math.round((totalSaleable / totalTrackedUnits) * 100) : 100;

  const waitingOrders = data?.waitingPurchaseOrders || [];
  const purchaseOrdersList =
    waitingOrders.length > 0 ? waitingOrders : (data?.recentPurchaseOrders || []);
  const pendingRequestsCount = data?.pendingPurchaseRequestsCount ?? 0;

  const expiredList = data?.expiredBatchesRequiringAttention || [];
  const quarantinedList = data?.quarantinedBatches || [];
  const expiringSoonList = data?.batchesExpiringWithin30Days || [];
  const lowStockList = data?.lowStockMedicines || [];
  const recentPurchases = data?.recentPurchases || [];

  // Always show real medicine stock rows (low stock first, fallback to active catalog snapshot)
  const stockMonitorRows =
    data?.catalogStockSnapshot && data.catalogStockSnapshot.length > 0
      ? data.catalogStockSnapshot
      : lowStockList;

  // Always show FEFO batches sorted by soonest expiry (within 30d first, then upcoming active batches)
  const fefoRows =
    data?.activeFefoBatches && data.activeFefoBatches.length > 0
      ? data.activeFefoBatches
      : expiringSoonList;

  const daysUntil = (dateStr) => {
    if (!dateStr) return null;
    const diffMs = new Date(dateStr).setHours(0, 0, 0, 0) - new Date().setHours(0, 0, 0, 0);
    return Math.ceil(diffMs / (1000 * 60 * 60 * 24));
  };

  const requestModalOptions =
    catalogMedicines.length > 0
      ? catalogMedicines.map((m) => ({ id: m.id, name: m.name }))
      : stockMonitorRows.map((m) => ({ id: m.medicineId, name: m.medicineName }));

  return (
    <div data-testid="pharmacist-dashboard" className="space-y-5">
      {/* Header & Controls */}
      <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-semibold text-slate-900 tracking-tight">
            Pharmacist Dispensing & Inventory Dashboard
          </h2>
          <p className="text-sm text-slate-500">
            Live FEFO batch dispense order, medicine stock levels, and incoming purchase verification.
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <div className="flex items-center gap-1.5 bg-white border border-slate-200 px-3 py-2 rounded-xl shadow-xs text-xs">
            <SlidersHorizontal className="w-3.5 h-3.5 text-slate-500" />
            <span className="text-slate-500 font-medium">Low Stock Cutoff:</span>
            <input
              type="number"
              data-testid="threshold-input"
              value={threshold}
              onChange={(e) => setThreshold(Math.max(1, parseInt(e.target.value, 10) || 1))}
              className="w-12 font-semibold text-slate-800 text-center border-b border-emerald-500 focus:outline-none"
              min="1"
            />
          </div>

          <button
            onClick={() => openQuickRequest('', 50, '')}
            data-testid="pharmacist-request-med-btn"
            className="inline-flex items-center gap-1.5 px-3.5 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-xl shadow-xs transition"
          >
            <Send className="w-3.5 h-3.5" />
            Request Medicine
          </button>

          <button
            onClick={() => fetchDashboardData()}
            disabled={loading}
            data-testid="pharmacist-refresh-btn"
            className="p-2 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-xl shadow-xs transition disabled:opacity-50"
            title="Refresh dashboard"
          >
            <RotateCcw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
          </button>
        </div>
      </div>

      {/* Global Error Banner */}
      {error && (
        <ErrorBanner
          title="Pharmacist Dashboard Unavailable"
          message={error.message || 'Unable to load pharmacist stock metrics.'}
          errorCode={error.errorCode}
          correlationId={error.correlationId}
          onRetry={() => fetchDashboardData()}
        />
      )}

      {/* 4 Primary Metric Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Total Catalog Medicines"
          value={loading ? '...' : (data?.totalCatalogMedicines ?? '0')}
          subtitle={`${totalSaleable} saleable units available`}
          icon={Pill}
          color="emerald"
          loading={loading}
          error={error}
          onRetry={() => fetchDashboardData()}
        />
        <StatCard
          title="Low Stock Alerts"
          value={loading ? '...' : lowStockList.length}
          subtitle={`Items ≤ ${threshold} unit cutoff`}
          icon={AlertTriangle}
          color="amber"
          loading={loading}
          error={error}
          onRetry={() => fetchDashboardData()}
        />
        <StatCard
          title="Expiring in 30 Days"
          value={loading ? '...' : expiringSoonList.length}
          subtitle={`${fefoRows.length} active FEFO batches tracked`}
          icon={Calendar}
          color="indigo"
          loading={loading}
          error={error}
          onRetry={() => fetchDashboardData()}
        />
        <StatCard
          title="Expired Batches"
          value={loading ? '...' : expiredList.length}
          subtitle={`${quarantinedList.length} quarantined • ${totalQuarantined} units`}
          icon={ArchiveX}
          color="rose"
          loading={loading}
          error={error}
          onRetry={() => fetchDashboardData()}
        />
      </div>

      {/* Inventory Health & Quick Navigation Strip */}
      <div className="bg-white p-4 rounded-2xl border border-slate-200/80 shadow-xs space-y-3">
        <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center shrink-0">
              <ShieldCheck className="w-5 h-5" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h4 className="text-xs font-semibold uppercase tracking-wider text-slate-800">
                  Dispensing Readiness & Stock Health
                </h4>
                <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200">
                  {healthyStockPct}% Saleable
                </span>
              </div>
              <p className="text-xs text-slate-500 mt-0.5">
                {totalSaleable} saleable units active • {waitingOrders.length} PO(s) waiting verification •{' '}
                {pendingRequestsCount} pending Admin order request(s)
              </p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2 text-xs">
            <button
              onClick={() => onNavigate && onNavigate('purchases')}
              data-testid="pharmacist-verify-pos-btn"
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white hover:bg-slate-50 text-slate-700 border border-slate-200 font-medium transition"
            >
              <ClipboardList className="w-3.5 h-3.5 text-slate-500" />
              <span>Purchase Orders</span>
              {waitingOrders.length > 0 && (
                <span className="ml-0.5 px-1.5 py-0.5 rounded-md bg-slate-100 text-slate-700 text-[10px] font-semibold">
                  {waitingOrders.length}
                </span>
              )}
            </button>
            <button
              onClick={() => onNavigate && onNavigate('expiry')}
              data-testid="pharmacist-manage-expiry-btn"
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white hover:bg-slate-50 text-slate-700 border border-slate-200 font-medium transition"
            >
              <ArchiveX className="w-3.5 h-3.5 text-slate-500" />
              <span>Expiry & Quarantine</span>
              {expiredList.length > 0 && (
                <span className="ml-0.5 px-1.5 py-0.5 rounded-md bg-slate-100 text-slate-700 text-[10px] font-semibold">
                  {expiredList.length}
                </span>
              )}
            </button>
            <button
              onClick={() => onNavigate && onNavigate('medicines')}
              data-testid="pharmacist-view-inventory-btn"
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-white hover:bg-slate-50 text-slate-700 border border-slate-200 font-medium transition"
            >
              <Boxes className="w-3.5 h-3.5 text-slate-500" />
              <span>Catalog & Batches</span>
            </button>
          </div>
        </div>

        <div className="w-full h-2 bg-slate-100 rounded-full overflow-hidden flex">
          <div
            className="h-full bg-emerald-500 transition-all duration-300"
            style={{ width: `${healthyStockPct}%` }}
          />
          {totalQuarantined > 0 && (
            <div
              className="h-full bg-rose-400 transition-all duration-300"
              style={{ width: `${100 - healthyStockPct}%` }}
            />
          )}
        </div>
      </div>

      {/* Row 1 Operational Grid: Live Stock & Reorder Monitor + FEFO Dispense Schedule */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        {/* Inventory Stock & Replenishment Monitor */}
        <div
          data-testid="pharmacist-reorder-queue"
          className="bg-white rounded-2xl border border-slate-200/80 shadow-xs overflow-hidden flex flex-col"
        >
          <div className="px-5 py-3.5 border-b border-slate-100 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Pill className="w-4 h-4 text-emerald-600" />
              <h3 className="text-xs font-semibold text-slate-800 uppercase tracking-wider">
                Live Stock & Replenishment ({stockMonitorRows.length})
              </h3>
            </div>
            <button
              onClick={() => openQuickRequest('', 50, '')}
              className="text-xs font-semibold text-emerald-700 hover:underline"
            >
              + Request Medicine
            </button>
          </div>
          <div className="p-4 flex-1">
            <ErrorBoundary title="Stock Monitor Error">
              {loading ? (
                <LoadingSpinner text="Loading live stock levels..." />
              ) : stockMonitorRows.length === 0 ? (
                <EmptyState
                  title="No medicines in catalog"
                  message="Medicines added to the catalog will appear here."
                />
              ) : (
                <div className="max-h-[270px] overflow-y-auto overflow-x-auto">
                  <table className="w-full text-left text-xs">
                    <thead className="sticky top-0 bg-white border-b border-slate-100">
                      <tr>
                        <th className="py-2">Medicine</th>
                        <th className="py-2 text-right">Stock</th>
                        <th className="py-2 text-right">Cutoff</th>
                        <th className="py-2 text-center">Status</th>
                        <th className="py-2 text-right">Action</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-50">
                      {stockMonitorRows.map((m) => {
                        const qty = Number(m.saleableStock ?? 0);
                        const suggestedQty = m.suggestedOrderQty ?? Math.max(50, threshold * 2 - qty);
                        const status = m.status || (qty <= threshold ? 'LOW_STOCK' : 'IN_STOCK');
                        return (
                          <tr key={m.medicineId} className="hover:bg-slate-50/70">
                            <td className="py-2.5">
                              <span className="font-semibold text-slate-800 block">{m.medicineName}</span>
                              <span className="text-[11px] text-slate-400">{m.category}</span>
                            </td>
                            <td className="py-2.5 text-right font-semibold text-slate-900">{qty}</td>
                            <td className="py-2.5 text-right text-slate-500">{m.reorderLevel ?? threshold}</td>
                            <td className="py-2.5 text-center">
                              <span
                                className={`px-2 py-0.5 rounded text-[10px] font-semibold ${status === 'OUT_OF_STOCK'
                                  ? 'bg-rose-100 text-rose-800'
                                  : status === 'LOW_STOCK'
                                    ? 'bg-amber-100 text-amber-800'
                                    : 'bg-emerald-100 text-emerald-800'
                                  }`}
                              >
                                {status}
                              </span>
                            </td>
                            <td className="py-2.5 text-right">
                              <button
                                type="button"
                                data-testid={`quick-request-btn-${m.medicineId}`}
                                onClick={() =>
                                  openQuickRequest(
                                    m.medicineId,
                                    suggestedQty,
                                    status === 'IN_STOCK'
                                      ? 'Proactive shelf restock'
                                      : `Low stock (${qty} units remaining)`
                                  )
                                }
                                className="text-emerald-700 hover:text-emerald-900 font-semibold"
                              >
                                Request
                              </button>
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              )}
            </ErrorBoundary>
          </div>
        </div>

        {/* FEFO Dispense Schedule & Batch Expiries */}
        <div
          data-testid="pharmacist-expiring-watchlist"
          className="bg-white rounded-2xl border border-slate-200/80 shadow-xs overflow-hidden flex flex-col"
        >
          <div className="px-5 py-3.5 border-b border-slate-100 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Clock className="w-4 h-4 text-indigo-600" />
              <h3 className="text-xs font-semibold text-slate-800 uppercase tracking-wider">
                FEFO Dispense Schedule & Batch Expiries ({fefoRows.length})
              </h3>
            </div>
            <button
              onClick={() => onNavigate && onNavigate('medicines')}
              className="text-xs font-semibold text-emerald-700 hover:underline inline-flex items-center gap-1"
            >
              View Batches
              <ArrowRight className="w-3 h-3" />
            </button>
          </div>
          <div className="p-4 flex-1">
            {loading ? (
              <LoadingSpinner text="Loading FEFO batches..." />
            ) : fefoRows.length === 0 ? (
              <EmptyState
                title="No active FEFO batches"
                message="Saleable inventory batches ordered by expiry date appear here."
              />
            ) : (
              <div className="max-h-[270px] overflow-y-auto overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead className="sticky top-0 bg-white border-b border-slate-100">
                    <tr>
                      <th className="py-2">Batch #</th>
                      <th className="py-2">Medicine</th>
                      <th className="py-2">Expiry</th>
                      <th className="py-2 text-right">Qty</th>
                      <th className="py-2 text-right">Window</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-50">
                    {fefoRows.map((b) => {
                      const days = b.daysToExpiry != null ? Number(b.daysToExpiry) : daysUntil(b.expiryDate);
                      return (
                        <tr key={b.batchNumber} className="hover:bg-slate-50/70">
                          <td className="py-2.5 font-mono font-semibold text-slate-800">{b.batchNumber}</td>
                          <td className="py-2.5">
                            <span className="font-medium text-slate-800 block">
                              {b.medicineName || b.medicineId}
                            </span>
                            {b.medicineName && (
                              <span className="font-mono text-[10px] text-slate-400">{b.medicineId}</span>
                            )}
                          </td>
                          <td className="py-2.5 text-slate-600">{b.expiryDate}</td>
                          <td className="py-2.5 text-right font-semibold text-slate-900">{b.quantity}</td>
                          <td className="py-2.5 text-right">
                            <span
                              className={`px-2 py-0.5 rounded text-[10px] font-semibold ${days !== null && days <= 7
                                ? 'bg-rose-100 text-rose-800'
                                : days !== null && days <= 30
                                  ? 'bg-amber-100 text-amber-800'
                                  : 'bg-emerald-50 text-emerald-700'
                                }`}
                            >
                              {days !== null ? `${days}d left` : 'Active'}
                            </span>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Row 2 Operational Grid: Supplier Purchase Orders + Recent Deliveries / Expiry Alerts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        {/* Supplier Purchase Orders (Waiting + Recent) */}
        <div
          data-testid="pharmacist-waiting-pos"
          className="bg-white rounded-2xl border border-slate-200/80 shadow-xs overflow-hidden flex flex-col"
        >
          <div className="px-5 py-3.5 border-b border-slate-100 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Truck className="w-4 h-4 text-emerald-600" />
              <h3 className="text-xs font-semibold text-slate-800 uppercase tracking-wider">
                Supplier Purchase Orders ({purchaseOrdersList.length})
              </h3>
            </div>
            <button
              onClick={() => onNavigate && onNavigate('purchases')}
              className="text-xs font-semibold text-emerald-700 hover:underline inline-flex items-center gap-1"
            >
              Open Checklist
              <ArrowRight className="w-3 h-3" />
            </button>
          </div>
          <div className="p-4 flex-1">
            {loading ? (
              <LoadingSpinner text="Loading purchase orders..." />
            ) : purchaseOrdersList.length === 0 ? (
              <EmptyState
                title="No purchase orders yet"
                message="Supplier orders placed by Admin appear here for verification."
              />
            ) : (
              <div className="max-h-[260px] overflow-y-auto space-y-2.5 pr-1">
                {purchaseOrdersList.map((po) => {
                  const total = po.totalItems ?? po.items?.length ?? 0;
                  const received = po.receivedCount ?? (po.items || []).filter((i) => i.received).length;
                  const isReceived = po.status === 'RECEIVED';
                  const pct = total > 0 ? Math.round((received / total) * 100) : isReceived ? 100 : 0;
                  return (
                    <div
                      key={po.orderId}
                      className="p-3 rounded-xl border border-slate-100 bg-slate-50/50 space-y-2"
                    >
                      <div className="flex items-center justify-between gap-2">
                        <div>
                          <span className="font-mono font-semibold text-xs text-slate-900">{po.orderId}</span>
                          <span className="text-xs text-slate-600 ml-2">{po.supplierName}</span>
                        </div>
                        <span
                          className={`px-2 py-0.5 rounded-full text-[10px] font-semibold ${isReceived
                            ? 'bg-emerald-100 text-emerald-800'
                            : 'bg-amber-100 text-amber-800'
                            }`}
                        >
                          {received}/{total} • {po.status}
                        </span>
                      </div>
                      <div className="w-full h-1.5 bg-slate-200 rounded-full overflow-hidden">
                        <div
                          className={`h-full rounded-full ${isReceived ? 'bg-emerald-500' : 'bg-amber-500'}`}
                          style={{ width: `${pct}%` }}
                        />
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        </div>

        {/* Recent Incoming Deliveries & Expiry Alerts */}
        <div
          data-testid="pharmacist-compliance-and-deliveries"
          className="bg-white rounded-2xl border border-slate-200/80 shadow-xs overflow-hidden flex flex-col"
        >
          <div className="px-5 py-3 border-b border-slate-100 flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-1 bg-slate-100 p-1 rounded-xl text-xs">
              <button
                type="button"
                onClick={() => setActivityTab('deliveries')}
                className={`px-3 py-1 rounded-lg font-semibold transition ${activityTab === 'deliveries'
                  ? 'bg-white text-slate-900 shadow-xs'
                  : 'text-slate-500 hover:text-slate-800'
                  }`}
              >
                Recent Deliveries ({recentPurchases.length})
              </button>
              <button
                type="button"
                onClick={() => setActivityTab('compliance')}
                className={`px-3 py-1 rounded-lg font-semibold transition ${activityTab === 'compliance'
                  ? 'bg-white text-slate-900 shadow-xs'
                  : 'text-slate-500 hover:text-slate-800'
                  }`}
              >
                Expired & Quarantine ({expiredList.length})
              </button>
            </div>
            <button
              onClick={() =>
                onNavigate && onNavigate(activityTab === 'compliance' ? 'expiry' : 'purchases')
              }
              className="text-xs font-semibold text-emerald-700 hover:underline inline-flex items-center gap-1"
            >
              {activityTab === 'compliance' ? 'Manage Expiry' : 'View All Logs'}
              <ArrowRight className="w-3 h-3" />
            </button>
          </div>

          <div className="p-4 flex-1">
            {activityTab === 'compliance' ? (
              <ErrorBoundary title="Expired Batches Error">
                {loading ? (
                  <LoadingSpinner text="Checking batch expiries..." />
                ) : expiredList.length === 0 && quarantinedList.length === 0 ? (
                  <EmptyState
                    title="Zero expired or quarantined stock"
                    message="All active inventory batches are within shelf life."
                  />
                ) : (
                  <div className="max-h-[260px] overflow-y-auto overflow-x-auto">
                    <table className="w-full text-left text-xs">
                      <thead className="sticky top-0 bg-white border-b border-slate-100">
                        <tr>
                          <th className="py-2">Batch #</th>
                          <th className="py-2">Med ID</th>
                          <th className="py-2">Expiry Date</th>
                          <th className="py-2 text-right">Qty</th>
                          <th className="py-2 text-right">State</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-50">
                        {(expiredList.length > 0 ? expiredList : quarantinedList).map((b) => (
                          <tr key={b.batchNumber} className="hover:bg-slate-50/70">
                            <td className="py-2.5 font-mono font-semibold text-rose-700">{b.batchNumber}</td>
                            <td className="py-2.5 font-mono text-slate-600">{b.medicineId}</td>
                            <td className="py-2.5 text-slate-600">{b.expiryDate}</td>
                            <td className="py-2.5 text-right font-semibold text-slate-900">{b.quantity}</td>
                            <td className="py-2.5 text-right">
                              <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-rose-100 text-rose-800">
                                {expiredList.some((e) => e.batchNumber === b.batchNumber)
                                  ? 'EXPIRED'
                                  : 'QUARANTINED'}
                              </span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </ErrorBoundary>
            ) : recentPurchases.length === 0 ? (
              <EmptyState
                title="No recent deliveries"
                message="Verified purchase receipts from suppliers will appear here."
              />
            ) : (
              <div className="max-h-[260px] overflow-y-auto overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead className="sticky top-0 bg-white border-b border-slate-100">
                    <tr>
                      <th className="py-2">Purchase ID</th>
                      <th className="py-2">Medicine</th>
                      <th className="py-2">Batch</th>
                      <th className="py-2 text-right">Qty</th>
                      <th className="py-2 text-right">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-50">
                    {recentPurchases.map((p) => (
                      <tr key={p.purchaseId} className="hover:bg-slate-50/70">
                        <td className="py-2.5 font-mono font-semibold text-slate-700">{p.purchaseId}</td>
                        <td className="py-2.5 font-medium text-slate-800">{p.medicineName}</td>
                        <td className="py-2.5 font-mono text-slate-500">{p.batchNumber}</td>
                        <td className="py-2.5 text-right font-semibold text-slate-900">{p.quantity}</td>
                        <td className="py-2.5 text-right">
                          <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-emerald-100 text-emerald-800">
                            {p.approvalStatus || 'APPROVED'}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Quick Request Medicine to Admin Modal */}
      {showRequestModal && (
        <div
          data-testid="dashboard-purchase-request-modal"
          className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4"
        >
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200">
            <h3 className="text-base font-semibold text-slate-900 mb-1">Request Medicine to Admin</h3>
            <p className="text-xs text-slate-500 mb-4">
              Send a replenishment request to Admin so they can order stock from an approved supplier.
            </p>

            <form onSubmit={handleSubmitRequest} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Medicine</label>
                <select
                  required
                  value={requestForm.medicineId}
                  onChange={(e) => setRequestForm({ ...requestForm, medicineId: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:ring-1 focus:ring-emerald-500 focus:outline-none"
                >
                  {requestModalOptions.length > 0 ? (
                    requestModalOptions.map((m) => (
                      <option key={m.id} value={m.id}>
                        {m.name} ({m.id})
                      </option>
                    ))
                  ) : (
                    <option value={requestForm.medicineId}>{requestForm.medicineId}</option>
                  )}
                </select>
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Requested Quantity</label>
                <input
                  type="number"
                  required
                  min="1"
                  value={requestForm.quantity}
                  onChange={(e) =>
                    setRequestForm({ ...requestForm, quantity: parseInt(e.target.value, 10) || 1 })
                  }
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:ring-1 focus:ring-emerald-500 focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Notes / Reason</label>
                <input
                  type="text"
                  required
                  value={requestForm.reason}
                  onChange={(e) => setRequestForm({ ...requestForm, reason: e.target.value })}
                  placeholder="e.g. Shelf stock below safety level"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:ring-1 focus:ring-emerald-500 focus:outline-none"
                />
              </div>
              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowRequestModal(false)}
                  className="px-3.5 py-2 text-slate-600 hover:bg-slate-100 rounded-lg transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submittingRequest}
                  className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold rounded-lg transition disabled:opacity-50"
                >
                  {submittingRequest ? 'Sending...' : 'Send Request to Admin'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
