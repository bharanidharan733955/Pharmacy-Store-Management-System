import React, { useState, useEffect } from 'react';
import { Pill, Plus, Search, Pencil, Power } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../context/ToastContext';

export function MedicinesPage({ role }) {
  const { addToast } = useToast();
  const [medicines, setMedicines] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [showAddModal, setShowAddModal] = useState(false);
  const [editingMed, setEditingMed] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const [form, setForm] = useState({
    id: '',
    name: '',
    category: '',
    unitPrice: 10.0,
    gstPercent: 12.0,
    reorderLevel: 20,
    requiresPrescription: false,
  });

  const canManageCatalog = role === 'ADMIN' || role === 'PHARMACIST';
  const isAdmin = role === 'ADMIN';

  const fetchMedicines = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = api.getMedicineCatalog
        ? await api.getMedicineCatalog(canManageCatalog).catch(() => api.getMedicines())
        : await api.getMedicines();
      setMedicines(data);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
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

  const filtered = medicines.filter(
    (m) =>
      m.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      m.category?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      m.id?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div data-testid="medicines-page" className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">Medicines Catalog</h2>
          <p className="text-sm text-slate-500">
            {isAdmin
              ? 'Add, edit, or deactivate pharmaceutical inventory SKUs.'
              : canManageCatalog
                ? 'Add or update formulation details (deactivation requires Admin authorization).'
                : 'Read-only pharmaceutical catalog with pricing and prescription rules.'}
          </p>
        </div>
        {canManageCatalog && (
          <button
            onClick={() => setShowAddModal(true)}
            data-testid="add-medicine-btn"
            className="inline-flex items-center gap-2 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold rounded-xl shadow-xs transition"
          >
            <Plus className="w-4 h-4" />
            Add Medicine
          </button>
        )}
      </div>

      {error && <ErrorBanner title="Failed to Load Medicines" message={error.message} onRetry={fetchMedicines} />}

      <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs space-y-4">
        <div className="relative max-w-sm">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
          <input
            type="text"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            placeholder="Search medicines by name, ID, category..."
            className="w-full pl-9 pr-3 py-1.5 text-xs bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:outline-none"
          />
        </div>

        {loading ? (
          <LoadingSpinner text="Loading catalog..." />
        ) : filtered.length === 0 ? (
          <EmptyState title="No medicines found" message="Try adjusting your search query." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400 font-medium">
                <tr>
                  <th className="pb-2">ID</th>
                  <th className="pb-2">Medicine Name</th>
                  <th className="pb-2">Category</th>
                  <th className="pb-2 text-right">Unit Price</th>
                  <th className="pb-2 text-right">GST</th>
                  <th className="pb-2 text-center">Rx Policy</th>
                  <th className="pb-2 text-center">Status</th>
                  {canManageCatalog && <th className="pb-2 text-right">Actions</th>}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {filtered.map((m) => {
                  const isActive = m.active !== false;
                  return (
                    <tr key={m.id} className={`hover:bg-slate-50/70 ${!isActive ? 'opacity-60' : ''}`}>
                      <td className="py-2.5 font-mono font-medium text-slate-600">{m.id}</td>
                      <td className="py-2.5 font-semibold text-slate-800 flex items-center gap-2">
                        <Pill className="w-3.5 h-3.5 text-emerald-500" />
                        {m.name}
                      </td>
                      <td className="py-2.5 text-slate-500">{m.category}</td>
                      <td className="py-2.5 text-right font-bold text-slate-900">₹{Number(m.unitPrice).toFixed(2)}</td>
                      <td className="py-2.5 text-right text-slate-600">{Number(m.gstPercent ?? 12).toFixed(0)}%</td>
                      <td className="py-2.5 text-center">
                        {m.requiresPrescription ? (
                          <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-amber-100 text-amber-800 border border-amber-200">
                            Prescription Required
                          </span>
                        ) : (
                          <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-100 text-emerald-800">
                            OTC General
                          </span>
                        )}
                      </td>
                      <td className="py-2.5 text-center">
                        <span
                          className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                            isActive ? 'bg-emerald-50 text-emerald-700' : 'bg-slate-200 text-slate-700'
                          }`}
                        >
                          {isActive ? 'ACTIVE' : 'INACTIVE'}
                        </span>
                      </td>
                      {canManageCatalog && (
                        <td className="py-2.5 text-right space-x-1.5">
                          <button
                            onClick={() => openEditModal(m)}
                            data-testid={`edit-medicine-${m.id}`}
                            className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-slate-100 hover:bg-blue-50 text-slate-700 hover:text-blue-700 font-semibold"
                          >
                            <Pencil className="w-3 h-3" />
                            Edit
                          </button>
                          {isAdmin && (
                            <button
                              onClick={() => handleToggleActive(m)}
                              data-testid={`toggle-medicine-${m.id}`}
                              className={`inline-flex items-center gap-1 px-2 py-1 rounded-lg font-semibold ${
                                isActive
                                  ? 'bg-rose-50 hover:bg-rose-100 text-rose-700'
                                  : 'bg-emerald-50 hover:bg-emerald-100 text-emerald-700'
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
        )}
      </div>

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
              <div className="grid grid-cols-3 gap-2">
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
              <div className="grid grid-cols-3 gap-2">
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
    </div>
  );
}
