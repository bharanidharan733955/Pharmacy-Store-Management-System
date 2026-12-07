import React, { useState, useEffect } from 'react';
import { FileText, IndianRupee, Package, Receipt } from 'lucide-react';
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
    return <LoadingSpinner text="Generating sales and inventory reports..." />;
  }

  if (error) {
    return <ErrorBanner title="Failed to Load Reports" message={error.message} onRetry={fetchReport} />;
  }

  const categoryEntries = Object.entries(report?.categoryStock || {});

  return (
    <div data-testid="reports-page" className="space-y-6">
      <div>
        <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">Sales & Inventory Reports</h2>
        <p className="text-sm text-slate-500">Cumulative revenue, stock distribution by category, and transaction audit.</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Cumulative Revenue"
          value={`₹${(report?.totalRevenue || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 })}`}
          subtitle={`${report?.totalInvoices || 0} total invoices`}
          icon={IndianRupee}
          color="emerald"
        />
        <StatCard
          title="Saleable Inventory"
          value={report?.saleableUnits || 0}
          subtitle={`${report?.expiredUnits || 0} expired units`}
          icon={Package}
          color="blue"
        />
        <StatCard
          title="Purchase Entries"
          value={report?.totalPurchases || 0}
          subtitle={`${report?.totalSuppliers || 0} suppliers`}
          icon={FileText}
          color="amber"
        />
        <StatCard
          title="Catalog Medicines"
          value={report?.totalMedicines || 0}
          subtitle="Registered SKUs"
          icon={Receipt}
          color="purple"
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
          <h3 className="text-base font-bold text-slate-900 mb-4">Recent Invoices</h3>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400">
                <tr>
                  <th className="pb-2">Invoice ID</th>
                  <th className="pb-2">Medicine</th>
                  <th className="pb-2 text-right">Qty</th>
                  <th className="pb-2 text-right">Total</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {(report?.recentInvoices || []).map((inv) => (
                  <tr key={inv.invoiceId}>
                    <td className="py-2 font-mono font-bold text-slate-700">{inv.invoiceId}</td>
                    <td className="py-2 text-slate-700">{inv.medicineName}</td>
                    <td className="py-2 text-right text-slate-600">{inv.quantity}</td>
                    <td className="py-2 text-right font-bold text-emerald-700">₹{inv.totalAmount.toFixed(2)}</td>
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
