import React, { useState, useEffect } from 'react';
import { FileText, IndianRupee, Package, Receipt, CreditCard, RotateCcw } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { StatCard } from '../components/common/StatCard';

export function ReportsPage() {
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchReport = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await api.getReports();
      setReport(data);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchReport();
  }, []);

  if (loading) {
    return <LoadingSpinner text="Generating exact financial, GST, purchase, and inventory reports..." />;
  }

  if (error) {
    return <ErrorBanner title="Failed to Load Reports" message={error.message} onRetry={fetchReport} />;
  }

  const categoryEntries = Object.entries(report?.categoryStock || {});
  const categoryValuation = report?.categoryValuation || {};
  const paymentEntries = Object.entries(report?.paymentMethodBreakdown || {});
  const invoices = report?.recentInvoices || [];
  const purchases = report?.recentPurchases || [];

  const paidInvoicesSum = invoices
    .filter((i) => (i.status || 'PAID') === 'PAID')
    .reduce((acc, i) => acc + Number(i.totalAmount || 0), 0);
  const paidGstSum = invoices
    .filter((i) => (i.status || 'PAID') === 'PAID')
    .reduce((acc, i) => acc + Number(i.gstAmount || 0), 0);
  const approvedPurchaseSum = purchases
    .filter((p) => (p.approvalStatus || 'APPROVED') === 'APPROVED')
    .reduce((acc, p) => acc + Number(p.totalCost ?? (p.quantity || 0) * (p.unitCost || 0)), 0);

  return (
    <div data-testid="reports-page" className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">
            Financial, GST & Inventory Reports
          </h2>
          <p className="text-sm text-slate-500">
            Exact database-computed revenue, GST collections, approved purchase costs, and inventory valuation ({report?.totalAuditLogs ?? 0} audit records).
          </p>
        </div>
        <button
          onClick={fetchReport}
          data-testid="refresh-reports-btn"
          className="inline-flex items-center gap-2 px-3.5 py-2 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 text-xs font-semibold rounded-xl shadow-xs"
        >
          <RotateCcw className="w-3.5 h-3.5" />
          Refresh Report
        </button>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Cumulative Revenue"
          value={`₹${Number(report?.totalRevenue || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`}
          subtitle={`${report?.paidInvoicesCount ?? report?.totalInvoices ?? 0} paid / ${report?.cancelledOrRefundedCount ?? 0} voided (₹${Number(report?.cancelledOrRefundedTotal || 0).toFixed(2)})`}
          icon={IndianRupee}
          color="emerald"
        />
        <StatCard
          title="Total GST Collected"
          value={`₹${Number(report?.totalGstCollected || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`}
          subtitle={`Subtotal ₹${Number(report?.totalSubtotalRevenue ?? (Number(report?.totalRevenue || 0) - Number(report?.totalGstCollected || 0))).toFixed(2)} + GST`}
          icon={Receipt}
          color="purple"
        />
        <StatCard
          title="Purchase Expenditure"
          value={`₹${Number(report?.totalPurchaseSpend || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`}
          subtitle={`${report?.approvedPurchasesCount ?? report?.totalPurchases ?? 0} approved (${report?.pendingPurchasesCount ?? 0} pending)`}
          icon={FileText}
          color="amber"
        />
        <StatCard
          title="Stock Valuation"
          value={`₹${Number(report?.stockValuation || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`}
          subtitle={`${report?.saleableUnits || 0} saleable • ${report?.expiredUnits || 0} expired • ${report?.quarantinedUnits || 0} quarantined • ${report?.returnedUnits || 0} returned`}
          icon={Package}
          color="blue"
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
          <h3 className="text-base font-bold text-slate-900 mb-4">Saleable Stock by Category</h3>
          <div className="space-y-2.5">
            {categoryEntries.map(([category, units]) => (
              <div key={category} className="flex items-center justify-between text-xs p-2.5 rounded-xl bg-slate-50">
                <span className="font-semibold text-slate-700">{category}</span>
                <div className="text-right">
                  <span className="font-bold text-emerald-700">{units} units</span>
                  {categoryValuation[category] != null && (
                    <span className="ml-2 font-mono text-slate-500">
                      (₹{Number(categoryValuation[category]).toFixed(2)})
                    </span>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
          <div className="flex items-center gap-2 mb-4">
            <CreditCard className="w-4 h-4 text-blue-600" />
            <h3 className="text-base font-bold text-slate-900">Revenue by Payment Method (Paid)</h3>
          </div>
          {paymentEntries.length === 0 ? (
            <p className="text-xs text-slate-500">No settled payments recorded yet.</p>
          ) : (
            <div className="space-y-2.5">
              {paymentEntries.map(([method, amount]) => (
                <div key={method} className="flex items-center justify-between text-xs p-2.5 rounded-xl bg-slate-50">
                  <span className="font-semibold text-slate-700">{method}</span>
                  <span className="font-bold text-blue-700">₹{Number(amount).toFixed(2)}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
          <h3 className="text-base font-bold text-slate-900 mb-4">
            Exact Sales Ledger ({invoices.length} invoices)
          </h3>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400">
                <tr>
                  <th className="pb-2">Invoice ID</th>
                  <th className="pb-2">Items</th>
                  <th className="pb-2 text-right">Subtotal</th>
                  <th className="pb-2 text-right">GST</th>
                  <th className="pb-2 text-center">Status</th>
                  <th className="pb-2 text-right">Total</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {invoices.map((inv) => {
                  const sub =
                    inv.subtotalAmount != null
                      ? Number(inv.subtotalAmount)
                      : Number(inv.totalAmount || 0) - Number(inv.gstAmount || 0);
                  return (
                    <tr key={inv.invoiceId}>
                      <td className="py-2 font-mono font-bold text-slate-700">{inv.invoiceId}</td>
                      <td className="py-2 text-slate-700">{inv.itemsSummary || inv.medicineName}</td>
                      <td className="py-2 text-right text-slate-600">₹{sub.toFixed(2)}</td>
                      <td className="py-2 text-right text-slate-500">₹{Number(inv.gstAmount ?? 0).toFixed(2)}</td>
                      <td className="py-2 text-center">
                        <span
                          className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                            inv.status === 'CANCELLED'
                              ? 'bg-rose-100 text-rose-800'
                              : inv.status === 'REFUNDED'
                                ? 'bg-amber-100 text-amber-800'
                                : 'bg-emerald-100 text-emerald-800'
                          }`}
                        >
                          {inv.status || 'PAID'}
                        </span>
                      </td>
                      <td className="py-2 text-right font-bold text-emerald-700">
                        ₹{Number(inv.totalAmount).toFixed(2)}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
              {invoices.length > 0 && (
                <tfoot className="border-t border-slate-200 font-bold text-slate-900">
                  <tr>
                    <td colSpan={3} className="pt-2.5">Paid Sales Exact Total</td>
                    <td className="pt-2.5 text-right text-purple-700">₹{paidGstSum.toFixed(2)}</td>
                    <td />
                    <td className="pt-2.5 text-right text-emerald-700">₹{paidInvoicesSum.toFixed(2)}</td>
                  </tr>
                </tfoot>
              )}
            </table>
          </div>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
          <h3 className="text-base font-bold text-slate-900 mb-4">
            Exact Purchase Ledger ({purchases.length} entries)
          </h3>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400">
                <tr>
                  <th className="pb-2">Purchase ID</th>
                  <th className="pb-2">Medicine</th>
                  <th className="pb-2 text-right">Qty</th>
                  <th className="pb-2 text-right">Unit Cost</th>
                  <th className="pb-2 text-right">Total Cost</th>
                  <th className="pb-2 text-center">Approval</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {purchases.map((p) => {
                  const unitCost = Number(p.unitCost ?? 0);
                  const totalCost = Number(p.totalCost ?? (p.quantity || 0) * unitCost);
                  return (
                    <tr key={p.purchaseId}>
                      <td className="py-2 font-mono font-bold text-slate-700">{p.purchaseId}</td>
                      <td className="py-2 text-slate-800">{p.medicineName}</td>
                      <td className="py-2 text-right font-bold">{p.quantity}</td>
                      <td className="py-2 text-right text-slate-600">₹{unitCost.toFixed(2)}</td>
                      <td className="py-2 text-right font-bold text-slate-900">₹{totalCost.toFixed(2)}</td>
                      <td className="py-2 text-center">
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
                    </tr>
                  );
                })}
              </tbody>
              {purchases.length > 0 && (
                <tfoot className="border-t border-slate-200 font-bold text-slate-900">
                  <tr>
                    <td colSpan={4} className="pt-2.5">Approved Purchases Exact Total</td>
                    <td className="pt-2.5 text-right text-amber-700">₹{approvedPurchaseSum.toFixed(2)}</td>
                    <td />
                  </tr>
                </tfoot>
              )}
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
