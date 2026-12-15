import { useCallback, useEffect, useState } from 'react';
import Icon from './Icon.jsx';
import { useAuth } from '../auth.jsx';
import { applyScope } from '../lookup.js';

// Loads data from one or more API calls and keeps loading/error state.
export function useLoad(loader, deps = []) {
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  // eslint-disable-next-line react-hooks/exhaustive-deps
  const reload = useCallback(() => {
    setLoading(true);
    setError(null);
    return loader()
      .then(setData)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, deps);

  useEffect(() => { reload(); }, [reload]);
  return { data, error, loading, reload, setData };
}

// useLoad, then limited to the signed-in librarian's library (admins see everything).
export function useScopedLoad(loader, deps = []) {
  const { scope } = useAuth();
  const result = useLoad(loader, deps);
  return { ...result, data: applyScope(result.data, scope) };
}

// Like Promise.all, but one failing service does not hide the others.
export async function loadAll(calls) {
  const keys = Object.keys(calls);
  const results = await Promise.allSettled(keys.map((k) => calls[k]()));
  const out = { errors: [] };
  results.forEach((r, i) => {
    if (r.status === 'fulfilled') out[keys[i]] = r.value;
    else { out[keys[i]] = null; out.errors.push(`${keys[i]}: ${r.reason.message}`); }
  });
  return out;
}

export function PageHeader({ title, subtitle, children }) {
  return (
    <div className="page-header">
      <div className="page-title">
        <h1>{title}</h1>
        {subtitle && <p className="muted">{subtitle}</p>}
      </div>
      <div className="page-actions">{children}</div>
    </div>
  );
}

export function ErrorBox({ errors }) {
  const list = (Array.isArray(errors) ? errors : [errors]).filter(Boolean);
  if (!list.length) return null;
  return (
    <div className="error-box" role="alert">
      {list.map((e) => <div key={e}>{e}</div>)}
    </div>
  );
}

const STATUS = {
  PENDING: { label: 'PENDING', cls: 'pill-pending' },
  APPROVED: { label: 'APPROVED', cls: 'pill-approved' },
  REJECTED: { label: 'REJECTED', cls: 'pill-rejected' },
  SUBMITTED: { label: 'RETURNED', cls: 'pill-submitted' },
  ISSUED: { label: 'ISSUED', cls: 'pill-pending' },
  NOT_ISSUED: { label: 'ON SHELF', cls: 'pill-approved' },
  RESERVED: { label: 'RESERVED', cls: 'pill-submitted' },
  ADMIN: { label: 'ADMIN', cls: 'pill-submitted' },
  LIBRARIAN: { label: 'LIBRARIAN', cls: 'pill-approved' },
  USER: { label: 'USER', cls: 'pill-neutral' },
};

export function Pill({ value }) {
  const s = STATUS[value] || { label: value ?? '—', cls: 'pill-neutral' };
  return <span className={`pill ${s.cls}`} title={value === 'SUBMITTED' ? 'SUBMITTED (book returned)' : undefined}>{s.label}</span>;
}

export function Modal({ title, onClose, children, footer }) {
  useEffect(() => {
    const onKey = (e) => { if (e.key === 'Escape') onClose(); };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose]);
  return (
    <div className="modal-backdrop" onMouseDown={(e) => { if (e.target === e.currentTarget) onClose(); }}>
      <div className="modal" role="dialog" aria-modal="true" aria-label={title}>
        <div className="modal-head">
          <h2>{title}</h2>
          <button className="icon-btn" aria-label="Close" onClick={onClose}><Icon name="close" /></button>
        </div>
        <div className="modal-body">{children}</div>
        {footer && <div className="modal-foot">{footer}</div>}
      </div>
    </div>
  );
}

export function Field({ label, children, hint }) {
  return (
    <label className="field">
      <span className="field-label">{label}</span>
      {children}
      {hint && <span className="field-hint">{hint}</span>}
    </label>
  );
}

export function Empty({ children }) {
  return <div className="empty muted">{children}</div>;
}

export function formatDate(d) {
  if (!d) return '—';
  const date = new Date(d);
  if (Number.isNaN(date.getTime())) return d;
  return date.toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' });
}

// Groups book copies by bookId: { [bookId]: { total, available, reserved, issued, copies } }
// "available" = on the shelf (NOT_ISSUED); copies are sorted by copy number.
export function copyStats(copies) {
  const map = {};
  for (const c of copies || []) {
    const s = (map[c.bookId] ||= { total: 0, available: 0, reserved: 0, issued: 0, copies: [] });
    s.total += 1;
    if (c.status === 'NOT_ISSUED') s.available += 1;
    else if (c.status === 'RESERVED') s.reserved += 1;
    else if (c.status === 'ISSUED') s.issued += 1;
    s.copies.push(c);
  }
  for (const s of Object.values(map)) s.copies.sort((a, b) => a.copyNumber - b.copyNumber);
  return map;
}

// The copy a new borrow request will reserve: lowest copy number on the shelf.
export function nextCopy(stats, bookId) {
  return (stats[bookId]?.copies || []).find((c) => c.status === 'NOT_ISSUED');
}
