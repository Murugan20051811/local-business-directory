import { Link, NavLink } from "react-router-dom";
import useAuth from "../hooks/useAuth";

export default function Header() {
  const { user, isLoggedIn, signOut } = useAuth();

  return (
    <header className="site-header">
      <div className="container">
        <Link to="/" className="brand">Local Business Directory</Link>
        <nav className="nav" aria-label="Main">
          <NavLink to="/" end>Home</NavLink>
          <NavLink to="/map">Map</NavLink>
          {isLoggedIn ? (
            <>
              <span className="nav-user">{user?.name} ({user?.role})</span>
              <button type="button" className="link-button" onClick={signOut}>Log out</button>
            </>
          ) : (
            <>
              <NavLink to="/login">Log in</NavLink>
              <NavLink to="/register">Register</NavLink>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}