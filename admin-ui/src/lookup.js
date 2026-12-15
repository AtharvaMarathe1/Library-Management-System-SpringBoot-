// A borrow record only holds ids (bookcopyid, userid). These helpers turn
// them into names using the books, copies and users already loaded.
export function makeLookup({ books, copies, users }) {
  const bookById = new Map((books || []).map((b) => [Number(b.bookid), b]));
  const copyById = new Map((copies || []).map((c) => [Number(c.id), c]));
  const userById = new Map((users || []).map((u) => [Number(u.id), u]));

  return {
    book: (id) => bookById.get(Number(id)),
    user: (id) => userById.get(Number(id)),
    borrow(r) {
      const copy = copyById.get(Number(r.bookcopyid));
      const book = copy ? bookById.get(Number(copy.bookId)) : undefined;
      const user = userById.get(Number(r.userid));
      return {
        ...r,
        bookName: book?.name ?? (copy ? `Book #${copy.bookId}` : 'Unknown copy'),
        copyLabel: copy ? `copy ${copy.copyNumber} · id ${copy.id}` : `copy id ${r.bookcopyid}`,
        userName: user?.name ?? `Member #${r.userid}`,
        userEmail: user?.email ?? '',
      };
    },
  };
}

// Newest borrow requests first.
export function sortBorrows(list) {
  return [...(list || [])].sort((a, b) => (b.borrowedBookId ?? 0) - (a.borrowedBookId ?? 0));
}
