import { useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';
import Icon from '../components/Icon.jsx';
import { Empty, ErrorBox, PageHeader, Pill, useLoad } from '../components/ui.jsx';

const ROLES = ['USER', 'LIBRARIAN', 'ADMIN'];

export default function Members() {
  const { user: me, isAdmin } = useAuth();
  const { data, error, loading, reload } = useLoad(api.users);
  const [q, setQ] = useState('');
  const [role, setRole] = useState('');
  const [busyId, setBusyId] = useState(null);
  const [actionError, setActionError] = useState(null);

  const users = data || [];
  const term = q.trim().toLowerCase();
  const shown = users
    .filter((u) => !role || u.role === role)
    .filter((u) => !term || [u.name, u.email, u.phoneNo].some((v) => v?.toLowerCase().includes(term)))
    .sort((a, b) => (a.name || '').localeCompare(b.name || ''));

  async function changeRole(u, newRole) {
    if (newRole === u.role) return;
    if (!window.confirm(`Change ${u.name}'s role from ${u.role} to ${newRole}?`)) return;
    setBusyId(u.id);
    setActionError(null);
    try {
      await api.setRole(u.id, newRole);
      await reload();
    } catch (e) {
      setActionError(e.status === 403 ? 'Only a signed-in ADMIN can change roles.' : e.message);
    } finally {
      setBusyId(null);
    }
  }

  return (
    <>
      <PageHeader title="Members" subtitle={`${users.length} accounts`}>
        <div className="search">
          <Icon name="search" />
          <input className="input" placeholder="Search name, email, phone" aria-label="Search members" value={q} onChange={(e) => setQ(e.target.value)} />
        </div>
        <select className="input" style={{ width: 170 }} aria-label="Filter by role" value={role} onChange={(e) => setRole(e.target.value)}>
          <option value="">All roles</option>
          {ROLES.map((r) => <option key={r}>{r}</option>)}
        </select>
        <button className="btn" onClick={reload} disabled={loading}><Icon name="refresh" /> Refresh</button>
      </PageHeader>

      <ErrorBox errors={[error, actionError]} />
      {!isAdmin && <div className="notice">You are signed in as a librarian. Only admins can change roles.</div>}

      <section className="card">
        {shown.length === 0 ? (
          <Empty>{loading ? 'Loading…' : 'No members match.'}</Empty>
        ) : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th className="actions">Change role</th></tr></thead>
              <tbody>
                {shown.map((u) => {
                  const self = Number(u.id) === Number(me.id);
                  return (
                    <tr key={u.id}>
                      <td><div className="cell-main">{u.name}{self && <span className="muted"> (you)</span>}</div><div className="cell-sub mono">id {u.id}</div></td>
                      <td>{u.email}</td>
                      <td className="muted">{u.phoneNo || '—'}</td>
                      <td><Pill value={u.role} /></td>
                      <td className="actions">
                        <select className="input" style={{ width: 150, minHeight: 36, padding: '6px 10px', fontSize: 14 }}
                          aria-label={`Role for ${u.name}`} value={u.role || 'USER'}
                          disabled={!isAdmin || self || busyId === u.id}
                          title={self ? 'You cannot change your own role' : undefined}
                          onChange={(e) => changeRole(u, e.target.value)}>
                          {ROLES.map((r) => <option key={r}>{r}</option>)}
                        </select>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}
