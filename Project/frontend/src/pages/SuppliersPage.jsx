import React, { useState, useEffect } from 'react';
import { Plus, Phone, UserCheck, Pencil, Power, History, X } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../context/ToastContext';

export function SuppliersPage({ role }) {
  const { addToast } = useToast();
  const [suppliers, setSuppliers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showAddModal, setShowAddModal] = useState(false);
  const [editingSupplier, setEditingSupplier] = useState(null);
  const [historyData, setHistoryData] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const [form, setForm] = useState({
    id: '',
    name: '',
    contactPerson: '',
    phone: '',
  });

  const isAdmin = role === 'ADMIN';

  const fetchSuppliers = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = api.getSupplierDirectory
        ? await api.getSupplierDirectory(isAdmin).catch(() => api.getSuppliers())
        : await api.getSuppliers();
      setSuppliers(data);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSuppliers();
  }, [role]);

  const handleAddSupplier = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await api.addSupplier(form);
      addToast({ type: 'success', message: `Registered supplier "${form.name}".` });
      setShowAddModal(false);
      setForm({ id: '', name: '', contactPerson: '', phone: '' });
      fetchSuppliers();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleUpdateSupplier = async (e) => {
    e.preventDefault();
    if (!editingSupplier) return;
    setSubmitting(true);
    try {
      await api.updateSupplier(editingSupplier.id, editingSupplier);
      addToast({ type: 'success', message: `Updated supplier "${editingSupplier.name}".` });
      setEditingSupplier(null);
      fetchSuppliers();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggleActive = async (supplier) => {
    const isActive = supplier.active !== false;
    try {
      if (isActive) {
        await api.deactivateSupplier(supplier.id);
        addToast({ type: 'success', message: `Deactivated supplier "${supplier.name}".` });
      } else {
        await api.activateSupplier(supplier.id);
        addToast({ type: 'success', message: `Reactivated supplier "${supplier.name}".` });
      }
      fetchSuppliers();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    }
  };

  const handleViewHistory = async (supplier) => {
    try {
      const data = await api.getSupplierHistory(supplier.id);
      setHistoryData(data);
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    }
  };

  return (
    <div data-testid="suppliers-page" className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">Suppliers Directory</h2>
          <p className="text-sm text-slate-500">
            {isAdmin
              ? 'Register, update, deactivate distributors and inspect supply history.'
              : 'Read-only view of authorized pharmaceutical distributors.'}
          </p>
        </div>
        {isAdmin && (
          <button
            onClick={() => setShowAddModal(true)}
            data-testid="add-supplier-btn"
            className="inline-flex items-center gap-2 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-xs font-bold rounded-xl shadow-xs transition"
          >
            <Plus className="w-4 h-4" />
            Add Supplier
          </button>
        )}
      </div>

      {error && <ErrorBanner title="Failed to Load Suppliers" message={error.message} onRetry={fetchSuppliers} />}

      <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs">
        {loading ? (
          <LoadingSpinner text="Loading suppliers..." />
        ) : suppliers.length === 0 ? (
          <EmptyState title="No suppliers registered" message="No distributor records found in the database." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400 font-medium">
                <tr>
                  <th className="pb-2">Supplier ID</th>
                  <th className="pb-2">Company Name</th>
                  <th className="pb-2">Contact Person</th>
                  <th className="pb-2">Phone</th>
                  <th className="pb-2 text-center">Status</th>
                  <th className="pb-2 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {suppliers.map((s) => {
                  const isActive = s.active !== false;
                  return (
                    <tr key={s.id} className={`hover:bg-slate-50/70 ${!isActive ? 'opacity-60' : ''}`}>
                      <td className="py-2.5 font-mono font-medium text-slate-600">{s.id}</td>
                      <td className="py-2.5 font-semibold text-slate-800">{s.name}</td>
                      <td className="py-2.5 text-slate-600 flex items-center gap-1.5">
                        <UserCheck className="w-3.5 h-3.5 text-slate-400" />
                        {s.contactPerson}
                      </td>
                      <td className="py-2.5 text-slate-600 font-mono">
                        <span className="inline-flex items-center gap-1">
                          <Phone className="w-3 h-3 text-slate-400" />
                          {s.phone}
                        </span>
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
                      <td className="py-2.5 text-right space-x-1.5">
                        {isAdmin && (
                          <>
                            <button
                              onClick={() => handleViewHistory(s)}
                              data-testid={`history-supplier-${s.id}`}
                              className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-slate-100 hover:bg-indigo-50 text-slate-700 hover:text-indigo-700 font-semibold"
                            >
                              <History className="w-3 h-3" />
                              History
                            </button>
                            <button
                              onClick={() => setEditingSupplier({ ...s })}
                              data-testid={`edit-supplier-${s.id}`}
                              className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-slate-100 hover:bg-blue-50 text-slate-700 hover:text-blue-700 font-semibold"
                            >
                              <Pencil className="w-3 h-3" />
                              Edit
                            </button>
                            <button
                              onClick={() => handleToggleActive(s)}
                              data-testid={`toggle-supplier-${s.id}`}
                              className={`inline-flex items-center gap-1 px-2 py-1 rounded-lg font-semibold ${
                                isActive
                                  ? 'bg-rose-50 hover:bg-rose-100 text-rose-700'
                                  : 'bg-emerald-50 hover:bg-emerald-100 text-emerald-700'
                              }`}
                            >
                              <Power className="w-3 h-3" />
                              {isActive ? 'Deactivate' : 'Activate'}
                            </button>
                          </>
                        )}
                        {!isAdmin && (
                          <span className="text-[11px] text-slate-400 font-medium">Read-only</span>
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

      {/* Add Supplier Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200">
            <h3 className="text-base font-bold text-slate-900 mb-1">Add Supplier</h3>
            <p className="text-xs text-slate-500 mb-4">Register an authorized pharmaceutical distributor.</p>

            <form onSubmit={handleAddSupplier} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Supplier ID</label>
                <input
                  type="text"
                  required
                  value={form.id}
                  onChange={(e) => setForm({ ...form, id: e.target.value })}
                  placeholder="e.g. S103"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Company Name</label>
                <input
                  type="text"
                  required
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  placeholder="e.g. Sun Pharma Logistics"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Contact Person</label>
                <input
                  type="text"
                  required
                  value={form.contactPerson}
                  onChange={(e) => setForm({ ...form, contactPerson: e.target.value })}
                  placeholder="e.g. Vikram Sharma"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Phone Number</label>
                <input
                  type="text"
                  required
                  value={form.phone}
                  onChange={(e) => setForm({ ...form, phone: e.target.value })}
                  placeholder="e.g. +91 9988776655"
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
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
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-bold rounded-lg disabled:opacity-50"
                >
                  {submitting ? 'Saving...' : 'Save Supplier'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Edit Supplier Modal */}
      {editingSupplier && (
        <div className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-xl border border-slate-200">
            <h3 className="text-base font-bold text-slate-900 mb-1">Edit Supplier ({editingSupplier.id})</h3>
            <p className="text-xs text-slate-500 mb-4">Update distributor contact details.</p>

            <form onSubmit={handleUpdateSupplier} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Company Name</label>
                <input
                  type="text"
                  required
                  value={editingSupplier.name}
                  onChange={(e) => setEditingSupplier({ ...editingSupplier, name: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Contact Person</label>
                <input
                  type="text"
                  required
                  value={editingSupplier.contactPerson}
                  onChange={(e) => setEditingSupplier({ ...editingSupplier, contactPerson: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>
              <div>
                <label className="font-semibold text-slate-700 block mb-1">Phone Number</label>
                <input
                  type="text"
                  required
                  value={editingSupplier.phone}
                  onChange={(e) => setEditingSupplier({ ...editingSupplier, phone: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-lg focus:outline-none"
                />
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setEditingSupplier(null)}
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

      {/* Supplier History Modal */}
      {historyData && (
        <div className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-2xl w-full p-6 shadow-xl border border-slate-200 space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="text-base font-bold text-slate-900">
                  Purchase History — {historyData.supplier?.name} ({historyData.supplier?.id})
                </h3>
                <p className="text-xs text-slate-500">
                  {historyData.totalPurchases || 0} purchase deliveries • {historyData.totalUnitsSupplied || 0} units supplied
                </p>
              </div>
              <button onClick={() => setHistoryData(null)} className="p-1.5 hover:bg-slate-100 rounded-lg">
                <X className="w-4 h-4 text-slate-500" />
              </button>
            </div>

            {!historyData.purchases || historyData.purchases.length === 0 ? (
              <EmptyState title="No supply logs" message="No purchase deliveries recorded for this supplier yet." />
            ) : (
              <div className="overflow-x-auto max-h-72 overflow-y-auto">
                <table className="w-full text-left text-xs">
                  <thead className="border-b border-slate-100 text-slate-400">
                    <tr>
                      <th className="pb-2">Purchase ID</th>
                      <th className="pb-2">Medicine</th>
                      <th className="pb-2">Batch</th>
                      <th className="pb-2 text-right">Qty</th>
                      <th className="pb-2 text-center">Approval</th>
                      <th className="pb-2 text-right">Date</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-50">
                    {historyData.purchases.map((p) => (
                      <tr key={p.purchaseId}>
                        <td className="py-2 font-mono font-bold text-slate-700">{p.purchaseId}</td>
                        <td className="py-2 text-slate-800">{p.medicineName}</td>
                        <td className="py-2 font-mono text-slate-600">{p.batchNumber}</td>
                        <td className="py-2 text-right font-bold">{p.quantity}</td>
                        <td className="py-2 text-center">
                          <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-slate-100 text-slate-700">
                            {p.approvalStatus || 'APPROVED'}
                          </span>
                        </td>
                        <td className="py-2 text-right font-mono text-[11px] text-slate-500">{p.timestamp}</td>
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
