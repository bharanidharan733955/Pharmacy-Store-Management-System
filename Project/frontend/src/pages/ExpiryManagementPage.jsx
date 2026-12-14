import React, { useState, useEffect } from 'react';
import { AlertTriangle, ShieldAlert, Clock, Archive, Undo2, CheckCircle2 } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../context/ToastContext';
import { useAuth } from '../context/AuthContext';

export function ExpiryManagementPage({ role }) {
  const auth = useAuth();
  const effectiveRole = role || auth?.role;
  const isPharmacist = effectiveRole === 'PHARMACIST';
  const isAdmin = effectiveRole === 'ADMIN';
  const { addToast } = useToast();

  const [batches, setBatches] = useState([]);
  const [quarantinedBatches, setQuarantinedBatches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [quarantining, setQuarantining] = useState(false);
  const [busyBatch, setBusyBatch] = useState(null);

  const fetchBatches = async () => {
    setLoading(true);
    setError(null);
    try {
      const [allData, quarantinedData] = await Promise.all([
        api.getBatchesDetailed ? api.getBatchesDetailed().catch(() => api.getBatches()) : api.getBatches(),
        api.getQuarantinedBatches ? api.getQuarantinedBatches().catch(() => []) : Promise.resolve([]),
      ]);
      setBatches(allData);
      setQuarantinedBatches(quarantinedData);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBatches();
  }, [effectiveRole]);

  const handleQuarantine = async () => {
    setQuarantining(true);
    try {
      const res = await api.quarantineExpiredBatches();
      addToast({
        type: 'success',
        message: `Declared ${res.quarantinedCount} expired batch(es) (${res.quarantinedUnits} units) as expired for Admin return.`,
      });
      fetchBatches();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setQuarantining(false);
    }
  };

  const handleDeclareExpired = async (batchNumber) => {
    setBusyBatch(batchNumber);
    try {
      await api.declareBatchExpired(batchNumber);
      addToast({
        type: 'success',
        message: `Batch ${batchNumber} declared expired. Ready for Admin to move to return.`,
      });
      fetchBatches();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setBusyBatch(null);
    }
  };

  const handleMoveToReturn = async (batchNumber) => {
    setBusyBatch(batchNumber);
    try {
      await api.moveBatchToReturn(batchNumber);
      addToast({
        type: 'success',
        message: `Batch ${batchNumber} moved to vendor return.`,
      });
      fetchBatches();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setBusyBatch(null);
    }
  };

  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const in30Days = new Date(today.getTime() + 30 * 24 * 60 * 60 * 1000);

  const isMovedToReturn = (b) => b.expiryDisposition === 'MOVED_TO_RETURN';
  const isDeclaredExpired = (b) =>
    !isMovedToReturn(b) && (b.expiryDisposition === 'DECLARED_EXPIRED' || Boolean(b.quarantined));

  const expiredBatches = batches.filter(
    (b) => !isMovedToReturn(b) && !isDeclaredExpired(b) && (b.expired || new Date(b.expiryDate) < today)
  );
  const activeBatches = batches.filter(
    (b) =>
      !isMovedToReturn(b) &&
      !isDeclaredExpired(b) &&
      !b.expired &&
      new Date(b.expiryDate) >= today &&
      b.quantity > 0
  );

  const declaredExpiredBatches =
    batches.some((b) => isDeclaredExpired(b))
      ? batches.filter((b) => isDeclaredExpired(b))
      : quarantinedBatches;

  const returnedBatches = batches.filter((b) => isMovedToReturn(b));

  return (
    <div data-testid="expiry-management-page" className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">
            Expiry, Declaration & Vendor Return
          </h2>
          <p className="text-sm text-slate-500">
            {isPharmacist
              ? 'Declare past-due or unsafe medicine batches as expired so Admin can move them to return.'
              : 'Review Pharmacist-declared expired batches and move them to vendor return.'}
          </p>
        </div>
        {isPharmacist && (
          <button
            onClick={handleQuarantine}
            disabled={quarantining || expiredBatches.length === 0}
            data-testid="quarantine-expired-btn"
            className="inline-flex items-center gap-2 px-4 py-2 bg-rose-600 hover:bg-rose-700 disabled:opacity-50 text-white text-xs font-bold rounded-xl shadow-xs transition"
          >
            <ShieldAlert className="w-4 h-4" />
            {quarantining ? 'Declaring...' : 'Quarantine Expired Batches'}
          </button>
        )}
      </div>

      {error && <ErrorBanner title="Failed to Load Expiry Data" message={error.message} onRetry={fetchBatches} />}

      {loading ? (
        <LoadingSpinner text="Inspecting batch expiry dates..." />
      ) : (
        <>
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Past-Due Expired Batches */}
            <div className="bg-white p-5 rounded-2xl border border-rose-200/80 shadow-xs">
              <div className="flex items-center gap-2 mb-4">
                <AlertTriangle className="w-5 h-5 text-rose-600" />
                <h3 className="text-base font-bold text-slate-900">
                  Unquarantined Expired Batches ({expiredBatches.length})
                </h3>
              </div>
              {expiredBatches.length === 0 ? (
                <EmptyState
                  title="No undeclared expired batches"
                  message="All past-expiry stock has been declared by Pharmacist."
                />
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full text-left text-xs">
                    <thead className="border-b border-slate-100 text-slate-400">
                      <tr>
                        <th className="pb-2">Batch</th>
                        <th className="pb-2">Medicine</th>
                        <th className="pb-2">Expired On</th>
                        <th className="pb-2 text-right">Qty</th>
                        <th className="pb-2 text-right">Action</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-50">
                      {expiredBatches.map((b) => (
                        <tr key={b.batchNumber}>
                          <td className="py-2.5 font-mono font-bold text-rose-700">{b.batchNumber}</td>
                          <td className="py-2.5 text-slate-700">{b.medicineName || b.medicineId}</td>
                          <td className="py-2.5 text-rose-600 font-semibold">{b.expiryDate}</td>
                          <td className="py-2.5 text-right font-bold text-slate-800">{b.quantity}</td>
                          <td className="py-2.5 text-right">
                            {isPharmacist ? (
                              <button
                                onClick={() => handleDeclareExpired(b.batchNumber)}
                                disabled={busyBatch === b.batchNumber}
                                data-testid={`declare-expired-btn-${b.batchNumber}`}
                                className="px-2.5 py-1 rounded-lg bg-rose-600 hover:bg-rose-700 text-white font-bold disabled:opacity-50"
                              >
                                {busyBatch === b.batchNumber ? 'Declaring...' : 'Declare Expired'}
                              </button>
                            ) : (
                              <span className="text-[11px] text-slate-400">Pharmacist declares</span>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>

            {/* Active / Expiring Soon Batches */}
            <div className="bg-white p-5 rounded-2xl border border-amber-200/80 shadow-xs">
              <div className="flex items-center gap-2 mb-4">
                <Clock className="w-5 h-5 text-amber-600" />
                <h3 className="text-base font-bold text-slate-900">
                  Active & Expiring Batches ({activeBatches.length})
                </h3>
              </div>
              {activeBatches.length === 0 ? (
                <EmptyState title="No active batches" message="No active stock batches available." />
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full text-left text-xs">
                    <thead className="border-b border-slate-100 text-slate-400">
                      <tr>
                        <th className="pb-2">Batch</th>
                        <th className="pb-2">Medicine</th>
                        <th className="pb-2">Expiry Date</th>
                        <th className="pb-2 text-right">Qty</th>
                        <th className="pb-2 text-right">Action</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-50">
                      {activeBatches.map((b) => {
                        const expSoon = new Date(b.expiryDate) <= in30Days;
                        return (
                          <tr key={b.batchNumber}>
                            <td className={`py-2.5 font-mono font-bold ${expSoon ? 'text-amber-700' : 'text-slate-700'}`}>
                              {b.batchNumber}
                            </td>
                            <td className="py-2.5 text-slate-700">{b.medicineName || b.medicineId}</td>
                            <td className={`py-2.5 font-semibold ${expSoon ? 'text-amber-700' : 'text-slate-600'}`}>
                              {b.expiryDate}
                              {expSoon && (
                                <span className="ml-1.5 px-1.5 py-0.5 rounded text-[10px] bg-amber-100 text-amber-800">
                                  Soon
                                </span>
                              )}
                            </td>
                            <td className="py-2.5 text-right font-bold text-slate-800">{b.quantity}</td>
                            <td className="py-2.5 text-right">
                              {isPharmacist ? (
                                <button
                                  onClick={() => handleDeclareExpired(b.batchNumber)}
                                  disabled={busyBatch === b.batchNumber}
                                  data-testid={`declare-expired-btn-${b.batchNumber}`}
                                  className="px-2.5 py-1 rounded-lg bg-amber-50 hover:bg-rose-600 text-amber-800 hover:text-white font-bold transition disabled:opacity-50"
                                >
                                  {busyBatch === b.batchNumber ? 'Declaring...' : 'Declare Expired'}
                                </button>
                              ) : (
                                <span className="text-[11px] text-slate-400">Active stock</span>
                              )}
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

          {/* Declared Expired — Pending Admin Move to Return */}
          <div data-testid="declared-expired-section" className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
            <div className="flex items-center gap-2 mb-4">
              <Archive className="w-5 h-5 text-rose-600" />
              <div>
                <h3 className="text-base font-bold text-slate-900">
                  Declared Expired — Awaiting Admin Return ({declaredExpiredBatches.length})
                </h3>
                <p className="text-xs text-slate-500">
                  {isAdmin
                    ? 'Click "Move to Return" to finalize vendor return for Pharmacist-declared expired batches.'
                    : 'Batches you declared expired appear here until Admin moves them to vendor return.'}
                </p>
              </div>
            </div>
            {declaredExpiredBatches.length === 0 ? (
              <EmptyState
                title="No declared expired batches awaiting return"
                message="Batches declared expired by Pharmacist will appear here for Admin return processing."
              />
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead className="border-b border-slate-100 text-slate-400">
                    <tr>
                      <th className="pb-2">Batch</th>
                      <th className="pb-2">Medicine</th>
                      <th className="pb-2">Expiry Date</th>
                      <th className="pb-2 text-right">Units Held</th>
                      <th className="pb-2">Declared By</th>
                      <th className="pb-2 text-right">Admin Return Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-50">
                    {declaredExpiredBatches.map((b) => (
                      <tr key={b.batchNumber}>
                        <td className="py-2.5 font-mono font-bold text-rose-700">{b.batchNumber}</td>
                        <td className="py-2.5 text-slate-700">{b.medicineName || b.medicineId}</td>
                        <td className="py-2.5 text-slate-600">{b.expiryDate}</td>
                        <td className="py-2.5 text-right font-bold text-slate-800">{b.quantity}</td>
                        <td className="py-2.5 text-slate-600">{b.declaredExpiredBy || 'pharmacist'}</td>
                        <td className="py-2.5 text-right">
                          {isAdmin ? (
                            <button
                              onClick={() => handleMoveToReturn(b.batchNumber)}
                              disabled={busyBatch === b.batchNumber}
                              data-testid={`move-to-return-btn-${b.batchNumber}`}
                              className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg bg-blue-600 hover:bg-blue-700 text-white font-bold disabled:opacity-50"
                            >
                              <Undo2 className="w-3.5 h-3.5" />
                              {busyBatch === b.batchNumber ? 'Moving...' : 'Move to Return'}
                            </button>
                          ) : (
                            <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-amber-100 text-amber-800">
                              Waiting for Admin Return
                            </span>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          {/* Moved to Vendor Return History */}
          <div data-testid="moved-to-return-section" className="bg-white p-5 rounded-2xl border border-emerald-200/80 shadow-xs">
            <div className="flex items-center gap-2 mb-4">
              <CheckCircle2 className="w-5 h-5 text-emerald-600" />
              <h3 className="text-base font-bold text-slate-900">
                Moved to Vendor Return ({returnedBatches.length})
              </h3>
            </div>
            {returnedBatches.length === 0 ? (
              <EmptyState
                title="No batches moved to return yet"
                message="Expired batches moved to return by Admin will appear here."
              />
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead className="border-b border-slate-100 text-slate-400">
                    <tr>
                      <th className="pb-2">Batch</th>
                      <th className="pb-2">Medicine</th>
                      <th className="pb-2">Expiry Date</th>
                      <th className="pb-2 text-right">Returned Qty</th>
                      <th className="pb-2">Declared By</th>
                      <th className="pb-2">Returned By</th>
                      <th className="pb-2 text-center">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-50">
                    {returnedBatches.map((b) => (
                      <tr key={b.batchNumber}>
                        <td className="py-2.5 font-mono font-bold text-slate-700">{b.batchNumber}</td>
                        <td className="py-2.5 text-slate-700">{b.medicineName || b.medicineId}</td>
                        <td className="py-2.5 text-slate-600">{b.expiryDate}</td>
                        <td className="py-2.5 text-right font-bold text-slate-800">{b.returnedQuantity ?? b.quantity}</td>
                        <td className="py-2.5 text-slate-600">{b.declaredExpiredBy || 'pharmacist'}</td>
                        <td className="py-2.5 text-slate-600">{b.returnedBy || 'admin'}</td>
                        <td className="py-2.5 text-center">
                          <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-100 text-emerald-800">
                            MOVED TO RETURN
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
}
