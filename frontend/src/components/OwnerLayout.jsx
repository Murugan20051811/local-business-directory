import { Link, Navigate, NavLink, Outlet } from "react-router-dom";
import useAuth from "../hooks/useAuth";

export default function OwnerLayout() {
  const { user, isLoggedIn } = useAuth();

  if (!isLoggedIn) return <Navigate to="/login" replace />;
  if (user?.role !== "OWNER") {
    return (
      <section>
        <h1>Owner access required</h1>
        <p role="alert">This area is only available to business owners.</p>
        <Link to="/">Return to the directory</Link>
      </section>
    );
  }

  return (
    <section className="owner-area">
      <h1>Owner dashboard</h1>
      <nav className="owner-nav" aria-label="Owner">
        <NavLink to="/owner" end>Dashboard</NavLink>
        <NavLink to="/owner/listings">My listings</NavLink>
      </nav>
      <Outlet />
    </section>
  );
}
