import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api, pageContent } from '../api.js';
import { useAuth } from '../auth.jsx';
import Icon from '../components/Icon.jsx';
import { Empty, ErrorBox, Field, loadAll, Modal, PageHeader, Pill, useLoad } from '../components/ui.jsx';

// There is exactly one admin; staff can only make people USER or LIBRARIAN.
const ROLES = ['USER', 'LIBRARIAN'];

export default function Members() {
  const { user: me, isAdmin } = useAuth();
  const { data, loading, reload } = useLoad(() => loadAll({ users: api.users, libraries: () => api.libraries() }));
  const [q, setQ] = useState('');
  const [role, setRole] = useState('');
  const [busyId, setBusyId] = useState(null);
  const [actionError, setActionError] = useState(null);
  const [adding, setAdding] = useState(false);
  const [params, setParams] = useSearchParams();
  useEffect(() => {
    if (params.get('new')) {
      setAdding(true);
      setParams({}, { replace: true });
    }
  }, [params, setParams]);
  const [assigning, setAssigning] = useState(null); // user who becomes / stays LIBRARIAN

  const users = data?.users || [];
  const libraries = pageContent(data?.libraries);
  const libName = (id) => libraries.find((l) => Number(l.libraryId) === Number(id))?.libraryName || (id ? `Library #${id}` : null);
  const term = q.trim().toLowerCase();
  const shown = users
    .filter((u) => !role || u.role === role)
    .filter((u) => !term || [u.name, u.email, u.phoneNo].some((v) => v?.toLowerCase().includes(term)))
    .sort((a, b) => (a.role === 'ADMIN' ? -1 : b.role === 'ADMIN' ? 1 : (a.name || '').localeCompare(b.name || '')));

  async function makeUser(u) {
    if (!window.confirm(`Change ${u.name} from LIBRARIAN to USER? They will no longer be assigned to ${libName(u.libraryId) || 'a library'}.`)) return;
    setBusyId(u.id);
    setActionError(null);
    try {
      await api.setRole(u.id, 'USER');
      await reload();
    } catch (e) {
      setActionError(e.status === 403 ? 'Only the admin can change roles.' : e.message);
    } finally {
      setBusyId(null);
    }
  }

  function onRoleChange(u, newRole) {
    if (newRole === u.role) return;
    if (newRole === 'LIBRARIAN') setAssigning(u); // pick their library first
    else makeUser(u);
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
          <option>ADMIN</option>
          {ROLES.map((r) => <option key={r}>{r}</option>)}
        </select>
        <button className="btn btn-primary" onClick={() => setAdding(true)}><Icon name="plus" /> Add member</button>
      </PageHeader>

      <ErrorBox errors={[...(data?.errors || []), actionError]} />
      {!isAdmin && <div className="notice">You are signed in as a librarian. You can add members; only the admin can change roles.</div>}

      <section className="card">
        {shown.length === 0 ? (
          <Empty>{loading ? 'Loading…' : 'No members match.'}</Empty>
        ) : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th>Library</th><th className="actions">Change role</th></tr></thead>
              <tbody>
                {shown.map((u) => {
                  const self = Number(u.id) === Number(me.id);
                  const isAdminRow = u.role === 'ADMIN';
                  return (
                    <tr key={u.id}>
                      <td><div className="cell-main">{u.name}{self && <span className="muted"> (you)</span>}</div><div className="cell-sub mono">id {u.id}</div></td>
                      <td>{u.email}</td>
                      <td className="muted">{u.phoneNo || '—'}</td>
                      <td><Pill value={u.role} /></td>
                      <td>
                        {u.role === 'LIBRARIAN' ? (
                          <span>{libName(u.libraryId) || <span className="muted">Not set</span>}</span>
                        ) : <span className="muted">—</span>}
                      </td>
                      <td className="actions">
                        {isAdminRow ? (
                          <span className="muted" style={{ fontSize: 13 }}>The only admin</span>
                        ) : isAdmin ? (
                          <>
                            {u.role === 'LIBRARIAN' && (
                              <button className="btn btn-sm" style={{ marginRight: 6 }} disabled={busyId === u.id} onClick={() => setAssigning(u)}>Change library</button>
                            )}
                            <select className="input" style={{ width: 140, minHeight: 36, padding: '6px 10px', fontSize: 14, display: 'inline-block' }}
                              aria-label={`Role for ${u.name}`} value={u.role || 'USER'} disabled={busyId === u.id}
                              onChange={(e) => onRoleChange(u, e.target.value)}>
                              {ROLES.map((r) => <option key={r}>{r}</option>)}
                            </select>
                          </>
                        ) : (
                          <span className="muted" style={{ fontSize: 13 }}>Admin only</span>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {adding && (
        <AddMember isAdmin={isAdmin} libraries={libraries} onClose={() => setAdding(false)} onSaved={() => { setAdding(false); reload(); }} />
      )}
      {assigning && (
        <AssignLibrary user={assigning} libraries={libraries} onClose={() => setAssigning(null)} onSaved={() => { setAssigning(null); reload(); }} />
      )}
    </>
  );
}

function LibrarySelect({ libraries, value, onChange }) {
  return (
    <select className="input" required value={value} onChange={(e) => onChange(e.target.value)}>
      <option value="">Choose a library…</option>
      {libraries.map((l) => <option key={l.libraryId} value={l.libraryId}>{l.libraryName}</option>)}
    </select>
  );
}

function AddMember({ isAdmin, libraries, onClose, onSaved }) {
  const [form, setForm] = useState({ name: '', email: '', phoneNo: '', password: '', role: 'USER', libraryId: '' });
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const librarian = form.role === 'LIBRARIAN';

  async function save(e) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await api.createMember({
        name: form.name.trim(),
        email: form.email.trim(),
        phoneNo: form.phoneNo.trim(),
        password: form.password,
        role: form.role,
        libraryId: librarian ? Number(form.libraryId) : null,
      });
      onSaved();
    } catch (err) {
      setError(err.status === 403 ? 'You are not allowed to add this kind of account.' : err.message);
      setBusy(false);
    }
  }

  return (
    <Modal
      title="Add member"
      onClose={onClose}
      footer={<>
        <button className="btn" type="button" onClick={onClose}>Cancel</button>
        <button className="btn btn-primary" type="submit" form="member-form" disabled={busy}>{busy ? 'Adding…' : 'Add member'}</button>
      </>}
    >
      <form id="member-form" onSubmit={save} style={{ display: 'contents' }}>
        <ErrorBox errors={error} />
        <Field label="Full name"><input className="input" required minLength={2} maxLength={50} value={form.name} onChange={set('name')} /></Field>
        <div className="field-row">
          <Field label="Email"><input className="input" type="email" required value={form.email} onChange={set('email')} /></Field>
          <Field label="Phone" hint="10 digits"><input className="input" required pattern="[0-9]{10}" inputMode="numeric" value={form.phoneNo} onChange={set('phoneNo')} /></Field>
        </div>
        <Field label="Password" hint="8–64 characters. They sign in with their email and this password.">
          <input className="input" type="password" autoComplete="new-password" required minLength={8} maxLength={64} value={form.password} onChange={set('password')} />
        </Field>
        <Field label="Role">
          <select className="input" value={form.role} onChange={set('role')} disabled={!isAdmin}>
            <option value="USER">USER (member)</option>
            {isAdmin && <option value="LIBRARIAN">LIBRARIAN</option>}
          </select>
        </Field>
        {librarian && (
          <Field label="Library" hint="A librarian works at one library at a time.">
            <LibrarySelect libraries={libraries} value={form.libraryId} onChange={(v) => setForm({ ...form, libraryId: v })} />
          </Field>
        )}
        {librarian && libraries.length === 0 && <div className="error-box">Create a library first on the Libraries page.</div>}
      </form>
    </Modal>
  );
}

function AssignLibrary({ user, libraries, onClose, onSaved }) {
  const already = user.role === 'LIBRARIAN';
  const [libraryId, setLibraryId] = useState(already && user.libraryId ? String(user.libraryId) : '');
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  async function save(e) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await api.setRole(user.id, 'LIBRARIAN', Number(libraryId));
      onSaved();
    } catch (err) {
      setError(err.status === 403 ? 'Only the admin can change roles.' : err.message);
      setBusy(false);
    }
  }

  return (
    <Modal
      title={already ? `Change ${user.name}'s library` : `Make ${user.name} a librarian`}
      onClose={onClose}
      footer={<>
        <button className="btn" type="button" onClick={onClose}>Cancel</button>
        <button className="btn btn-primary" type="submit" form="assign-form" disabled={busy || !libraryId}>{busy ? 'Saving…' : already ? 'Save library' : 'Make librarian'}</button>
      </>}
    >
      <form id="assign-form" onSubmit={save} style={{ display: 'contents' }}>
        <ErrorBox errors={error} />
        <p className="muted" style={{ margin: 0, fontSize: 14 }}>
          A librarian works at one library at a time.{already ? ' Choosing a new one replaces the current library.' : ''}
        </p>
        <Field label="Library">
          <LibrarySelect libraries={libraries} value={libraryId} onChange={setLibraryId} />
        </Field>
      </form>
    </Modal>
  );
}
