# Libra Admin UI

React (Vite) staff console for the Libra microservices: dashboard, books,
book copies, borrow requests, members and libraries. Only ADMIN and
LIBRARIAN accounts can sign in.

## Run it

1. Start the backend: `discovery-server` first, then `userService`,
   `bookService`, `inventoryService`, `libraryService`,
   `circulationService` and `api-gateway` (port 8088).
2. Start the UI:

   ```
   cd admin-ui
   npm install
   npm run dev
   ```

3. Open http://localhost:5173 and sign in with the admin account that
   user-service creates on startup. Its email and password are the
   `libra.admin.*` properties in
   `userService/src/main/resources/application.properties`.

All services keep data in memory (H2), so a restart clears it.

## How it talks to the backend

Every request goes to `/api/...`, which the Vite dev server forwards to the
gateway (see `vite.config.js`). The gateway routes by Eureka name,
for example `/api/book-service/emp/find`. All paths live in `src/api.js`.

Note: inventoryService registers as `library-service` and libraryService as
`inventory-service` (the names are swapped in their properties files), so
the paths in `src/api.js` follow that.

## Pages

| Page | Backend |
| --- | --- |
| Home (dashboard) | books, copies, borrows, users |
| Books | book-service `/emp/*` (+ creates copies on add) |
| Copies | inventory `/api/book-copies` |
| Borrow requests | circulation `/borrow` (approve issues the copy, return releases it) |
| Members | user-service `/users` (role change needs an ADMIN session) |
| Libraries | library-service `/admin/libraries` |
