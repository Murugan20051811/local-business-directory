import { useState } from "react";
import { Link, NavLink, useLocation } from "react-router-dom";
import useAuth from "../hooks/useAuth";

export default function Header() {
  const { user, isLoggedIn, signOut } = useAuth();
  const { pathname } = useLocation();

  // The menu counts as open only on the page where it was opened,
  // so moving to another page closes it without any extra code.
  const [openOn, setOpenOn] = useState(null);
  const open = openOn === pathname;

  function closeMenu() {
    setOpenOn(null);
  }

  function handleKeyDown(event) {
    if (event.key === "Escape") closeMenu();
  }

  return (
    <header className="site-header" onKeyDown={handleKeyDown}>
      <div className="container">
        <Link to="/" className="brand">Local Business Directory</Link>

        <button
          type="button"
          className="menu-toggle"
          aria-expanded={open}
          aria-controls="main-nav"
          onClick={() => setOpenOn(open ? null : pathname)}
        >
          {open ? "Close" : "Menu"}
        </button>

        <nav id="main-nav" className={`nav${open ? " nav-open" : ""}`} aria-label="Main">
          <NavLink to="/" end>Home</NavLink>
          <NavLink to="/map">Map</NavLink>
          {isLoggedIn ? (
            <>
              <span className="nav-user">{user?.name} ({user?.role})</span>
              {user?.role === "OWNER" && <NavLink to="/owner/listings">My listings</NavLink>}
              {user?.role === "ADMIN" && <NavLink to="/admin">Admin</NavLink>}
              <NavLink to="/profile">Profile</NavLink>
              <button
                type="button"
                className="link-button"
                onClick={() => {
                  closeMenu();
                  signOut();
                }}
              >
                Log out
              </button>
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