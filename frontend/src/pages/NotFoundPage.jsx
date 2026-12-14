import { Link } from "react-router-dom";

export default function NotFoundPage() {
  return (
    <section>
      <h1>Page not found</h1>
      <p>That address does not exist. <Link to="/">Go to the home page</Link>.</p>
    </section>
  );
}