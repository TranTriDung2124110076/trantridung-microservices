import { NavLink, Route, Routes } from "react-router-dom";
import AdminPage from "./pages/AdminPage.jsx";
import DeliveryPage from "./pages/DeliveryPage.jsx";

export default function App() {
  return (
    <div className="app-shell">
      <header className="topbar">
        <NavLink className="brand" to="/">
          <span className="brand-mark">G</span>
          <span>Giao Hàng<span className="brand-caption">VẬN CHUYỂN THÔNG MINH</span></span>
        </NavLink>
        <nav aria-label="Điều hướng chính">
          <NavLink end to="/">Dành cho khách hàng</NavLink>
          <NavLink to="/admin">Quản trị</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<DeliveryPage />} />
          <Route path="/admin" element={<AdminPage />} />
        </Routes>
      </main>
      <footer>Giao Hàng · Quản lý đơn giao nhanh chóng và minh bạch</footer>
    </div>
  );
}
