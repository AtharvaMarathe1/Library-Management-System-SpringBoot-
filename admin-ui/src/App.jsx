import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth.jsx';
import Layout from './components/Layout.jsx';
import Login from './pages/Login.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Books from './pages/Books.jsx';
import Copies from './pages/Copies.jsx';
import Borrows from './pages/Borrows.jsx';
import Members from './pages/Members.jsx';
import Libraries from './pages/Libraries.jsx';

export default function App() {
  const { user, checking } = useAuth();

  if (checking) {
    return <div className="center-screen muted">Loading…</div>;
  }
  if (!user) {
    return (
      <Routes>
        <Route path="*" element={<Login />} />
      </Routes>
    );
  }
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<Dashboard />} />
        <Route path="books" element={<Books />} />
        <Route path="copies" element={<Copies />} />
        <Route path="borrows" element={<Borrows />} />
        <Route path="members" element={<Members />} />
        <Route path="libraries" element={<Libraries />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
