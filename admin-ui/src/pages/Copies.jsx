import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api } from '../api.js';
import Icon from '../components/Icon.jsx';
import { copyStats, Empty, ErrorBox, loadAll, PageHeader, Pill, useScopedLoad } from '../components/ui.jsx';

export default function Copies() {
  const [params, setParams] = useSearchParams();
  const bookId = params.get('book') || '';
  const { data, loading, reload } = useScopedLoad(() => loadAll({ books: api.books, copies: () => api.copies() }));
  const [qty, setQty] = useState(1);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState(null);

  const books = [...(data?.books || [])].sort((a, b) => (a.name || '').localeCompare(b.name || ''));
  const stats = copyStats(data?.copies);
  const book = books.find((b) => String(b.bookid) === bookId);
  const selected = stats[bookId]?.copies || [];

  async function addCopies(e) {
    e.preventDefault();
    const n = Number(qty);
    if (!book || n < 1) return;
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      await api.addCopies(book.bookid, n);
      // Keep book-service's quantity field equal to the real number of copies.
      const total = (stats[bookId]?.total || 0) + n;
      await api.updateBook({ ...book, quantity: total }).catch(() => {});
      setNotice(`Added ${n} cop${n === 1 ? 'y' : 'ies'} of “${book.name}”. It now has ${total}.`);
      setQty(1);
      await reload();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <PageHeader title="Book copies" subtitle="Each physical copy is tracked in inventory as ON SHELF or ISSUED.">
        <select className="input" style={{ width: 280 }} aria-label="Choose a book" value={bookId}
          onChange={(e) => setParams(e.target.value ? { book: e.target.value } : {})}>
          <option value="">All books (overview)</option>
          {books.map((b) => <option key={b.bookid} value={b.bookid}>{b.name}</option>)}
        </select>
        <button className="btn" onClick={reload} disabled={loading}><Icon name="refresh" /> Refresh</button>
      </PageHeader>

      <ErrorBox errors={[...(data?.errors || []), error]} />
      {notice && <div className="notice">{notice}</div>}

      {!book ? (
        <section className="card">
          {books.length === 0 ? (
            <Empty>{loading ? 'Loading…' : 'No books yet. Add a book first.'}</Empty>
          ) : (
            <div className="table-wrap">
              <table>
                <thead><tr><th>Book</th><th>Total copies</th><th>On shelf</th><th>Reserved</th><th>Issued</th><th className="actions"></th></tr></thead>
                <tbody>
                  {books.map((b) => {
                    const s = stats[b.bookid] || { total: 0, available: 0, reserved: 0, issued: 0 };
                    return (
                      <tr key={b.bookid}>
                        <td><div className="cell-main">{b.name}</div><div className="cell-sub">{b.author}</div></td>
                        <td>{s.total}</td>
                        <td>{s.available}</td>
                        <td>{s.reserved}</td>
                        <td>{s.issued}</td>
                        <td className="actions"><button className="btn btn-sm" onClick={() => setParams({ book: b.bookid })}>Manage</button></td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </section>
      ) : (
        <div className="two-col">
          <section className="card main">
            <div className="card-head">
              <h2>{book.name}</h2>
              <span className="muted push" style={{ fontSize: 14 }}>
                {stats[bookId]?.available || 0} on shelf · {stats[bookId]?.reserved || 0} reserved · {stats[bookId]?.issued || 0} issued
              </span>
            </div>
            {selected.length === 0 ? (
              <Empty>No copies yet. Add some on the right.</Empty>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead><tr><th>Copy no.</th><th>Copy id</th><th>Status</th></tr></thead>
                  <tbody>
                    {selected.map((c) => (
                      <tr key={c.id}>
                        <td className="cell-main">#{c.copyNumber}</td>
                        <td className="mono">{c.id}</td>
                        <td><Pill value={c.status} /></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
          <section className="side">
            <form className="card card-pad" onSubmit={addCopies}>
              <h2 style={{ fontSize: 18 }}>Add copies</h2>
              <p className="muted" style={{ margin: 0, fontSize: 14 }}>New copies start ON SHELF and are numbered after the existing ones.</p>
              <label className="field">
                <span className="field-label">How many?</span>
                <input className="input" type="number" min="1" max="500" value={qty} onChange={(e) => setQty(e.target.value)} />
              </label>
              <button className="btn btn-primary" type="submit" disabled={busy}><Icon name="plus" /> {busy ? 'Adding…' : 'Add copies'}</button>
            </form>
            <div className="card card-pad">
              <h2 style={{ fontSize: 18 }}>How issuing works</h2>
              <p className="muted" style={{ margin: 0, fontSize: 14, lineHeight: 1.55 }}>
                A new borrow request reserves the lowest-numbered copy ON SHELF (RESERVED). Approving it makes the copy ISSUED; rejecting or deleting the request, or marking the book returned, puts it back ON SHELF.
              </p>
            </div>
          </section>
        </div>
      )}
    </>
  );
}
