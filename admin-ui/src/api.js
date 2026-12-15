// All backend calls go through the API gateway (see vite.config.js).
// The gateway routes by Eureka service name: /<service-name>/<path>.
//
// Heads-up: two services register under swapped names in their
// application.properties, so the paths below look backwards on purpose:
//   inventoryService (book copies) -> "library-service"
//   libraryService   (libraries)   -> "inventory-service"
const BASE = '/api';
const USERS = `${BASE}/user-service`;
const BOOKS = `${BASE}/book-service`;
const COPIES = `${BASE}/library-service/api/book-copies`;
const LIBRARIES = `${BASE}/inventory-service/admin/libraries`;
const BORROW = `${BASE}/circulation-service/borrow`;

export class ApiError extends Error {
  constructor(message, status) {
    super(message);
    this.status = status;
  }
}

async function request(method, url, body) {
  const opts = { method, credentials: 'include', headers: {} };
  if (body !== undefined) {
    opts.headers['Content-Type'] = 'application/json';
    opts.body = JSON.stringify(body);
  }
  let res;
  try {
    res = await fetch(url, opts);
  } catch {
    throw new ApiError('Cannot reach the API gateway. Is it running on port 8088?', 0);
  }
  const text = await res.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch { data = text; }
  }
  if (!res.ok) {
    throw new ApiError(errorMessage(res.status, data), res.status);
  }
  // A web page instead of JSON means the request never reached the backend
  // (for example a hosting rewrite served index.html). Fail loudly instead of
  // handing HTML to the pages, which would crash them.
  if (typeof data === 'string' && /^\s*<(!doctype|html)/i.test(data)) {
    throw new ApiError(`Got a web page instead of data from ${url}. The /api forwarding is not reaching the gateway.`, res.status);
  }
  return data;
}

function errorMessage(status, data) {
  if (data && typeof data === 'object') {
    if (data.message) return data.message;
    // Validation errors from user-service come back as { field: message }.
    const values = Object.values(data).filter((v) => typeof v === 'string');
    if (values.length && !data.status) return values.join(' · ');
    if (data.error) return `${data.error} (${status})`;
  }
  if (typeof data === 'string' && data.length < 300) return data;
  if (status === 503) return 'Service unavailable. Is that service running and registered in Eureka?';
  if (status === 404) return 'Not found (404). The service may not be registered in Eureka yet.';
  return `Request failed (${status})`;
}

const qs = (params) => new URLSearchParams(params).toString();

export const api = {
  // Auth (user-service). Note: these live at /login, /register, ... (not /auth/...).
  login: (email, password) => request('POST', `${USERS}/login`, { email, password }),
  logout: () => request('POST', `${USERS}/logout`),
  me: () => request('GET', `${USERS}/me`),

  // Users
  users: () => request('GET', `${USERS}/users/`),
  // member: { name, email, phoneNo, password, role: 'USER'|'LIBRARIAN', libraryId }
  createMember: (member) => request('POST', `${USERS}/users`, member),
  // role: 'USER' | 'LIBRARIAN'; libraryId is required for LIBRARIAN
  setRole: (id, role, libraryId) =>
    request('PUT', `${USERS}/users/${id}/role?${qs(libraryId ? { role, libraryId } : { role })}`),

  // Books (book-service, mapped under /emp)
  books: () => request('GET', `${BOOKS}/emp/find`),
  addBook: (book) => request('POST', `${BOOKS}/emp/insert`, book),
  updateBook: (book) => request('PUT', `${BOOKS}/emp`, book),
  deleteBook: (id) => request('DELETE', `${BOOKS}/emp/${id}`),

  // Book copies (inventoryService)
  copies: (bookId) => request('GET', bookId ? `${COPIES}?${qs({ bookId })}` : COPIES),
  addCopies: (bookId, quantity) => request('POST', `${COPIES}/bulk`, { bookId, quantity }),

  // Libraries (libraryService)
  libraries: (params = {}) => request('GET', `${LIBRARIES}?${qs({ page: 0, size: 100, ...params })}`),
  addLibrary: (lib) => request('POST', LIBRARIES, lib),
  updateLibrary: (id, lib) => request('PUT', `${LIBRARIES}/${id}`, lib),
  deleteLibrary: (id) => request('DELETE', `${LIBRARIES}/${id}`),

  // Borrow requests (circulationService)
  borrows: () => request('GET', BORROW),
  // Reserves the lowest-numbered copy of the book that is on the shelf.
  createBorrowForBook: (bookId, userid) => request('POST', `${BORROW}/book?${qs({ bookId, userid })}`),
  setBorrowStatus: (id, status) => request('PUT', `${BORROW}/${id}/status?${qs({ status })}`),
  deleteBorrow: (bookcopyid, userid) => request('DELETE', `${BORROW}?${qs({ bookcopyid, userid })}`),
};

// Spring returns pages either as PageImpl ({content, totalElements, ...})
// or, in newer versions, as {content, page: {totalElements, ...}}.
export function pageContent(page) {
  if (!page) return [];
  if (Array.isArray(page)) return page;
  return page.content ?? [];
}
