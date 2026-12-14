import React, { useState, useEffect } from 'react';
import { UserCog, Plus, ShieldCheck, UserX, UserCheck, Activity } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';
import { useToast } from '../context/ToastContext';

export function StaffPage() {
  const { addToast } = useToast();
  const [staff, setStaff] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [form, setForm] = useState({ username: '', password: '', fullName: '', role: 'CASHIER' });
  const [selectedActivity, setSelectedActivity] = useState(null);
  const [activityLoading, setActivityLoading] = useState(false);

  const fetchStaff = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await api.getStaff();
      setStaff(data || []);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchStaff();
  }, []);

  const handleCreateStaff = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await api.createStaff(form);
      addToast({ type: 'success', message: `Staff account '${form.username}' created.` });
      setShowCreateModal(false);
      setForm({ username: '', password: '', fullName: '', role: 'CASHIER' });
      fetchStaff();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleRoleChange = async (username, newRole) => {
    try {
      await api.updateStaffRole(username, newRole);
      addToast({ type: 'success', message: `Updated '${username}' role to ${newRole}.` });
      fetchStaff();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    }
  };

  const handleToggleActive = async (username, active) => {
    try {
      await api.setStaffActive(username, !active);
      addToast({ type: 'success', message: `Staff '${username}' ${active ? 'deactivated' : 'activated'}.` });
      fetchStaff();
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    }
  };

  const handleViewActivity = async (username) => {
    setActivityLoading(true);
    try {
      const logs = await api.getStaffActivity(username);
      setSelectedActivity({ username, logs: logs || [] });
    } catch (err) {
      addToast({ type: 'error', errorCode: err.errorCode, message: err.message });
    } finally {
      setActivityLoading(false);
    }
  };

  return (
    <div data-testid="staff-page" className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">Staff Management</h2>
          <p className="text-sm text-slate-500">Create staff accounts, assign roles, manage status, and inspect user activity.</p>
        </div>
        <button
          onClick={() => setShowCreateModal(true)}
          data-testid="create-staff-btn"
          className="inline-flex items-center gap-2 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold rounded-xl shadow-xs transition"
        >
          <Plus className="w-4 h-4" />
          Add Staff Account
        </button>
      </div>

      {error && <ErrorBanner title="Failed to Load Staff" message={error.message} onRetry={fetchStaff} />}

      {loading ? (
        <LoadingSpinner text="Loading staff directory..." />
      ) : staff.length === 0 ? (
        <EmptyState title="No staff found" message="No staff accounts registered." />
      ) : (
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-slate-100 text-slate-400 font-medium">
              <tr>
                <th className="pb-2">Username</th>
                <th className="pb-2">Full Name</th>
                <th className="pb-2">Assigned Role</th>
                <th className="pb-2 text-center">Status</th>
                <th className="pb-2 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-50">
              {staff.map((u) => (
                <tr key={u.username} className="hover:bg-slate-50/70">
                  <td className="py-3 font-mono font-bold text-slate-800">{u.username}</td>
                  <td className="py-3 text-slate-700 font-medium">{u.fullName}</td>
                  <td className="py-3">
                    <select
                      aria-label={`Role for ${u.username}`}
                      value={u.role}
                      onChange={(e) => handleRoleChange(u.username, e.target.value)}
                      className="px-2.5 py-1 bg-slate-50 border border-slate-200 rounded-lg text-xs font-semibold text-slate-700"
                    >
                      <option value="ADMIN">ADMIN</option>
                      <option value="PHARMACIST">PHARMACIST</option>
                      <option value="CASHIER">CASHIER</option>
                    </select>
                  </td>
                  <td className="py-3 text-center">
                    <span className={`px-2 py-0.5 rounded-full text-[11px] font-semibold ${u.active ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'}`}>
                      {u.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="py-3 text-right space-x-2">
                    <button
                      onClick={() => handleViewActivity(u.username)}
                      className="inline-flex items-center gap-1 px-2.5 py-1 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded-lg text-[11px] font-semibold"
                    >
                      <Activity className="w-3 h-3" /> Activity
                    </button>
                    <button
                      onClick={() => handleToggleActive(u.username, u.active)}
                      className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-lg text-[11px] font-semibold ${
                        u.active ? 'bg-rose-50 hover:bg-rose-100 text-rose-700' : 'bg-emerald-50 hover:bg-emerald-100 text-emerald-700'
                      }`}
                    >
                      {u.active ? <UserX className="w-3 h-3" /> : <UserCheck className="w-3 h-3" />}
                      {u.active ? 'Deactivate' : 'Activate'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selectedActivity && (
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-slate-900 flex items-center gap-2">
              <ShieldCheck className="w-4 h-4 text-emerald-600" />
              Activity Log for @{selectedActivity.username}
            </h3>
            <button onClick={() => setSelectedActivity(null)} className="text-xs font-semibold text-slate-500 hover:text-slate-800">
              Close
            </button>
          </div>
          {activityLoading ? (
            <LoadingSpinner text="Loading activity..." />
          ) : selectedActivity.logs.length === 0 ? (
            <p className="text-xs text-slate-500">No logged activity recorded yet for this user.</p>
          ) : (
            <div className="space-y-2 max-h-60 overflow-y-auto">
              {selectedActivity.logs.map((a) => (
                <div key={a.id} className="p-2.5 bg-slate-50 rounded-xl border border-slate-100 flex items-center justify-between text-xs">
                  <div>
                    <span className="font-bold text-slate-800">{a.action}</span>
                    <span className="text-slate-500 ml-2">{a.details}</span>
                  </div>
                  <span className="font-mono text-[11px] text-slate-400">{a.timestamp}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {showCreateModal && (
        <div className="fixed inset-0 bg-slate-900/50 backdrop-blur-xs z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl shadow-xl border border-slate-200 w-full max-w-md overflow-hidden">
            <div className="p-5 bg-slate-900 text-white flex items-center justify-between">
              <div className="flex items-center gap-2">
                <UserCog className="w-5 h-5 text-emerald-400" />
                <h3 className="text-sm font-bold">Create Staff Account</h3>
              </div>
              <button onClick={() => setShowCreateModal(false)} className="text-slate-400 hover:text-white text-sm">✕</button>
            </div>
            <form onSubmit={handleCreateStaff} className="p-5 space-y-3 text-xs">
              <div>
                <label className="block font-semibold text-slate-700 mb-1">Username</label>
                <input
                  type="text"
                  required
                  value={form.username}
                  onChange={(e) => setForm({ ...form, username: e.target.value })}
                  placeholder="e.g. cashier2"
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl"
                />
              </div>
              <div>
                <label className="block font-semibold text-slate-700 mb-1">Full Name</label>
                <input
                  type="text"
                  required
                  value={form.fullName}
                  onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                  placeholder="e.g. Priya Nair (Counter 2)"
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl"
                />
              </div>
              <div>
                <label className="block font-semibold text-slate-700 mb-1">Password</label>
                <input
                  type="password"
                  required
                  value={form.password}
                  onChange={(e) => setForm({ ...form, password: e.target.value })}
                  placeholder="Minimum 6 characters"
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl"
                />
              </div>
              <div>
                <label className="block font-semibold text-slate-700 mb-1">Assign Role</label>
                <select
                  value={form.role}
                  onChange={(e) => setForm({ ...form, role: e.target.value })}
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl bg-white"
                >
                  <option value="ADMIN">ADMIN (Store Director)</option>
                  <option value="PHARMACIST">PHARMACIST (Lead Pharmacist)</option>
                  <option value="CASHIER">CASHIER (Chief Cashier)</option>
                </select>
              </div>
              <div className="pt-3 flex gap-2">
                <button type="button" onClick={() => setShowCreateModal(false)} className="flex-1 py-2 border border-slate-200 rounded-xl font-bold text-slate-600">Cancel</button>
                <button type="submit" disabled={submitting} className="flex-1 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl font-bold disabled:opacity-50">
                  {submitting ? 'Creating...' : 'Create Account'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
