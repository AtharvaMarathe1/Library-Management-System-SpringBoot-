import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api } from '../api.js';
import Icon from '../components/Icon.jsx';
import { copyStats, Empty, ErrorBox, Field, formatDate, loadAll, Modal, PageHeader, Pill, useLoad } from '../components/ui.jsx';
import { makeLookup, sortBorrows } from '../lookup.js';

const FILTERS = [
  { key: 'ALL', label: 'All' },
  { key: 'PENDING', label: 'Pending' },
  { key: 'APPROVED', label: 'Borrowed' },
  { key: 'SUBMITTED', label: 'Returned' },
  { key: 'REJECTED', label: 'Rejected' },
];

export default function Borrows() {
  const [params, setParams] = useSearchParams();
  const { data, loading, reload } = useLoad(() => loadAll({
    borrows: api.borrows, books: api.books, copies: () => api.copies(), users: api.users,
  }));
  const [filter, setFilter] = useState('ALL');
  const [q, setQ] = useState('');
  const [busyId, setBusyId] = useState(null);
  const [error, setError] = useState(null);
  const [creating, setCreating] = useState(false);

  useEffect(() => {
    if (params.get('new')) {
      setCreating(true);
      setParams({}, { replace: true });
    }
  }, [params, setParams]);

  const lookup = makeLookup(data || {});
  const all = sortBorrows(data?.borrows).map(lookup.borrow);
  const count = (k) => (k === 'ALL' ? all.length : all.filter((r) => r.status === k).length);
  const term = q.trim().toLowerCase();
  const rows = all
    .filter((r) => filter === 'ALL' || r.status === filter)
    .filter((r) => !term || [r.bookName, r.userName, r.userEmail].some((v) => v?.toLowerCase().includes(term)));
  const today = new Date().toISOString().slice(0, 10);

  async function run(id, fn) {
    setBusyId(id);
    setError(null);
    try {
      await fn();
      await reload();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusyId(null);
    }
  }

  const setStatus = (r, status) => run(r.borrowedBookId, () => api.setBorrowStatus(r.borrowedBookId, status));
  const remove = (r) => {
    if (!window.confirm(`Delete the borrow record for “${r.bookName}” by ${r.userName}? This cannot be undone.`)) return;
    run(r.borrowedBookId, () => api.deleteBorrow(r.bookcopyid, r.userid));
  };

  return (
    <>
      <PageHeader title="Borrow requests" subtitle="Approve, reject and close out borrows. Approving issues the copy in inventory.">
        <div className="search">
          <Icon name="search" />
          <input className="input" placeholder="Search book or member" aria-label="Search borrow requests" value={q} onChange={(e) => setQ(e.target.value)} />
        </div>
        <button className="btn" onClick={reload} disabled={loading}><Icon name="refresh" /> Refresh</button>
        <button className="btn btn-primary" onClick={() => setCreating(true)}><Icon name="plus" /> New request</button>
      </PageHeader>

      <ErrorBox errors={[...(data?.errors || []), error]} />

      <section className="card">
        <div className="card-head">
          <div className="segmented" style={{ marginLeft: 0 }}>
            {FILTERS.map((f) => (
              <button key={f.key} className={`btn btn-sm ${filter === f.key ? 'btn-dark' : ''}`} onClick={() => setFilter(f.key)}>
                {f.label} <span style={{ opacity: 0.7 }}>{count(f.key)}</span>
              </button>
            ))}
          </div>
        </div>
        {rows.length === 0 ? (
          <Empty>{loading ? 'Loading…' : 'No borrow requests here.'}</Empty>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>#</th><th>Book copy</th><th>Member</th><th>Issued</th><th>Due back</th><th>Status</th><th className="actions">Actions</th></tr>
              </thead>
              <tbody>
                {rows.map((r) => {
                  const busy = busyId === r.borrowedBookId;
                  const overdue = r.status === 'APPROVED' && r.returndate && r.returndate < today;
                  return (
                    <tr key={r.borrowedBookId}>
                      <td className="mono muted">{r.borrowedBookId}</td>
                      <td><div className="cell-main">{r.bookName}</div><div className="cell-sub mono">{r.copyLabel}</div></td>
                      <td><div>{r.userName}</div><div className="cell-sub">{r.userEmail}</div></td>
                      <td className="muted">{formatDate(r.issueddate)}</td>
                      <td>
                        <span className={overdue ? '' : 'muted'} style={overdue ? { color: '#9a3412', fontWeight: 600 } : undefined}>{formatDate(r.returndate)}</span>
                        {overdue && <div className="cell-sub" style={{ color: '#9a3412' }}>overdue</div>}
                      </td>
                      <td><Pill value={r.status} /></td>
                      <td className="actions">
                        {r.status === 'PENDING' && <>
                          <button className="btn btn-sm btn-primary" disabled={busy} onClick={() => setStatus(r, 'APPROVED')}>Approve</button>
                          <button className="btn btn-sm btn-danger" disabled={busy} onClick={() => setStatus(r, 'REJECTED')}>Reject</button>
                        </>}
                        {r.status === 'APPROVED' && (
                          <button className="btn btn-sm" disabled={busy} onClick={() => setStatus(r, 'SUBMITTED')}>Mark returned</button>
                        )}
                        <button className="btn btn-sm btn-danger" disabled={busy} onClick={() => remove(r)}>Delete</button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {creating && (
        <NewBorrow data={data} onClose={() => setCreating(false)} onSaved={() => { setCreating(false); reload(); }} />
      )}
    </>
  );
}

function NewBorrow({ data, onClose, onSaved }) {
  const users = [...(data?.users || [])].sort((a, b) => (a.name || '').localeCompare(b.name || ''));
  const books = [...(data?.books || [])].sort((a, b) => (a.name || '').localeCompare(b.name || ''));
  const stats = copyStats(data?.copies);
  const [userId, setUserId] = useState('');
  const [bookId, setBookId] = useState('');
  const [copyId, setCopyId] = useState('');
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const free = (stats[bookId]?.copies || []).filter((c) => c.status === 'NOT_ISSUED');

  async function save(e) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await api.createBorrow(copyId, userId);
      onSaved();
    } catch (err) {
      setError(err.message);
      setBusy(false);
    }
  }

  return (
    <Modal
      title="New borrow request"
      onClose={onClose}
      footer={<>
        <button className="btn" type="button" onClick={onClose}>Cancel</button>
        <button className="btn btn-primary" type="submit" form="borrow-form" disabled={busy || !userId || !copyId}>{busy ? 'Creating…' : 'Create request'}</button>
      </>}
    >
      <form id="borrow-form" onSubmit={save} style={{ display: 'contents' }}>
        <ErrorBox errors={error} />
        <p className="muted" style={{ margin: 0, fontSize: 14 }}>The request starts as PENDING. Approve it to issue the copy.</p>
        <Field label="Member">
          <select className="input" required value={userId} onChange={(e) => setUserId(e.target.value)}>
            <option value="">Choose a member…</option>
            {users.map((u) => <option key={u.id} value={u.id}>{u.name} ({u.email})</option>)}
          </select>
        </Field>
        <Field label="Book">
          <select className="input" required value={bookId} onChange={(e) => { setBookId(e.target.value); setCopyId(''); }}>
            <option value="">Choose a book…</option>
            {books.map((b) => {
              const n = (stats[b.bookid]?.copies || []).filter((c) => c.status === 'NOT_ISSUED').length;
              return <option key={b.bookid} value={b.bookid} disabled={n === 0}>{b.name} — {n} on shelf</option>;
            })}
          </select>
        </Field>
        <Field label="Copy" hint={bookId && free.length === 0 ? 'No copies of this book are on the shelf.' : undefined}>
          <select className="input" required value={copyId} disabled={!bookId} onChange={(e) => setCopyId(e.target.value)}>
            <option value="">Choose a copy…</option>
            {free.map((c) => <option key={c.id} value={c.id}>Copy #{c.copyNumber} (id {c.id})</option>)}
          </select>
        </Field>
      </form>
    </Modal>
  );
}
