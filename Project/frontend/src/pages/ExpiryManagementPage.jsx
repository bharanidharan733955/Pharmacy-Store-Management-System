import React, { useState, useEffect } from 'react';
import { AlertTriangle, ShieldAlert, Clock } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../context/ToastContext';

export function ExpiryManagementPage() {
  const { addToast } = useToast();
  const [batches, setBatches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [quarantining, setQuarantining] = useState(false);

  const fetchBatches = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await api.getBatches();
      setBatches(data);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBatches();
  }, []);

  const handleQuarantine = async () => {
    setQuarantining(true);
    try {
      const res = await api.quarantineExpiredBatches();
      addToast({
        type: 'success',
        message: `Quarantined ${res.quarantinedCount} expired batch(es) (${res.quarantinedUnits} units).`,
      });
      fetchBatches();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setQuarantining(false);
    }
  };

  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const in30Days = new Date(today.getTime() + 30 * 24 * 60 * 60 * 1000);

  const expiredBatches = batches.filter((b) => new Date(b.expiryDate) < today);
  const expiringSoonBatches = batches.filter((b) => {
    const exp = new Date(b.expiryDate);
    return exp >= today && exp <= in30Days && b.quantity > 0;
  });

  return (
    <div data-testid="expiry-management-page" className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">Expiry & Quarantine Management</h2>
          <p className="text-sm text-slate-500">Monitor expiring batches and quarantine expired stock for vendor returns.</p>
        </div>
        <button
          onClick={handleQuarantine}
          disabled={quarantining || expiredBatches.length === 0}
          data-testid="quarantine-expired-btn"
          className="inline-flex items-center gap-2 px-4 py-2 bg-rose-600 hover:bg-rose-700 disabled:opacity-50 text-white text-xs font-bold rounded-xl shadow-xs transition"
        >
          <ShieldAlert className="w-4 h-4" />
          {quarantining ? 'Quarantining...' : 'Quarantine Expired Batches'}
        </button>
      </div>

      {error && <ErrorBanner title="Failed to Load Expiry Data" message={error.message} onRetry={fetchBatches} />}

      {loading ? (
        <LoadingSpinner text="Inspecting batch expiry dates..." />
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="bg-white p-5 rounded-2xl border border-rose-200/80 shadow-xs">
            <div className="flex items-center gap-2 mb-4">
              <AlertTriangle className="w-5 h-5 text-rose-600" />
              <h3 className="text-base font-bold text-slate-900">Expired Batches ({expiredBatches.length})</h3>
            </div>
            {expiredBatches.length === 0 ? (
              <EmptyState title="No expired batches" message="All active inventory batches are within valid expiry dates." />
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead className="border-b border-slate-100 text-slate-400">
                    <tr>
                      <th className="pb-2">Batch</th>
                      <th className="pb-2">Medicine</th>
                      <th className="pb-2">Expired On</th>
                      <th className="pb-2 text-right">Qty</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-50">
                    {expiredBatches.map((b) => (
                      <tr key={b.batchNumber}>
                        <td className="py-2.5 font-mono font-bold text-rose-700">{b.batchNumber}</td>
                        <td className="py-2.5 text-slate-700">{b.medicineId}</td>
                        <td className="py-2.5 text-rose-600 font-semibold">{b.expiryDate}</td>
                        <td className="py-2.5 text-right font-bold text-slate-800">{b.quantity}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          <div className="bg-white p-5 rounded-2xl border border-amber-200/80 shadow-xs">
            <div className="flex items-center gap-2 mb-4">
              <Clock className="w-5 h-5 text-amber-600" />
              <h3 className="text-base font-bold text-slate-900">Expiring Within 30 Days ({expiringSoonBatches.length})</h3>
            </div>
            {expiringSoonBatches.length === 0 ? (
              <EmptyState title="No batches expiring soon" message="No active batches expire in the next 30 days." />
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead className="border-b border-slate-100 text-slate-400">
                    <tr>
                      <th className="pb-2">Batch</th>
                      <th className="pb-2">Medicine</th>
                      <th className="pb-2">Expiry Date</th>
                      <th className="pb-2 text-right">Qty</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-50">
                    {expiringSoonBatches.map((b) => (
                      <tr key={b.batchNumber}>
                        <td className="py-2.5 font-mono font-bold text-amber-700">{b.batchNumber}</td>
                        <td className="py-2.5 text-slate-700">{b.medicineId}</td>
                        <td className="py-2.5 text-amber-700 font-semibold">{b.expiryDate}</td>
                        <td className="py-2.5 text-right font-bold text-slate-800">{b.quantity}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
