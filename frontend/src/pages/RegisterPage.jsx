import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import useAuth from "../hooks/useAuth";
import { register } from "../services/authApi";
import { errorMessage } from "../utils/errors";

export default function RegisterPage() {
  const { signIn } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", password: "", role: "USER" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  function update(field) {
    return (event) => setForm((current) => ({ ...current, [field]: event.target.value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      const email = form.email.trim();
      await register({ name: form.name.trim(), email, password: form.password, role: form.role });
      await signIn(email, form.password);
      navigate("/");
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="form-page">
      <h1>Create an account</h1>
      {error && <p className="message message-error" role="alert">{error}</p>}
      <form className="form" onSubmit={handleSubmit}>
        <div className="field">
          <label htmlFor="name">Name</label>
          <input id="name" autoComplete="name" required value={form.name} onChange={update("name")} />
        </div>
        <div className="field">
          <label htmlFor="email">Email</label>
          <input id="email" type="email" autoComplete="email" required
                 value={form.email} onChange={update("email")} />
        </div>
        <div className="field">
          <label htmlFor="password">Password</label>
          <input id="password" type="password" autoComplete="new-password" required
                 value={form.password} onChange={update("password")} />
        </div>
        <div className="field">
          <label htmlFor="role">I want to</label>
          <select id="role" value={form.role} onChange={update("role")}>
            <option value="USER">Find and review businesses</option>
            <option value="OWNER">List my own business</option>
          </select>
        </div>
        <button className="button" type="submit" disabled={busy}>
          {busy ? "Creating account..." : "Register"}
        </button>
      </form>
      <p>Already registered? <Link to="/login">Log in</Link></p>
    </section>
  );
}