import React, { useState, useEffect } from 'react';
import { ShieldCheck, Search, RotateCcw } from 'lucide-react';
import { api } from '../services/api';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { ErrorBanner } from '../components/common/ErrorBanner';
import { EmptyState } from '../components/common/EmptyState';

export function AuditLogsPage() {
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState('ALL');

  const fetchLogs = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await api.getAuditLogs();
      setLogs(data || []);
    } catch (err) {
      setError(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchLogs();
  }, []);

  const filtered = logs.filter((log) => {
    const logRole = (log.role || log.performedRole || '').toUpperCase();
    if (roleFilter !== 'ALL' && logRole !== roleFilter) {
      return false;
    }
    const q = search.toLowerCase();
    return (
      (log.username || log.performedBy || '').toLowerCase().includes(q) ||
      (log.action || '').toLowerCase().includes(q) ||
      (log.details || '').toLowerCase().includes(q) ||
      (log.targetType || '').toLowerCase().includes(q) ||
      (log.targetId || '').toLowerCase().includes(q)
    );
  });

  return (
    <div data-testid="audit-logs-page" className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-xl sm:text-2xl font-bold text-slate-900 tracking-tight">System Audit Trail</h2>
          <p className="text-sm text-slate-500">
            Exact database log of sensitive operations ({filtered.length} of {logs.length} verified records).
          </p>
        </div>
        <button
          onClick={fetchLogs}
          disabled={loading}
          className="inline-flex items-center gap-2 px-3.5 py-2 bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 text-xs font-semibold rounded-xl shadow-xs"
        >
          <RotateCcw className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} />
          Refresh Logs
        </button>
      </div>

      {error && <ErrorBanner title="Failed to Load Audit Logs" message={error.message} onRetry={fetchLogs} />}

      <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="relative max-w-sm w-full">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search user, action, target ID, details..."
              className="w-full pl-9 pr-3 py-1.5 text-xs bg-slate-50 border border-slate-200 rounded-xl focus:bg-white focus:outline-none"
            />
          </div>
          <div className="flex items-center gap-2 text-xs">
            <span className="text-slate-500 font-medium">Filter Role:</span>
            <select
              aria-label="Filter audit role"
              value={roleFilter}
              onChange={(e) => setRoleFilter(e.target.value)}
              className="px-3 py-1.5 bg-slate-50 border border-slate-200 rounded-xl font-semibold text-slate-700 focus:outline-none"
            >
              <option value="ALL">ALL ROLES</option>
              <option value="ADMIN">ADMIN</option>
              <option value="PHARMACIST">PHARMACIST</option>
              <option value="CASHIER">CASHIER</option>
            </select>
          </div>
        </div>

        {loading ? (
          <LoadingSpinner text="Loading audit logs..." />
        ) : filtered.length === 0 ? (
          <EmptyState title="No audit logs found" message="No matching audit events recorded." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 text-slate-400 font-medium">
                <tr>
                  <th className="pb-2">ID</th>
                  <th className="pb-2">Timestamp</th>
                  <th className="pb-2">User</th>
                  <th className="pb-2">Role</th>
                  <th className="pb-2">Action</th>
                  <th className="pb-2">Target</th>
                  <th className="pb-2">Details</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-50">
                {filtered.map((log, idx) => (
                  <tr key={log.id || log.auditId || idx} className="hover:bg-slate-50/70">
                    <td className="py-2.5 font-mono text-[11px] text-slate-400">
                      {log.id != null ? `#${log.id}` : log.auditId || idx + 1}
                    </td>
                    <td className="py-2.5 font-mono text-[11px] text-slate-500">{log.timestamp}</td>
                    <td className="py-2.5 font-semibold text-slate-800">{log.username || log.performedBy}</td>
                    <td className="py-2.5">
                      <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-slate-100 text-slate-700">
                        {log.role || log.performedRole}
                      </span>
                    </td>
                    <td className="py-2.5 font-mono text-[11px] font-bold text-emerald-700">{log.action}</td>
                    <td className="py-2.5 font-mono text-slate-600">{log.targetType}:{log.targetId}</td>
                    <td className="py-2.5 text-slate-600">{log.details}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
