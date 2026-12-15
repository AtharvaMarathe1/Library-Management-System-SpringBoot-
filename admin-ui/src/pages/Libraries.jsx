import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api, pageContent } from '../api.js';
import { useAuth } from '../auth.jsx';
import Icon from '../components/Icon.jsx';
import { Empty, ErrorBox, Field, loadAll, Modal, PageHeader, useScopedLoad } from '../components/ui.jsx';

export default function Libraries() {
  const { isAdmin } = useAuth();
  const [params, setParams] = useSearchParams();
  const [q, setQ] = useState('');
  const [search, setSearch] = useState('');
  const { data, loading, reload } = useScopedLoad(
    () => loadAll({ libraries: () => api.libraries(search ? { name: search } : {}), users: api.users, books: api.books }),
    [search]
  );
  const [editing, setEditing] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (params.get('new')) {
      if (isAdmin) setEditing({});
      setParams({}, { replace: true });
    }
  }, [params, setParams, isAdmin]);

  // Search on the server (the libraries endpoint supports ?name=), shortly after typing stops.
  useEffect(() => {
    const t = setTimeout(() => setSearch(q.trim()), 300);
    return () => clearTimeout(t);
  }, [q]);

  const libraries = pageContent(data?.libraries);
  const users = data?.users || [];
  const books = data?.books || [];
  // A librarian's library is stored on their account (Members page), so read it from there.
  const librariansOf = (id) => users.filter((u) => u.role === 'LIBRARIAN' && Number(u.libraryId) === Number(id));
  const bookCount = (id) => books.filter((b) => Number(b.libraryid) === Number(id)).length;

  async function remove(lib) {
    if (!window.confirm(`Delete “${lib.libraryName}”? This cannot be undone.`)) return;
    setError(null);
    try {
      await api.deleteLibrary(lib.libraryId);
      await reload();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <>
      <PageHeader title={isAdmin ? 'Libraries' : 'My library'} subtitle={isAdmin ? 'Branches in the Libra network' : 'The library you are assigned to'}>
        {isAdmin && (
          <>
            <div className="search">
              <Icon name="search" />
              <input className="input" placeholder="Search by name" aria-label="Search libraries" value={q} onChange={(e) => setQ(e.target.value)} />
            </div>
            <button className="btn btn-primary" onClick={() => setEditing({})}><Icon name="plus" /> New library</button>
          </>
        )}
      </PageHeader>

      <ErrorBox errors={[...(data?.errors || []), error]} />

      <section className="card">
        {libraries.length === 0 ? (
          <Empty>{loading ? 'Loading…' : search ? 'No libraries match.' : 'No libraries yet. Create the first one.'}</Empty>
        ) : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Library</th><th>Address</th><th>Librarian</th><th>Books</th><th className="actions">Actions</th></tr></thead>
              <tbody>
                {libraries.map((l) => (
                  <tr key={l.libraryId}>
                    <td><div className="cell-main">{l.libraryName}</div><div className="cell-sub mono">id {l.libraryId}</div></td>
                    <td className="muted">{l.libraryAddress}</td>
                    <td>
                      {librariansOf(l.libraryId).length
                        ? librariansOf(l.libraryId).map((u) => <div key={u.id}>{u.name}</div>)
                        : <span className="muted">Not assigned</span>}
                    </td>
                    <td>{bookCount(l.libraryId)}</td>
                    <td className="actions">
                      <button className="btn btn-sm" onClick={() => setEditing(l)}>Edit</button>
                      {isAdmin && <button className="btn btn-sm btn-danger" onClick={() => remove(l)}>Delete</button>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {editing && (
        <LibraryForm lib={editing} onClose={() => setEditing(null)} onSaved={() => { setEditing(null); reload(); }} />
      )}
    </>
  );
}

function LibraryForm({ lib, onClose, onSaved }) {
  const isNew = !lib.libraryId;
  const [name, setName] = useState(lib.libraryName || '');
  const [address, setAddress] = useState(lib.libraryAddress || '');
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  async function save(e) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    const body = { libraryName: name.trim(), libraryAddress: address.trim() };
    try {
      if (isNew) await api.addLibrary(body);
      else await api.updateLibrary(lib.libraryId, body); // librarians are assigned on the Members page
      onSaved();
    } catch (err) {
      setError(err.message);
      setBusy(false);
    }
  }

  return (
    <Modal
      title={isNew ? 'New library' : `Edit “${lib.libraryName}”`}
      onClose={onClose}
      footer={<>
        <button className="btn" type="button" onClick={onClose}>Cancel</button>
        <button className="btn btn-primary" type="submit" form="library-form" disabled={busy}>{busy ? 'Saving…' : 'Save library'}</button>
      </>}
    >
      <form id="library-form" onSubmit={save} style={{ display: 'contents' }}>
        <ErrorBox errors={error} />
        <Field label="Name"><input className="input" required maxLength={150} value={name} onChange={(e) => setName(e.target.value)} /></Field>
        <Field label="Address"><textarea className="input" required maxLength={255} rows={3} value={address} onChange={(e) => setAddress(e.target.value)} /></Field>
        <p className="muted" style={{ margin: 0, fontSize: 13 }}>To assign a librarian, go to Members and set their role to LIBRARIAN or use “Change library”.</p>
      </form>
    </Modal>
  );
}
