import { Outlet } from "react-router-dom";
import Header from "./Header";
import Footer from "./Footer";
import useServerWakeup from "../hooks/useServerWakeup";

export default function Layout() {
  const wakeup = useServerWakeup();

  return (
    <div className="app">
      <a className="skip-link" href="#content">Skip to content</a>
      <Header />
      {wakeup === "waking" && (
        <p role="status" style={{ background: "#fff4e5", padding: "0.5rem 1rem", margin: 0 }}>
          Waking up the server. This can take up to a minute the first time...
        </p>
      )}
      <main id="content" className="container" tabIndex={-1}>
        <Outlet />
      </main>
      <Footer />
    </div>
  );
}