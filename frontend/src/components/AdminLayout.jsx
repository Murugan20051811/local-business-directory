import { Navigate, NavLink, Outlet } from "react-router-dom";
import useAuth from "../hooks/useAuth";

export default function AdminLayout() {
  const { user, isLoggedIn } = useAuth();

  if (!isLoggedIn) return <Navigate to="/login" replace />;
  if (user?.role !== "ADMIN") return <Navigate to="/" replace />;

  return (
    <section className="owner-area admin-area">
      <h1>Admin dashboard</h1>
      <nav className="owner-nav" aria-label="Admin">
        <NavLink to="/admin" end>Overview</NavLink>
        <NavLink to="/admin/businesses">Businesses</NavLink>
        <NavLink to="/admin/users">Users</NavLink>
        <NavLink to="/admin/categories">Categories</NavLink>
        <NavLink to="/admin/reviews">Reviews</NavLink>
        <NavLink to="/admin/reports">Reports</NavLink>
      </nav>
      <Outlet />
    </section>
  );
}
