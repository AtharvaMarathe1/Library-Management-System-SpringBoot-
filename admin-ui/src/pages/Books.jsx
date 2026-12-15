import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { api, pageContent } from '../api.js';
import { useAuth } from '../auth.jsx';
import Icon from '../components/Icon.jsx';
import { copyStats, Empty, ErrorBox, Field, loadAll, Modal, PageHeader, useScopedLoad } from '../components/ui.jsx';

const EMPTY_BOOK = { name: '', author: '', category: '', description: '', imgURL: '', libraryid: '', quantity: 1 };

export default function Books() {
  const { scope } = useAuth(); // a librarian's library (undefined for the admin)
  const [params, setParams] = useSearchParams();
  const { data, loading, reload } = useScopedLoad(() => loadAll({
    books: api.books, copies: () => api.copies(), libraries: () => api.libraries(),
  }));
  const [q, setQ] = useState('');
  const [category, setCategory] = useState('');
  const [editing, setEditing] = useState(null); // book object, or EMPTY_BOOK for new
  const [error, setError] = useState(null);
  // A librarian's new books always go to their own library.
  const newBook = scope !== undefined ? { ...EMPTY_BOOK, libraryid: scope } : EMPTY_BOOK;

  useEffect(() => {
    if (params.get('new')) {
      setEditing(newBook);
      setParams({}, { replace: true });
    }
  }, [params, setParams]); // eslint-disable-line react-hooks/exhaustive-deps

  const books = data?.books || [];
  const libraries = pageContent(data?.libraries);
  const libName = (id) => libraries.find((l) => Number(l.libraryId) === Number(id))?.libraryName;
  const stats = copyStats(data?.copies);
  const categories = [...new Set(books.map((b) => b.category).filter(Boolean))].sort();

  const term = q.trim().toLowerCase();
  const shown = books
    .filter((b) => !category || b.category === category)
    .filter((b) => !term || [b.name, b.author, b.category].some((v) => v?.toLowerCase().includes(term)))
    .sort((a, b) => (a.name || '').localeCompare(b.name || ''));

  async function remove(book) {
    const s = stats[book.bookid];
    const extra = s?.total ? `\n\nIts ${s.total} cop${s.total === 1 ? 'y stays' : 'ies stay'} in inventory (there is no delete-copies endpoint).` : '';
    if (!window.confirm(`Delete "${book.name}"? This cannot be undone.${extra}`)) return;
    setError(null);
    try {
      await api.deleteBook(book.bookid);
      await reload();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <>
      <PageHeader title="Books" subtitle={`${books.length} titles in the catalog`}>
        <div className="search">
          <Icon name="search" />
          <input className="input" placeholder="Search title, author, category" aria-label="Search books" value={q} onChange={(e) => setQ(e.target.value)} />
        </div>
        <select className="input" style={{ width: 180 }} aria-label="Filter by category" value={category} onChange={(e) => setCategory(e.target.value)}>
          <option value="">All categories</option>
          {categories.map((c) => <option key={c}>{c}</option>)}
        </select>
        <button className="btn btn-primary" onClick={() => setEditing(newBook)}><Icon name="plus" /> Add book</button>
      </PageHeader>

      <ErrorBox errors={[...(data?.errors || []), error]} />

      <section className="card">
        {shown.length === 0 ? (
          <Empty>{loading ? 'Loading…' : books.length ? 'No books match your search.' : 'No books yet. Add the first one.'}</Empty>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Book</th><th>Category</th><th>Library</th><th>Copies</th><th className="actions">Actions</th></tr>
              </thead>
              <tbody>
                {shown.map((b) => {
                  const s = stats[b.bookid] || { total: 0, available: 0 };
                  return (
                    <tr key={b.bookid}>
                      <td>
                        <div className="book-cell">
                          {/^https?:\/\//.test(b.imgURL || '') ? <img className="cover" src={b.imgURL} alt="" /> : <div className="cover" />}
                          <div><div className="cell-main">{b.name}</div><div className="cell-sub">{b.author} · id {b.bookid}</div></div>
                        </div>
                      </td>
                      <td>{b.category || '—'}</td>
                      <td>{libName(b.libraryid) || (b.libraryid ? `#${b.libraryid}` : '—')}</td>
                      <td>
                        <span className="cell-main">{s.available}</span><span className="muted"> / {s.total} free</span>
                        {s.total !== b.quantity && <div className="cell-sub" title="Book.quantity in book-service">quantity field: {b.quantity}</div>}
                      </td>
                      <td className="actions">
                        <Link className="btn btn-sm" to={`/copies?book=${b.bookid}`}>Copies</Link>
                        <button className="btn btn-sm" onClick={() => setEditing(b)}>Edit</button>
                        <button className="btn btn-sm btn-danger" onClick={() => remove(b)}>Delete</button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {editing && (
        <BookForm
          book={editing}
          libraries={libraries}
          locked={scope !== undefined}
          onClose={() => setEditing(null)}
          onSaved={() => { setEditing(null); reload(); }}
        />
      )}
    </>
  );
}

function BookForm({ book, libraries, locked, onClose, onSaved }) {
  const isNew = !book.bookid;
  const [form, setForm] = useState({ ...book, libraryid: book.libraryid || '' });
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function save(e) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    const payload = {
      ...form,
      name: form.name.trim(),
      author: form.author.trim(),
      libraryid: Number(form.libraryid) || 0,
      quantity: Number(form.quantity) || 0,
    };
    try {
      if (isNew) {
        const saved = await api.addBook(payload);
        // Create the physical copies in inventory so both counts start equal.
        if (payload.quantity > 0) await api.addCopies(saved.bookid, payload.quantity);
      } else {
        await api.updateBook(payload);
      }
      onSaved();
    } catch (err) {
      setError(err.message);
      setBusy(false);
    }
  }

  return (
    <Modal
      title={isNew ? 'Add book' : `Edit “${book.name}”`}
      onClose={onClose}
      footer={<>
        <button className="btn" type="button" onClick={onClose}>Cancel</button>
        <button className="btn btn-primary" type="submit" form="book-form" disabled={busy}>{busy ? 'Saving…' : 'Save book'}</button>
      </>}
    >
      <form id="book-form" onSubmit={save} style={{ display: 'contents' }}>
        <ErrorBox errors={error} />
        <Field label="Title"><input className="input" required value={form.name} onChange={set('name')} /></Field>
        <div className="field-row">
          <Field label="Author"><input className="input" required value={form.author} onChange={set('author')} /></Field>
          <Field label="Category"><input className="input" value={form.category || ''} onChange={set('category')} /></Field>
        </div>
        <Field label="Description"><textarea className="input" rows={3} value={form.description || ''} onChange={set('description')} /></Field>
        <Field label="Cover image URL" hint="Optional. A link starting with http:// or https://"><input className="input" value={form.imgURL || ''} onChange={set('imgURL')} /></Field>
        <div className="field-row">
          <Field label="Library" hint={locked ? 'Books you add belong to your library.' : undefined}>
            <select className="input" value={form.libraryid} onChange={set('libraryid')} disabled={locked}>
              {!locked && <option value="">— none —</option>}
              {libraries.map((l) => <option key={l.libraryId} value={l.libraryId}>{l.libraryName}</option>)}
            </select>
          </Field>
          {isNew ? (
            <Field label="Copies to create" hint="Added to inventory as ON SHELF">
              <input className="input" type="number" min="0" max="500" value={form.quantity} onChange={set('quantity')} />
            </Field>
          ) : (
            <Field label="Quantity field" hint="Use the Copies page to add real copies">
              <input className="input" type="number" min="0" value={form.quantity} onChange={set('quantity')} />
            </Field>
          )}
        </div>
      </form>
    </Modal>
  );
}
