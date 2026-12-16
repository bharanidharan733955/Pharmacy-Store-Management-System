import React, { useState, useEffect, useCallback } from 'react';
import {
  FileText,
  IndianRupee,
  Package,
  Receipt,
  CreditCard,
  RotateCcw,
  TrendingUp,
  Percent,
  ShoppingBag,
  AlertTriangle,
  Filter,
} from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';
import { StatCard } from '../components/common/StatCard';

function formatInr(value) {
  const num = Number(value || 0);
  return `₹${num.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
}

function ProfitBarChart({ title, items, labelKey, emptyMessage, testId }) {
  const maxAbs = items.reduce((max, item) => Math.max(max, Math.abs(Number(item.grossProfit || 0))), 0) || 1;

  return (
    <div data-testid={testId} className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-base font-bold text-slate-900">{title}</h3>
        <span className="text-[11px] font-medium text-slate-400">Net Sales − COGS (excl. GST)</span>
      </div>
      {items.length === 0 ? (
        <EmptyState title="No profit data" message={emptyMessage} />
      ) : (
        <div className="space-y-3 max-h-72 overflow-y-auto pr-1">
          {items.map((item, idx) => {
            const gp = Number(item.grossProfit || 0);
            const widthPct = Math.max(4, Math.round((Math.abs(gp) / maxAbs) * 100));
            const isNegative = gp < 0;
            return (
              <div key={`${item[labelKey] || idx}`} className="space-y-1">
                <div className="flex items-center justify-between text-xs">
                  <span className="font-semibold text-slate-700 truncate max-w-[55%]">
                    {item[labelKey]}
                  </span>
                  <div className="flex items-center gap-2 font-mono">
                    <span className={`font-bold ${isNegative ? 'text-rose-600' : 'text-emerald-700'}`}>
                      {formatInr(gp)}
                    </span>
                    <span className="text-[11px] text-slate-400">
                      ({Number(item.grossMarginPercentage || 0).toFixed(2)}%)
                    </span>
                  </div>
                </div>
                <div className="w-full h-2 bg-slate-100 rounded-full overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all ${isNegative ? 'bg-rose-500' : 'bg-emerald-500'}`}
                    style={{ width: `${widthPct}%` }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}

export function ReportsPage() {
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('ALL');
  const [medicineFilter, setMedicineFilter] = useState('ALL');

  const fetchReport = useCallback(async (filters = {}) => {
    setLoading(true);
    setError(null);
    try {
      const hasFilters = Boolean(
        filters.startDate ||
        filters.endDate ||
        (filters.category && filters.category !== 'ALL') ||
        (filters.medicineId && filters.medicineId !== 'ALL')
      );
      const data = hasFilters ? await api.getReports(filters) : await api.getReports();
      setReport(data);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchReport({});
  }, [fetchReport]);

  const handleApplyFilters = (e) => {
    e.preventDefault();
    fetchReport({
      startDate,
      endDate,
      category: categoryFilter,
      medicineId: medicineFilter,
    });
  };

  const handleResetFilters = () => {
    setStartDate('');
    setEndDate('');
    setCategoryFilter('ALL');
    setMedicineFilter('ALL');
    fetchReport({});
  };

  if (loading) {
    return <LoadingSpinner text="Generating exact financial, COGS, gross profit, and inventory reports..." />;
  }

  if (error) {
    return (
      <ErrorBanner
        title="Failed to Load Reports"
        message={error.message}
        onRetry={() => fetchReport({ startDate, endDate, category: categoryFilter, medicineId: medicineFilter })}
      />
    );
  }

  const categoryEntries = Object.entries(report?.categoryStock || {});
  const categoryValuation = report?.categoryValuation || {};
  const paymentEntries = Object.entries(report?.paymentMethodBreakdown || {});
  const invoices = report?.recentInvoices || [];
  const purchases = report?.recentPurchases || [];

  const medicineProfit = report?.medicineProfit || [];
  const categoryProfit = report?.categoryProfit || [];
  const dailyProfit = report?.dailyProfit || [];
  const monthlyProfit = report?.monthlyProfit || [];
  const missingCostCount = Number(report?.missingCostRecordsCount || 0);

  const availableCategories = report?.availableCategories || [];
  const availableMedicines = report?.availableMedicines || [];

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
            Gross Profit, COGS & Inventory Reports
          </h2>
          <p className="text-sm text-slate-500">
            Batch-wise Cost of Goods Sold (COGS) analytics, net sales excluding GST, purchase spend, and inventory valuation ({report?.totalAuditLogs ?? 0} audit records).
          </p>
        </div>
        <button
          onClick={() => fetchReport({ startDate, endDate, category: categoryFilter, medicineId: medicineFilter })}
          data-testid="refresh-reports-btn"
          className="inline-flex items-center gap-2 px-3.5 py-2 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 text-xs font-semibold rounded-xl shadow-xs"
        >
          <RotateCcw className="w-3.5 h-3.5" />
          Refresh Report
        </button>
      </div>

      {/* Filters */}
      <form
        onSubmit={handleApplyFilters}
        data-testid="reports-filter-form"
        className="bg-white p-4 rounded-2xl border border-slate-200/80 shadow-xs grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3 items-end"
      >
        <div>
          <label htmlFor="report-start-date" className="block text-[11px] font-semibold text-slate-500 mb-1">
            Start Date
          </label>
          <input
            id="report-start-date"
            type="date"
            value={startDate}
            onChange={(e) => setStartDate(e.target.value)}
            className="w-full px-3 py-1.5 text-xs bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:outline-none"
          />
        </div>
        <div>
          <label htmlFor="report-end-date" className="block text-[11px] font-semibold text-slate-500 mb-1">
            End Date
          </label>
          <input
            id="report-end-date"
            type="date"
            value={endDate}
            onChange={(e) => setEndDate(e.target.value)}
            className="w-full px-3 py-1.5 text-xs bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:outline-none"
          />
        </div>
        <div>
          <label htmlFor="report-category-filter" className="block text-[11px] font-semibold text-slate-500 mb-1">
            Category
          </label>
          <select
            id="report-category-filter"
            aria-label="Filter by category"
            value={categoryFilter}
            onChange={(e) => setCategoryFilter(e.target.value)}
            className="w-full px-3 py-1.5 text-xs bg-slate-50 border border-slate-200 rounded-xl font-medium text-slate-700 focus:outline-none"
          >
            <option value="ALL">All Categories</option>
            {availableCategories.map((cat) => (
              <option key={cat} value={cat}>{cat}</option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="report-medicine-filter" className="block text-[11px] font-semibold text-slate-500 mb-1">
            Medicine
          </label>
          <select
            id="report-medicine-filter"
            aria-label="Filter by medicine"
            value={medicineFilter}
            onChange={(e) => setMedicineFilter(e.target.value)}
            className="w-full px-3 py-1.5 text-xs bg-slate-50 border border-slate-200 rounded-xl font-medium text-slate-700 focus:outline-none"
          >
            <option value="ALL">All Medicines</option>
            {availableMedicines.map((med) => (
              <option key={med.id} value={med.id}>{med.name}</option>
            ))}
          </select>
        </div>
        <div className="flex items-center gap-2">
          <button
            type="submit"
            data-testid="apply-report-filters-btn"
            className="flex-1 inline-flex items-center justify-center gap-1.5 px-3 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-xl"
          >
            <Filter className="w-3.5 h-3.5" />
            Apply
          </button>
          <button
            type="button"
            data-testid="reset-report-filters-btn"
            onClick={handleResetFilters}
            className="px-3 py-2 bg-slate-100 hover:bg-slate-200 text-slate-700 text-xs font-semibold rounded-xl"
          >
            Reset
          </button>
        </div>
      </form>

      {missingCostCount > 0 && (
        <div
          data-testid="missing-cost-warning"
          className="flex items-start gap-3 p-4 rounded-2xl bg-amber-50 border border-amber-200 text-amber-900 text-xs"
        >
          <AlertTriangle className="w-4 h-4 text-amber-600 shrink-0 mt-0.5" />
          <div>
            <p className="font-bold">Missing Historical Batch Cost Data ({missingCostCount} record{missingCostCount === 1 ? '' : 's'})</p>
            <p className="text-amber-800 mt-0.5">
              Some sold invoice items do not have an approved historical batch purchase cost recorded. Those records are flagged below instead of assuming zero cost.
            </p>
          </div>
        </div>
      )}

      {/* Primary Gross Profit & COGS KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Gross Profit"
          value={formatInr(report?.grossProfit)}
          subtitle="Net Sales (excl. GST) − COGS"
          icon={TrendingUp}
          color="emerald"
        />
        <StatCard
          title="Gross Margin %"
          value={`${Number(report?.grossMarginPercentage || 0).toFixed(2)}%`}
          subtitle="(Gross Profit / Net Sales) × 100"
          icon={Percent}
          color="blue"
        />
        <StatCard
          title="Net Sales"
          value={formatInr(report?.totalNetSales ?? report?.totalSubtotalRevenue)}
          subtitle={`Paid sales excl. GST • ${report?.paidInvoicesCount ?? 0} settled`}
          icon={IndianRupee}
          color="purple"
        />
        <StatCard
          title="Cost of Goods Sold"
          value={formatInr(report?.totalCOGS)}
          subtitle={`Batch-wise historical cost${missingCostCount > 0 ? ` • ${missingCostCount} missing cost` : ''}`}
          icon={ShoppingBag}
          color="amber"
        />
      </div>

      {/* Store Cashflow, GST, Purchase Spend & Valuation KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Cumulative Revenue"
          value={formatInr(report?.totalRevenue)}
          subtitle={`${report?.paidInvoicesCount ?? report?.totalInvoices ?? 0} paid / ${report?.cancelledOrRefundedCount ?? 0} voided (₹${Number(report?.cancelledOrRefundedTotal || 0).toFixed(2)})`}
          icon={IndianRupee}
          color="emerald"
        />
        <StatCard
          title="Total GST Collected"
          value={formatInr(report?.totalGstCollected)}
          subtitle="Excluded from Gross Profit"
          icon={Receipt}
          color="purple"
        />
        <StatCard
          title="Purchase Expenditure"
          value={formatInr(report?.totalPurchaseSpend)}
          subtitle={`${report?.approvedPurchasesCount ?? report?.totalPurchases ?? 0} approved (${report?.pendingPurchasesCount ?? 0} pending)`}
          icon={FileText}
          color="amber"
        />
        <StatCard
          title="Stock Valuation"
          value={formatInr(report?.stockValuation)}
          subtitle={`${report?.saleableUnits || 0} saleable • ${report?.expiredUnits || 0} expired • ${report?.quarantinedUnits || 0} quarantined • ${report?.returnedUnits || 0} returned`}
          icon={Package}
          color="blue"
        />
      </div>

      {/* Profit Analytics Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <ProfitBarChart
          title="Daily Gross Profit"
          items={dailyProfit}
          labelKey="date"
          emptyMessage="No daily gross profit entries for the selected filter."
          testId="chart-daily-profit"
        />
        <ProfitBarChart
          title="Monthly Gross Profit"
          items={monthlyProfit}
          labelKey="month"
          emptyMessage="No monthly gross profit entries for the selected filter."
          testId="chart-monthly-profit"
        />
        <ProfitBarChart
          title="Profit by Medicine"
          items={medicineProfit}
          labelKey="medicineName"
          emptyMessage="No medicine-level profit records for the selected filter."
          testId="chart-medicine-profit"
        />
        <ProfitBarChart
          title="Profit by Category"
          items={categoryProfit}
          labelKey="category"
          emptyMessage="No category-level profit records for the selected filter."
          testId="chart-category-profit"
        />
      </div>

      {/* Detailed Medicine Profit Table */}
      <div data-testid="medicine-profit-table-card" className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-base font-bold text-slate-900">
            Medicine-wise Gross Profit Breakdown ({medicineProfit.length})
          </h3>
          <span className="text-xs text-slate-500">Batch-level historical COGS</span>
        </div>
        {medicineProfit.length === 0 ? (
          <EmptyState
            title="No medicine profit records"
            message="No paid sales match the selected date, category, or medicine filters."
          />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400">
                <tr>
                  <th className="pb-2">Medicine</th>
                  <th className="pb-2 text-right">Sold Quantity</th>
                  <th className="pb-2 text-right">Net Sales</th>
                  <th className="pb-2 text-right">COGS</th>
                  <th className="pb-2 text-right">Gross Profit</th>
                  <th className="pb-2 text-right">Margin %</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {medicineProfit.map((row) => {
                  const gp = Number(row.grossProfit || 0);
                  return (
                    <tr key={row.medicineId || row.medicineName} className="hover:bg-slate-50/70">
                      <td className="py-2.5 font-semibold text-slate-800">
                        <div>{row.medicineName}</div>
                        <div className="text-[11px] font-normal text-slate-400">
                          {row.medicineId} &bull; {row.category}
                          {row.costMissing && (
                            <span className="ml-2 px-1.5 py-0.5 rounded bg-amber-100 text-amber-800 font-semibold">
                              Missing Cost
                            </span>
                          )}
                        </div>
                      </td>
                      <td className="py-2.5 text-right font-mono font-semibold text-slate-700">
                        {row.soldQuantity}
                      </td>
                      <td className="py-2.5 text-right font-mono text-slate-700">
                        {formatInr(row.netSales)}
                      </td>
                      <td className="py-2.5 text-right font-mono text-slate-600">
                        {row.costMissing && Number(row.cogs || 0) === 0 ? 'Missing' : formatInr(row.cogs)}
                      </td>
                      <td className={`py-2.5 text-right font-mono font-bold ${gp < 0 ? 'text-rose-600' : 'text-emerald-700'}`}>
                        {formatInr(gp)}
                      </td>
                      <td className="py-2.5 text-right font-mono font-semibold text-slate-700">
                        {Number(row.grossMarginPercentage || 0).toFixed(2)}%
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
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
                                : inv.status === 'PARTIALLY_REFUNDED'
                                  ? 'bg-blue-100 text-blue-800'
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
