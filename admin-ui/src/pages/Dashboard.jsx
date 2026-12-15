import { useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';
import Icon from '../components/Icon.jsx';
import { copyStats, Empty, ErrorBox, formatDate, loadAll, PageHeader, Pill, useScopedLoad } from '../components/ui.jsx';
import { makeLookup, sortBorrows } from '../lookup.js';

function greeting() {
  const h = new Date().getHours();
  return h < 12 ? 'Good morning' : h < 17 ? 'Good afternoon' : 'Good evening';
}

export default function Dashboard() {
  const { user, isAdmin } = useAuth();
  const { data, loading, reload } = useScopedLoad(() => loadAll({
    books: api.books, copies: () => api.copies(), borrows: api.borrows, users: api.users, libraries: () => api.libraries(),
  }));
  const myLibrary = isAdmin ? null : (data?.libraries || [])[0];
  const [filter, setFilter] = useState('ALL');
  const [actionError, setActionError] = useState(null);
  const [busyId, setBusyId] = useState(null);

  const books = data?.books || [];
  const copies = data?.copies || [];
  const borrows = data?.borrows || [];
  const users = data?.users || [];
  const lookup = makeLookup({ books, copies, users });
  const stats = copyStats(copies);

  const issued = copies.filter((c) => c.status === 'ISSUED').length;
  const pending = borrows.filter((b) => b.status === 'PENDING').length;
  const members = users.filter((u) => u.role === 'USER').length;

  const rows = sortBorrows(borrows)
    .filter((b) => filter === 'ALL' || b.status === filter)
    .slice(0, 8)
    .map(lookup.borrow);

  const low = books
    .map((b) => ({ book: b, s: stats[b.bookid] || { total: 0, available: 0 } }))
    .sort((a, b) => a.s.available - b.s.available || a.s.total - b.s.total)
    .slice(0, 4);

  async function setStatus(id, status) {
    setBusyId(id);
    setActionError(null);
    try {
      await api.setBorrowStatus(id, status);
      await reload();
    } catch (e) {
      setActionError(e.message);
    } finally {
      setBusyId(null);
    }
  }

  const stat = (label, value, note, warn) => (
    <div className="card stat">
      <span className="stat-label">{label}</span>
      <span className={`stat-value ${warn ? 'warn' : ''}`}>{loading && !data ? '…' : value}</span>
      <span className="stat-note">{note}</span>
    </div>
  );

  return (
    <>
      <PageHeader title={`${greeting()}, ${user.name.split(' ')[0]}`} subtitle={isAdmin ? 'Here is what needs your attention today.'
        : myLibrary ? `Showing ${myLibrary.libraryName} only.` : 'You are not assigned to a library yet. Ask the admin to assign you one.'}>
        <button className="btn" onClick={reload} disabled={loading}><Icon name="refresh" /> Refresh</button>
        <Link className="btn btn-primary" to="/books?new=1"><Icon name="plus" /> Add book</Link>
      </PageHeader>

      <ErrorBox errors={[...(data?.errors || []), actionError]} />

      <div className="stats">
        {stat('Books', books.length, 'titles in catalog')}
        {stat('Copies issued', issued, `of ${copies.length} copies`)}
        {stat('Pending requests', pending, pending ? 'waiting for you' : 'all caught up', pending > 0)}
        {stat('Members', members, `${users.length} accounts in total`)}
      </div>

      <div className="two-col">
        <section className="card main">
          <div className="card-head">
            <h2>Borrow requests</h2>
            <div className="segmented">
              {['ALL', 'PENDING', 'APPROVED'].map((f) => (
                <button key={f} className={`btn btn-sm ${filter === f ? 'btn-dark' : ''}`} onClick={() => setFilter(f)}>
                  {f === 'ALL' ? 'All' : f[0] + f.slice(1).toLowerCase()}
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
                  <tr><th>Book copy</th><th>Member</th><th>Issued</th><th>Status</th><th className="actions">Action</th></tr>
                </thead>
                <tbody>
                  {rows.map((r) => (
                    <tr key={r.borrowedBookId}>
                      <td><div className="cell-main">{r.bookName}</div><div className="cell-sub mono">{r.copyLabel}</div></td>
                      <td>{r.userName}</td>
                      <td className="muted">{formatDate(r.issueddate)}</td>
                      <td><Pill value={r.status} /></td>
                      <td className="actions">
                        {r.status === 'PENDING' ? (
                          <>
                            <button className="btn btn-sm btn-primary" disabled={busyId === r.borrowedBookId} onClick={() => setStatus(r.borrowedBookId, 'APPROVED')}>Approve</button>
                            <button className="btn btn-sm btn-danger" disabled={busyId === r.borrowedBookId} onClick={() => setStatus(r.borrowedBookId, 'REJECTED')}>Reject</button>
                          </>
                        ) : (
                          <Link to="/borrows" className="btn btn-sm">View</Link>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="side">
          <div className="card card-pad">
            <h2 style={{ fontSize: 18 }}>Low on copies</h2>
            {low.length === 0 && <span className="muted" style={{ fontSize: 14 }}>No books yet.</span>}
            {low.map(({ book, s }) => {
              const pct = s.total ? Math.max(2, Math.round((s.available / s.total) * 100)) : 2;
              const color = s.available === 0 ? '#c2410c' : pct < 34 ? '#d97706' : '#0f766e';
              return (
                <div className="bar-row" key={book.bookid}>
                  <div className="bar-label"><strong>{book.name}</strong><span className="muted">{s.available} of {s.total} free</span></div>
                  <div className="bar"><div style={{ width: `${pct}%`, background: color }} /></div>
                </div>
              );
            })}
            <Link to="/copies" style={{ fontSize: 14, fontWeight: 600 }}>Create more copies →</Link>
          </div>
          <div className="card card-pad">
            <h2 style={{ fontSize: 18 }}>Quick actions</h2>
            <Link className="quick" to="/borrows?new=1">Create a borrow request <span className="muted">→</span></Link>
            <Link className="quick" to="/copies">Add copies of a book <span className="muted">→</span></Link>
            {isAdmin ? (
              <>
                <Link className="quick" to="/members">Manage member roles <span className="muted">→</span></Link>
                <Link className="quick" to="/libraries?new=1">Create a library <span className="muted">→</span></Link>
              </>
            ) : (
              <Link className="quick" to="/members?new=1">Add a member <span className="muted">→</span></Link>
            )}
          </div>
        </section>
      </div>
    </>
  );
}
