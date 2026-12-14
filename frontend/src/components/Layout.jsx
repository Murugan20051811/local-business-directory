import { Outlet } from "react-router-dom";
import Header from "./Header";
import Footer from "./Footer";

export default function Layout() {
  return (
    <div className="app">
      <a className="skip-link" href="#content">Skip to content</a>
      <Header />
      <main id="content" className="container" tabIndex={-1}>
        <Outlet />
      </main>
      <Footer />
    </div>
  );
}