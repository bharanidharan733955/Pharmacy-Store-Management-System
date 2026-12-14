import React, { useState, useEffect } from 'react';
import { Receipt, Search, Printer, XCircle, RotateCcw, X } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../context/ToastContext';
import { useAuth } from '../context/AuthContext';

export function InvoicesPage({ role }) {
  const auth = useAuth();
  const effectiveRole = role || auth?.role;
  const isAdmin = effectiveRole === 'ADMIN';
  const { addToast } = useToast();

  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [receiptInvoice, setReceiptInvoice] = useState(null);
  const [actionModal, setActionModal] = useState(null);
  const [actionReason, setActionReason] = useState('');
  const [submittingAction, setSubmittingAction] = useState(false);

  const fetchInvoices = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = api.getInvoiceDetails
        ? await api.getInvoiceDetails().catch(() => api.getInvoices())
        : await api.getInvoices();
      setInvoices(data);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchInvoices();
  }, [effectiveRole]);

  const handleConfirmAction = async (e) => {
    e.preventDefault();
    if (!actionModal) return;
    setSubmittingAction(true);
    try {
      if (actionModal.type === 'cancel') {
        await api.cancelInvoice(actionModal.invoice.invoiceId, actionReason || 'Cancelled by Admin');
        addToast({ type: 'success', message: `Cancelled invoice ${actionModal.invoice.invoiceId}.` });
      } else {
        await api.refundInvoice(actionModal.invoice.invoiceId, actionReason || 'Refunded by Admin');
        addToast({ type: 'success', message: `Refunded invoice ${actionModal.invoice.invoiceId}.` });
      }
      setActionModal(null);
      setActionReason('');
      fetchInvoices();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmittingAction(false);
    }
  };

  const filtered = invoices.filter(
    (inv) =>
      inv.invoiceId?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      inv.medicineName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      inv.itemsSummary?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      inv.status?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div data-testid="invoices-page" className="space-y-6">
      <div>
        <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">Sales Invoices & Receipts</h2>
        <p className="text-sm text-slate-500">
          GST-itemized counter transactions, printable customer receipts{isAdmin ? ', and cancellations/refunds' : ''}.
        </p>
      </div>

      {error && <ErrorBanner title="Failed to Load Invoices" message={error.message} onRetry={fetchInvoices} />}

      <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs space-y-4">
        <div className="relative max-w-sm">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
          <input
            type="text"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            placeholder="Search by Invoice ID, medicine, or status..."
            className="w-full pl-9 pr-3 py-1.5 text-xs bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:outline-none"
          />
        </div>

        {loading ? (
          <LoadingSpinner text="Loading invoices..." />
        ) : filtered.length === 0 ? (
          <EmptyState title="No invoices found" message="Sales invoices generated at POS appear here." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400 font-medium">
                <tr>
                  <th className="pb-2">Invoice #</th>
                  <th className="pb-2">Items Sold</th>
                  <th className="pb-2 text-right">Qty</th>
                  <th className="pb-2 text-right">GST</th>
                  <th className="pb-2 text-right">Total Amount</th>
                  <th className="pb-2 text-center">Payment</th>
                  <th className="pb-2 text-center">Status</th>
                  <th className="pb-2 text-right">Timestamp</th>
                  <th className="pb-2 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {filtered.map((inv) => {
                  const status = inv.status || 'PAID';
                  return (
                    <tr key={inv.invoiceId} className="hover:bg-slate-50/70">
                      <td className="py-2.5 font-mono font-bold text-blue-600 flex items-center gap-1.5">
                        <Receipt className="w-3.5 h-3.5 text-slate-400" />
                        {inv.invoiceId}
                      </td>
                      <td className="py-2.5 font-medium text-slate-800">{inv.itemsSummary || inv.medicineName}</td>
                      <td className="py-2.5 text-right font-medium text-slate-600">{inv.quantity}</td>
                      <td className="py-2.5 text-right text-slate-600">
                        ₹{Number(inv.gstAmount ?? 0).toFixed(2)}
                      </td>
                      <td className="py-2.5 text-right font-bold text-emerald-700">
                        ₹{Number(inv.totalAmount).toFixed(2)}
                      </td>
                      <td className="py-2.5 text-center font-semibold text-slate-600">
                        {inv.paymentMethod || 'CASH'}
                      </td>
                      <td className="py-2.5 text-center">
                        <span
                          className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                            status === 'CANCELLED'
                              ? 'bg-rose-100 text-rose-800'
                              : status === 'REFUNDED'
                                ? 'bg-amber-100 text-amber-800'
                                : 'bg-emerald-100 text-emerald-800'
                          }`}
                        >
                          {status}
                        </span>
                      </td>
                      <td className="py-2.5 text-right text-slate-500 font-mono text-[11px]">{inv.timestamp}</td>
                      <td className="py-2.5 text-right space-x-1">
                        <button
                          onClick={() => setReceiptInvoice(inv)}
                          data-testid={`print-invoice-${inv.invoiceId}`}
                          className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-slate-100 hover:bg-blue-50 text-slate-700 hover:text-blue-700 font-semibold"
                        >
                          <Printer className="w-3 h-3" />
                          Receipt
                        </button>
                        {isAdmin && status === 'PAID' && (
                          <>
                            <button
                              onClick={() => setActionModal({ type: 'cancel', invoice: inv })}
                              data-testid={`cancel-invoice-${inv.invoiceId}`}
                              className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-rose-50 hover:bg-rose-100 text-rose-700 font-semibold"
                            >
                              <XCircle className="w-3 h-3" />
                              Cancel
                            </button>
                            <button
                              onClick={() => setActionModal({ type: 'refund', invoice: inv })}
                              data-testid={`refund-invoice-${inv.invoiceId}`}
                              className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-amber-50 hover:bg-amber-100 text-amber-700 font-semibold"
                            >
                              <RotateCcw className="w-3 h-3" />
                              Refund
                            </button>
                          </>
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

      {/* Printable Receipt Modal */}
      {receiptInvoice && (
        <div data-testid="receipt-modal" className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200 space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <div>
                <h3 className="text-base font-bold text-slate-900">Pharmacy Customer Receipt</h3>
                <p className="text-xs font-mono text-slate-500">{receiptInvoice.invoiceId}</p>
              </div>
              <button onClick={() => setReceiptInvoice(null)} className="p-1 hover:bg-slate-100 rounded-lg">
                <X className="w-4 h-4 text-slate-500" />
              </button>
            </div>

            <div className="text-xs space-y-2 border-b border-dashed border-slate-200 pb-3">
              <div className="flex justify-between">
                <span className="text-slate-500">Date & Time:</span>
                <span className="font-mono text-slate-800">{receiptInvoice.timestamp}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">Items Sold:</span>
                <span className="font-semibold text-slate-800 text-right max-w-[220px]">
                  {receiptInvoice.itemsSummary || `${receiptInvoice.medicineName} x ${receiptInvoice.quantity}`}
                </span>
              </div>
              {receiptInvoice.batchNumber && (
                <div className="flex justify-between">
                  <span className="text-slate-500">Batch (FEFO):</span>
                  <span className="font-mono text-slate-700">{receiptInvoice.batchNumber}</span>
                </div>
              )}
              {receiptInvoice.prescriptionReference && (
                <div className="flex justify-between">
                  <span className="text-slate-500">Rx Reference:</span>
                  <span className="font-mono text-amber-800">{receiptInvoice.prescriptionReference}</span>
                </div>
              )}
              <div className="flex justify-between">
                <span className="text-slate-500">Payment Mode:</span>
                <span className="font-bold text-slate-800">{receiptInvoice.paymentMethod || 'CASH'}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">Status:</span>
                <span className="font-bold text-emerald-700">{receiptInvoice.status || 'PAID'}</span>
              </div>
            </div>

            <div className="text-xs space-y-1.5">
              <div className="flex justify-between text-slate-600">
                <span>Subtotal (Excl. GST)</span>
                <span>
                  ₹
                  {Number(
                    receiptInvoice.subtotalAmount ??
                      Math.max(0, Number(receiptInvoice.totalAmount) - Number(receiptInvoice.gstAmount ?? 0))
                  ).toFixed(2)}
                </span>
              </div>
              <div className="flex justify-between text-slate-600">
                <span>GST</span>
                <span>₹{Number(receiptInvoice.gstAmount ?? 0).toFixed(2)}</span>
              </div>
              <div className="flex justify-between text-sm font-bold text-slate-900 pt-1.5 border-t border-slate-100">
                <span>Grand Total</span>
                <span>₹{Number(receiptInvoice.totalAmount).toFixed(2)}</span>
              </div>
            </div>

            <div className="pt-2 flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => setReceiptInvoice(null)}
                className="px-3.5 py-2 text-xs text-slate-600 hover:bg-slate-100 rounded-lg"
              >
                Close
              </button>
              <button
                type="button"
                onClick={() => window.print && window.print()}
                className="inline-flex items-center gap-1.5 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-xs font-bold rounded-lg"
              >
                <Printer className="w-3.5 h-3.5" />
                Print Receipt
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Cancel / Refund Confirmation Modal */}
      {actionModal && (
        <div className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200">
            <h3 className="text-base font-bold text-slate-900 mb-1">
              {actionModal.type === 'cancel' ? 'Authorize Invoice Cancellation' : 'Authorize Invoice Refund'}
            </h3>
            <p className="text-xs text-slate-500 mb-4">
              Invoice <span className="font-mono font-bold">{actionModal.invoice.invoiceId}</span> — ₹
              {Number(actionModal.invoice.totalAmount).toFixed(2)}
            </p>
            <form onSubmit={handleConfirmAction} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Authorization Reason</label>
                <input
                  type="text"
                  required
                  value={actionReason}
                  onChange={(e) => setActionReason(e.target.value)}
                  placeholder="Enter reason for audit log..."
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div className="pt-2 flex justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setActionModal(null)}
                  className="px-3 py-2 text-slate-600 hover:bg-slate-100 rounded-lg"
                >
                  Back
                </button>
                <button
                  type="submit"
                  disabled={submittingAction}
                  className="px-4 py-2 bg-rose-600 hover:bg-rose-700 text-white font-bold rounded-lg disabled:opacity-50"
                >
                  {submittingAction
                    ? 'Processing...'
                    : actionModal.type === 'cancel'
                      ? 'Confirm Cancel'
                      : 'Confirm Refund'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
