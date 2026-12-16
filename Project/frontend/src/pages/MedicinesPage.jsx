import React, { useState, useEffect } from 'react';
import { Pill, Plus, Search, Pencil, Power, PackageCheck, Boxes } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../context/ToastContext';

export function MedicinesPage({ role }) {
  const { addToast } = useToast();
  const [medicines, setMedicines] = useState([]);
  const [batches, setBatches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('ALL');
  const [rxFilter, setRxFilter] = useState('ALL');
  const [availabilityFilter, setAvailabilityFilter] = useState('ALL');
  const [showAddModal, setShowAddModal] = useState(false);
  const [editingMed, setEditingMed] = useState(null);
  const [showAdjModal, setShowAdjModal] = useState(false);
  const [adjForm, setAdjForm] = useState({
    batchNumber: '',
    adjustmentType: 'DAMAGED',
    quantityDelta: '-5',
    reason: '',
  });
  const [submitting, setSubmitting] = useState(false);

  const [form, setForm] = useState({
    id: '',
    name: '',
    category: '',
    unitPrice: 10.0,
    gstPercent: 12.0,
    profitPercentage: 25.0,
    reorderLevel: 20,
    requiresPrescription: false,
  });

  const canManageCatalog = role === 'ADMIN' || role === 'PHARMACIST';
  const isAdmin = role === 'ADMIN';

  const fetchMedicines = async () => {
    setLoading(true);
    setError(null);
    try {
      const [data, batchData] = await Promise.all([
        api.getMedicineCatalog
          ? api.getMedicineCatalog(canManageCatalog).catch(() => api.getMedicines())
          : api.getMedicines(),
        canManageCatalog
          ? (api.getBatchesDetailed
            ? api.getBatchesDetailed().catch(() => api.getBatches().catch(() => []))
            : api.getBatches
              ? api.getBatches().catch(() => [])
              : Promise.resolve([]))
          : Promise.resolve([]),
      ]);
      setMedicines(data);
      setBatches(batchData);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  const openAdjustmentForBatch = (batchNumber) => {
    setAdjForm({
      batchNumber,
      adjustmentType: 'DAMAGED',
      quantityDelta: '-5',
      reason: '',
    });
    setShowAdjModal(true);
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
          res.status === 'PENDING' || res.status === 'PENDING_AUTHORIZATION'
            ? `Submitted adjustment ${res.adjustmentId} for Admin authorization.`
            : `Stock adjustment ${res.adjustmentId} applied.`,
      });
      setShowAdjModal(false);
      setAdjForm({ batchNumber: '', adjustmentType: 'DAMAGED', quantityDelta: '-5', reason: '' });
      fetchMedicines();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  useEffect(() => {
    fetchMedicines();
  }, [role]);

  const handleAddMedicine = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await api.addMedicine(form);
      addToast({ type: 'success', message: `Added medicine "${form.name}".` });
      setShowAddModal(false);
      setForm({
        id: '',
        name: '',
        category: '',
        unitPrice: 10.0,
        gstPercent: 12.0,
        profitPercentage: 25.0,
        reorderLevel: 20,
        requiresPrescription: false,
      });
      fetchMedicines();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  const openEditModal = (med) => {
    setEditingMed({
      id: med.id,
      name: med.name,
      category: med.category,
      unitPrice: med.unitPrice,
      gstPercent: med.gstPercent ?? 12.0,
      profitPercentage: med.profitPercentage ?? 25.0,
      latestPurchaseCost: med.latestPurchaseCost ?? null,
      reorderLevel: med.reorderLevel ?? 20,
      requiresPrescription: !!med.requiresPrescription,
    });
  };

  const handleUpdateMedicine = async (e) => {
    e.preventDefault();
    if (!editingMed) return;
    setSubmitting(true);
    try {
      await api.updateMedicine(editingMed.id, editingMed);
      addToast({ type: 'success', message: `Updated medicine "${editingMed.name}".` });
      setEditingMed(null);
      fetchMedicines();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggleActive = async (med) => {
    const isActive = med.active !== false;
    try {
      if (isActive) {
        await api.deactivateMedicine(med.id);
        addToast({ type: 'success', message: `Deactivated medicine "${med.name}".` });
      } else {
        await api.activateMedicine(med.id);
        addToast({ type: 'success', message: `Reactivated medicine "${med.name}".` });
      }
      fetchMedicines();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    }
  };

  const categories = Array.from(
    new Set(medicines.map((m) => m.category).filter(Boolean))
  ).sort();

  const filtered = medicines.filter((m) => {
    const matchesSearch =
      m.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      m.category?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      m.id?.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesCategory = categoryFilter === 'ALL' || m.category === categoryFilter;
    const matchesRx =
      rxFilter === 'ALL' ||
      (rxFilter === 'RX' && m.requiresPrescription) ||
      (rxFilter === 'OTC' && !m.requiresPrescription);
    const stock = Number(m.saleableStock ?? 0);
    const reorder = Number(m.reorderLevel ?? 20);
    const matchesAvailability =
      availabilityFilter === 'ALL' ||
      (availabilityFilter === 'IN_STOCK' && stock > 0) ||
      (availabilityFilter === 'LOW_STOCK' && stock > 0 && stock <= reorder) ||
      (availabilityFilter === 'OUT_OF_STOCK' && stock === 0);
    return matchesSearch && matchesCategory && matchesRx && matchesAvailability;
  });

  const activeMedicines = medicines.filter((m) => m.active !== false);
  const inStockMedicinesCount = activeMedicines.filter((m) => Number(m.saleableStock ?? 0) > 0).length;
  const totalAvailableUnits = activeMedicines.reduce(
    (sum, m) => sum + Number(m.saleableStock ?? 0),
    0
  );

  return (
    <div data-testid="medicines-page" className="space-y-5">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-semibold text-slate-900 tracking-tight">Medicines Catalog</h2>
          <p className="text-sm text-slate-500">
            {isAdmin
              ? 'Medicine pricing, stock availability, and catalog controls retrieved from the Spring Boot API.'
              : canManageCatalog
                ? 'Formulation catalog and real-time saleable stock (deactivation requires Admin authorization).'
                : 'Read-only pharmaceutical catalog with pricing, stock availability, and prescription rules.'}
          </p>
        </div>
        {canManageCatalog && (
          <button
            onClick={() => setShowAddModal(true)}
            data-testid="add-medicine-btn"
            className="inline-flex items-center gap-2 px-4 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded-xl shadow-xs transition"
          >
            <Plus className="w-4 h-4" />
            Add Medicine
          </button>
        )}
      </div>

      {error && <ErrorBanner title="Failed to Load Medicines" message={error.message} onRetry={fetchMedicines} />}

      {/* Catalog Availability Summary */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="bg-white p-4 rounded-2xl border border-slate-200/80 shadow-xs flex items-center justify-between">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">Total Medicines</p>
            <p data-testid="catalog-total-medicines" className="text-2xl font-semibold text-slate-900 mt-1">
              {loading ? '...' : activeMedicines.length}
            </p>
            <p className="text-xs text-slate-500 mt-0.5">
              {loading ? 'Checking catalog...' : `${inStockMedicinesCount} currently in stock`}
            </p>
          </div>
          <div className="w-10 h-10 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center">
            <PackageCheck className="w-5 h-5" />
          </div>
        </div>

        <div className="bg-white p-4 rounded-2xl border border-slate-200/80 shadow-xs flex items-center justify-between">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">Total Available Units</p>
            <p data-testid="catalog-total-units" className="text-2xl font-semibold text-emerald-700 mt-1">
              {loading ? '...' : totalAvailableUnits}
            </p>
            <p className="text-xs text-slate-500 mt-0.5">Saleable non-expired stock</p>
          </div>
          <div className="w-10 h-10 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center">
            <Boxes className="w-5 h-5" />
          </div>
        </div>

        <div className="bg-white p-4 rounded-2xl border border-slate-200/80 shadow-xs flex items-center justify-between">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">Catalog View</p>
            <p data-testid="catalog-filtered-count" className="text-2xl font-semibold text-slate-900 mt-1">
              {loading ? '...' : filtered.length}
            </p>
            <p className="text-xs text-slate-500 mt-0.5">
              {searchTerm ? `Matching "${searchTerm}"` : `Out of ${medicines.length} total records`}
            </p>
          </div>
          <div className="w-10 h-10 rounded-xl bg-slate-100 text-slate-600 flex items-center justify-center">
            <Pill className="w-5 h-5" />
          </div>
        </div>
      </div>

      {/* Filter Bar Card */}
      <div className="bg-white p-4 rounded-2xl border border-slate-200/80 shadow-xs">
        <div className="grid grid-cols-1 md:grid-cols-12 gap-3 items-end">
          <div className="md:col-span-6 relative">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Search medicine name, ID, or category..."
              className="w-full pl-9 pr-3 py-2 text-xs bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:border-emerald-500 focus:outline-none"
            />
          </div>
          <div className="md:col-span-2">
            <label className="block text-[11px] font-medium text-slate-500 mb-1">Category</label>
            <select
              value={categoryFilter}
              onChange={(e) => setCategoryFilter(e.target.value)}
              className="w-full px-3 py-2 text-xs bg-white border border-slate-200 rounded-xl text-slate-700 focus:border-emerald-500 focus:outline-none"
            >
              <option value="ALL">All categories</option>
              {categories.map((cat) => (
                <option key={cat} value={cat}>{cat}</option>
              ))}
            </select>
          </div>
          <div className="md:col-span-2">
            <label className="block text-[11px] font-medium text-slate-500 mb-1">Rx Policy</label>
            <select
              value={rxFilter}
              onChange={(e) => setRxFilter(e.target.value)}
              className="w-full px-3 py-2 text-xs bg-white border border-slate-200 rounded-xl text-slate-700 focus:border-emerald-500 focus:outline-none"
            >
              <option value="ALL">All policies</option>
              <option value="OTC">OTC General</option>
              <option value="RX">Prescription</option>
            </select>
          </div>
          <div className="md:col-span-2">
            <label className="block text-[11px] font-medium text-slate-500 mb-1">Availability</label>
            <select
              value={availabilityFilter}
              onChange={(e) => setAvailabilityFilter(e.target.value)}
              className="w-full px-3 py-2 text-xs bg-white border border-slate-200 rounded-xl text-slate-700 focus:border-emerald-500 focus:outline-none"
            >
              <option value="ALL">All medicines</option>
              <option value="IN_STOCK">In stock</option>
              <option value="LOW_STOCK">Low stock</option>
              <option value="OUT_OF_STOCK">Out of stock</option>
            </select>
          </div>
        </div>
      </div>

      {/* Data Table Card */}
      <div className="bg-white rounded-2xl border border-slate-200/80 shadow-xs overflow-hidden">
        {loading ? (
          <div className="p-6">
            <LoadingSpinner text="Loading catalog..." />
          </div>
        ) : filtered.length === 0 ? (
          <div className="p-6">
            <EmptyState title="No medicines found" message="Try adjusting your search or filter criteria." />
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead className="bg-slate-50/70 border-b border-slate-100">
                  <tr>
                    <th className="px-5 py-3.5">ID</th>
                    <th className="px-4 py-3.5">Medicine</th>
                    <th className="px-4 py-3.5">Category</th>
                    <th className="px-4 py-3.5 text-right">Unit Price</th>
                    <th className="px-4 py-3.5 text-right">GST</th>
                    {isAdmin && <th className="px-4 py-3.5 text-right">Profit %</th>}
                    <th className="px-4 py-3.5 text-right">Available</th>
                    <th className="px-4 py-3.5 w-36">Stock Level</th>
                    <th className="px-4 py-3.5 text-center">Rx Policy</th>
                    <th className="px-4 py-3.5 text-center">Status</th>
                    {canManageCatalog && <th className="px-5 py-3.5 text-right">Actions</th>}
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {filtered.map((m) => {
                    const isActive = m.active !== false;
                    const availableStock = Number(m.saleableStock ?? 0);
                    const reorderLevel = Math.max(1, Number(m.reorderLevel ?? 20));
                    const targetCapacity = Math.max(reorderLevel * 5, 100);
                    const stockPct = Math.min(100, Math.round((availableStock / targetCapacity) * 100));
                    const barColor =
                      availableStock === 0
                        ? 'bg-rose-500'
                        : availableStock <= reorderLevel
                          ? 'bg-amber-500'
                          : 'bg-emerald-500';
                    const stockBadgeClass =
                      availableStock === 0
                        ? 'bg-rose-50 text-rose-700 border border-rose-200'
                        : availableStock <= reorderLevel
                          ? 'bg-amber-50 text-amber-800 border border-amber-200'
                          : 'bg-emerald-50 text-emerald-700 border border-emerald-200';
                    return (
                      <tr key={m.id} className={`hover:bg-slate-50/70 transition ${!isActive ? 'opacity-60' : ''}`}>
                        <td className="px-5 py-3.5 font-mono font-medium text-slate-700">{m.id}</td>
                        <td className="px-4 py-3.5 font-medium text-slate-900">
                          <div className="flex items-center gap-2">
                            <Pill className="w-3.5 h-3.5 text-emerald-500 shrink-0" />
                            <span>{m.name}</span>
                          </div>
                        </td>
                        <td className="px-4 py-3.5 text-slate-600">{m.category}</td>
                        <td className="px-4 py-3.5 text-right font-semibold text-slate-900">₹{Number(m.unitPrice).toFixed(2)}</td>
                        <td className="px-4 py-3.5 text-right text-slate-600">{Number(m.gstPercent ?? 12).toFixed(0)}%</td>
                        {isAdmin && (
                          <td className="px-4 py-3.5 text-right font-semibold text-emerald-700" data-testid={`medicine-profit-${m.id}`}>
                            {Number(m.profitPercentage ?? 25).toFixed(1)}%
                          </td>
                        )}
                        <td className="px-4 py-3.5 text-right">
                          <span
                            data-testid={`medicine-stock-${m.id}`}
                            className={`inline-flex items-center px-2 py-0.5 rounded font-mono text-[11px] font-semibold ${stockBadgeClass}`}
                          >
                            {availableStock} units
                          </span>
                        </td>
                        <td className="px-4 py-3.5">
                          <div className="space-y-1">
                            <div className="flex items-center justify-between text-[10px] text-slate-500 font-medium">
                              <span>{availableStock}/{targetCapacity}</span>
                              <span>{stockPct}%</span>
                            </div>
                            <div className="w-full h-1.5 bg-slate-100 rounded-full overflow-hidden">
                              <div
                                className={`h-full rounded-full ${barColor}`}
                                style={{ width: `${Math.max(stockPct, availableStock > 0 ? 8 : 0)}%` }}
                              />
                            </div>
                          </div>
                        </td>
                        <td className="px-4 py-3.5 text-center">
                          {m.requiresPrescription ? (
                            <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-amber-100 text-amber-800 border border-amber-200">
                              Prescription Required
                            </span>
                          ) : (
                            <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-emerald-100 text-emerald-800">
                              OTC General
                            </span>
                          )}
                        </td>
                        <td className="px-4 py-3.5 text-center">
                          <span
                            className={`px-2 py-0.5 rounded text-[10px] font-semibold ${isActive ? 'bg-emerald-50 text-emerald-700' : 'bg-slate-200 text-slate-700'
                              }`}
                          >
                            {isActive ? 'ACTIVE' : 'INACTIVE'}
                          </span>
                        </td>
                        {canManageCatalog && (
                          <td className="px-5 py-3.5 text-right space-x-3 whitespace-nowrap">
                            <button
                              onClick={() => openEditModal(m)}
                              data-testid={`edit-medicine-${m.id}`}
                              className="inline-flex items-center gap-1 text-emerald-700 hover:text-emerald-900 font-semibold"
                            >
                              <Pencil className="w-3 h-3" />
                              Edit
                            </button>
                            {isAdmin && (
                              <button
                                onClick={() => handleToggleActive(m)}
                                data-testid={`toggle-medicine-${m.id}`}
                                className={`inline-flex items-center gap-1 font-semibold ${isActive
                                  ? 'text-rose-600 hover:text-rose-800'
                                  : 'text-emerald-600 hover:text-emerald-800'
                                  }`}
                              >
                                <Power className="w-3 h-3" />
                                {isActive ? 'Deactivate' : 'Activate'}
                              </button>
                            )}
                          </td>
                        )}
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
            <div className="px-5 py-3 border-t border-slate-100 bg-slate-50/40 flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs text-slate-500">
              <span>
                Showing <strong className="text-slate-800">{filtered.length}</strong> of{' '}
                <strong className="text-slate-800">{medicines.length}</strong> records
              </span>
              <span>
                In-stock SKUs: <strong className="text-emerald-700">{inStockMedicinesCount}</strong> / {activeMedicines.length}
              </span>
            </div>
          </>
        )}
      </div>

      {/* Batch Inventory (Visible to Admin & Pharmacist) */}
      {canManageCatalog && (
        <div
          data-testid="catalog-batch-inventory"
          className="bg-white rounded-2xl border border-slate-200/80 shadow-xs overflow-hidden"
        >
          <div className="px-5 py-4 border-b border-slate-100 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
            <div>
              <h3 className="text-sm font-semibold text-slate-900">
                Batch Inventory ({batches.length})
              </h3>
              <p className="text-xs text-slate-500">
                FEFO batch-level quantities, expiry status, and direct stock reconciliation.
              </p>
            </div>
          </div>
          {loading ? (
            <div className="p-6">
              <LoadingSpinner text="Loading inventory batches..." />
            </div>
          ) : batches.length === 0 ? (
            <div className="p-6">
              <EmptyState title="No batches recorded" message="No stock batches found in inventory." />
            </div>
          ) : (
            <div className="overflow-x-auto max-h-[420px] overflow-y-auto">
              <table className="w-full text-left text-xs">
                <thead className="bg-slate-50/70 border-b border-slate-100 sticky top-0">
                  <tr>
                    <th className="px-5 py-3.5">Batch Number</th>
                    <th className="px-4 py-3.5">Medicine ID</th>
                    <th className="px-4 py-3.5">Expiry Date</th>
                    <th className="px-4 py-3.5 text-right">Available Qty</th>
                    <th className="px-4 py-3.5 text-center">Batch Status</th>
                    <th className="px-5 py-3.5 text-right">Reconcile</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {batches.map((b) => {
                    const isReturned = b.expiryDisposition === 'MOVED_TO_RETURN';
                    const isExp = b.expired || new Date(b.expiryDate) < new Date();
                    return (
                      <tr key={b.batchNumber} className="hover:bg-slate-50/70 transition">
                        <td className="px-5 py-3.5 font-mono font-semibold text-slate-800">{b.batchNumber}</td>
                        <td className="px-4 py-3.5 font-mono text-slate-600">{b.medicineId}</td>
                        <td className="px-4 py-3.5 text-slate-600 font-medium">{b.expiryDate}</td>
                        <td className="px-4 py-3.5 text-right font-semibold text-slate-900">{b.quantity}</td>
                        <td className="px-4 py-3.5 text-center">
                          {isReturned ? (
                            <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-slate-200 text-slate-700">
                              MOVED TO RETURN
                            </span>
                          ) : b.quarantined ? (
                            <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-rose-100 text-rose-800">
                              QUARANTINED
                            </span>
                          ) : isExp ? (
                            <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-rose-100 text-rose-800">
                              EXPIRED (Needs Quarantine)
                            </span>
                          ) : (
                            <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-emerald-100 text-emerald-800">
                              Saleable Active
                            </span>
                          )}
                        </td>
                        <td className="px-5 py-3.5 text-right">
                          <button
                            onClick={() => openAdjustmentForBatch(b.batchNumber)}
                            data-testid={`adjust-batch-${b.batchNumber}`}
                            className="text-amber-700 hover:text-amber-900 font-semibold"
                          >
                            Adjust
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* Add Medicine Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200">
            <h3 className="text-base font-bold text-slate-900 mb-1">Add New Medicine</h3>
            <p className="text-xs text-slate-500 mb-4">Register a medicine into the pharmaceutical catalog.</p>

            <form onSubmit={handleAddMedicine} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Medicine ID</label>
                <input
                  type="text"
                  required
                  value={form.id}
                  onChange={(e) => setForm({ ...form, id: e.target.value })}
                  placeholder="e.g. M105"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Medicine Name</label>
                <input
                  type="text"
                  required
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  placeholder="e.g. Ibuprofen 400mg"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Category</label>
                <input
                  type="text"
                  required
                  value={form.category}
                  onChange={(e) => setForm({ ...form, category: e.target.value })}
                  placeholder="e.g. Analgesic, Antibiotic"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Unit Price (₹)</label>
                  <input
                    type="number"
                    step="0.01"
                    required
                    min="0"
                    value={form.unitPrice}
                    onChange={(e) => setForm({ ...form, unitPrice: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Profit (%)</label>
                  <input
                    type="number"
                    step="0.5"
                    min="0"
                    data-testid="add-medicine-profit-input"
                    value={form.profitPercentage}
                    onChange={(e) => setForm({ ...form, profitPercentage: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">GST (%)</label>
                  <input
                    type="number"
                    step="0.5"
                    min="0"
                    max="28"
                    value={form.gstPercent}
                    onChange={(e) => setForm({ ...form, gstPercent: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Reorder At</label>
                  <input
                    type="number"
                    min="1"
                    value={form.reorderLevel}
                    onChange={(e) => setForm({ ...form, reorderLevel: parseInt(e.target.value, 10) || 20 })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
              </div>
              <div className="flex items-center gap-2 pt-1">
                <input
                  type="checkbox"
                  id="rx-req"
                  checked={form.requiresPrescription}
                  onChange={(e) => setForm({ ...form, requiresPrescription: e.target.checked })}
                  className="w-4 h-4 text-emerald-600 rounded border-slate-300 focus:ring-emerald-500"
                />
                <label htmlFor="rx-req" className="font-semibold text-slate-700">
                  Requires Doctor Prescription (Scheduled Drug)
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
                  {submitting ? 'Saving...' : 'Save Medicine'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Edit Medicine Modal */}
      {editingMed && (
        <div data-testid="edit-medicine-modal" className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200">
            <h3 className="text-base font-bold text-slate-900 mb-1">Edit Medicine ({editingMed.id})</h3>
            <p className="text-xs text-slate-500 mb-4">Update catalog pricing, GST rate, and reorder settings.</p>

            <form onSubmit={handleUpdateMedicine} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Medicine Name</label>
                <input
                  type="text"
                  required
                  value={editingMed.name}
                  onChange={(e) => setEditingMed({ ...editingMed, name: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Category</label>
                <input
                  type="text"
                  required
                  value={editingMed.category}
                  onChange={(e) => setEditingMed({ ...editingMed, category: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div className={`grid ${isAdmin ? 'grid-cols-2 sm:grid-cols-4' : 'grid-cols-3'} gap-2`}>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Unit Price (₹)</label>
                  <input
                    type="number"
                    step="0.01"
                    required
                    min="0"
                    value={editingMed.unitPrice}
                    onChange={(e) => setEditingMed({ ...editingMed, unitPrice: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
                {isAdmin && (
                  <div>
                    <label className="font-semibold text-slate-700 block mb-1">Profit (%)</label>
                    <input
                      type="number"
                      step="0.5"
                      min="0"
                      data-testid="edit-medicine-profit-input"
                      value={editingMed.profitPercentage}
                      onChange={(e) => {
                        const pct = parseFloat(e.target.value) || 0;
                        const cost = Number(editingMed.latestPurchaseCost || 0);
                        setEditingMed({
                          ...editingMed,
                          profitPercentage: pct,
                          ...(cost > 0 ? { unitPrice: Number((cost * (1 + pct / 100)).toFixed(2)) } : {}),
                        });
                      }}
                      className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                    />
                  </div>
                )}
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">GST (%)</label>
                  <input
                    type="number"
                    step="0.5"
                    min="0"
                    max="28"
                    value={editingMed.gstPercent}
                    onChange={(e) => setEditingMed({ ...editingMed, gstPercent: parseFloat(e.target.value) || 0 })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
                <div>
                  <label className="font-semibold text-slate-700 block mb-1">Reorder At</label>
                  <input
                    type="number"
                    min="1"
                    value={editingMed.reorderLevel}
                    onChange={(e) => setEditingMed({ ...editingMed, reorderLevel: parseInt(e.target.value, 10) || 20 })}
                    className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                  />
                </div>
              </div>
              {isAdmin && editingMed.latestPurchaseCost != null && editingMed.latestPurchaseCost > 0 && (
                <div className="text-[11px] text-emerald-700 bg-emerald-50 border border-emerald-200 rounded-lg px-2.5 py-1.5 font-medium">
                  Latest Purchase Cost: ₹{Number(editingMed.latestPurchaseCost).toFixed(2)} &bull; {Number(editingMed.profitPercentage || 0).toFixed(1)}% profit &rarr; Retail ₹{Number(editingMed.unitPrice).toFixed(2)}
                </div>
              )}
              <div className="flex items-center gap-2 pt-1">
                <input
                  type="checkbox"
                  id="edit-rx-req"
                  checked={editingMed.requiresPrescription}
                  onChange={(e) => setEditingMed({ ...editingMed, requiresPrescription: e.target.checked })}
                  className="w-4 h-4 text-emerald-600 rounded border-slate-300"
                />
                <label htmlFor="edit-rx-req" className="font-semibold text-slate-700">
                  Requires Doctor Prescription
                </label>
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setEditingMed(null)}
                  className="px-3 py-2 text-slate-600 hover:bg-slate-100 rounded-lg"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-bold rounded-lg disabled:opacity-50"
                >
                  {submitting ? 'Updating...' : 'Save Changes'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Stock Adjustment Modal */}
      {showAdjModal && (
        <div data-testid="catalog-adjustment-modal" className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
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
                    data-testid="catalog-adj-qty-input"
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
                  className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold rounded-lg disabled:opacity-50"
                >
                  {submitting ? 'Submitting...' : 'Submit Adjustment'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
