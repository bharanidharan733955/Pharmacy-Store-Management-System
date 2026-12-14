import React, { useState, useEffect } from 'react';
import { FileText, IndianRupee, Package, Receipt, CreditCard } from 'lucide-react';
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
    return <LoadingSpinner text="Generating sales, GST, purchase, and valuation reports..." />;
  }

  if (error) {
    return <ErrorBanner title="Failed to Load Reports" message={error.message} onRetry={fetchReport} />;
  }

  const categoryEntries = Object.entries(report?.categoryStock || {});
  const paymentEntries = Object.entries(report?.paymentMethodBreakdown || {});

  return (
    <div data-testid="reports-page" className="space-y-6">
      <div>
        <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">Financial, GST & Inventory Reports</h2>
        <p className="text-sm text-slate-500">
          Revenue analytics, GST collections, purchase expenditure, stock valuation, and transaction audit.
        </p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Cumulative Revenue"
          value={`₹${Number(report?.totalRevenue || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}`}
          subtitle={`${report?.paidInvoicesCount ?? report?.totalInvoices ?? 0} active / ${report?.cancelledOrRefundedCount ?? 0} voided`}
          icon={IndianRupee}
          color="emerald"
        />
        <StatCard
          title="Total GST Collected"
          value={`₹${Number(report?.totalGstCollected || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}`}
          subtitle="Tax liability across paid sales"
          icon={Receipt}
          color="purple"
        />
        <StatCard
          title="Purchase Expenditure"
          value={`₹${Number(report?.totalPurchaseSpend || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}`}
          subtitle={`${report?.totalPurchases || 0} inward orders (${report?.totalSuppliers || 0} suppliers)`}
          icon={FileText}
          color="amber"
        />
        <StatCard
          title="Stock Valuation"
          value={`₹${Number(report?.stockValuation || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}`}
          subtitle={`${report?.saleableUnits || 0} saleable / ${report?.quarantinedUnits ?? report?.expiredUnits ?? 0} quarantined`}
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
                <span className="font-bold text-emerald-700">{units} units</span>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
          <div className="flex items-center gap-2 mb-4">
            <CreditCard className="w-4 h-4 text-blue-600" />
            <h3 className="text-base font-bold text-slate-900">Revenue by Payment Method</h3>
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
          <h3 className="text-base font-bold text-slate-900 mb-4">Recent Sales Transactions</h3>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400">
                <tr>
                  <th className="pb-2">Invoice ID</th>
                  <th className="pb-2">Items</th>
                  <th className="pb-2 text-right">GST</th>
                  <th className="pb-2 text-center">Status</th>
                  <th className="pb-2 text-right">Total</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {(report?.recentInvoices || []).map((inv) => (
                  <tr key={inv.invoiceId}>
                    <td className="py-2 font-mono font-bold text-slate-700">{inv.invoiceId}</td>
                    <td className="py-2 text-slate-700">{inv.itemsSummary || inv.medicineName}</td>
                    <td className="py-2 text-right text-slate-500">₹{Number(inv.gstAmount ?? 0).toFixed(2)}</td>
                    <td className="py-2 text-center">
                      <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-slate-100 text-slate-700">
                        {inv.status || 'PAID'}
                      </span>
                    </td>
                    <td className="py-2 text-right font-bold text-emerald-700">₹{Number(inv.totalAmount).toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
          <h3 className="text-base font-bold text-slate-900 mb-4">Recent Purchase Transactions</h3>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400">
                <tr>
                  <th className="pb-2">Purchase ID</th>
                  <th className="pb-2">Supplier</th>
                  <th className="pb-2">Medicine</th>
                  <th className="pb-2 text-right">Qty</th>
                  <th className="pb-2 text-center">Approval</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {(report?.recentPurchases || []).map((p) => (
                  <tr key={p.purchaseId}>
                    <td className="py-2 font-mono font-bold text-slate-700">{p.purchaseId}</td>
                    <td className="py-2 text-slate-600">{p.supplierName}</td>
                    <td className="py-2 text-slate-800">{p.medicineName}</td>
                    <td className="py-2 text-right font-bold">{p.quantity}</td>
                    <td className="py-2 text-center">
                      <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-slate-100 text-slate-700">
                        {p.approvalStatus || 'APPROVED'}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
