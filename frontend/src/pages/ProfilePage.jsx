import { useEffect, useState } from "react";
import { Navigate } from "react-router-dom";
import useAuth from "../hooks/useAuth";
import { fetchProfile, updateProfile } from "../services/profileApi";
import { errorMessage } from "../utils/errors";

const MAX_NAME_LENGTH = 80;

export default function ProfilePage() {
  const { isLoggedIn, updateUser } = useAuth();
  const [profile, setProfile] = useState(null);
  const [name, setName] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (!isLoggedIn) return undefined;
    const controller = new AbortController();
    fetchProfile(controller.signal)
      .then((data) => {
        setProfile(data);
        setName(data.name);
      })
      .catch((err) => {
        if (err.code !== "ERR_CANCELED") setError(errorMessage(err));
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [isLoggedIn]);

  if (!isLoggedIn) return <Navigate to="/login" replace />;
  if (loading) return <p role="status">Loading profile...</p>;
  if (!profile) {
    return (
      <section>
        <h1>Your profile</h1>
        <p className="message message-error" role="alert">{error}</p>
      </section>
    );
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setMessage("");
    setBusy(true);
    try {
      const updated = await updateProfile({ name: name.trim() });
      setProfile(updated);
      setName(updated.name);
      updateUser(updated);
      setMessage("Profile updated.");
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="form-page">
      <h1>Your profile</h1>
      {error && <p className="message message-error" role="alert">{error}</p>}
      {message && <p className="message message-notice" role="status">{message}</p>}
      <form className="form" onSubmit={handleSubmit}>
        <div className="field">
          <label htmlFor="profile-name">Name</label>
          <input
            id="profile-name"
            autoComplete="name"
            maxLength={MAX_NAME_LENGTH}
            required
            value={name}
            onChange={(event) => {
              setName(event.target.value);
              setError("");
              setMessage("");
            }}
          />
        </div>
        <dl className="profile-details">
          <div>
            <dt>Email</dt>
            <dd>{profile.email}</dd>
          </div>
          <div>
            <dt>Role</dt>
            <dd>{profile.role}</dd>
          </div>
        </dl>
        <button className="button" type="submit" disabled={busy}>
          {busy ? "Saving..." : "Save profile"}
        </button>
      </form>
    </section>
  );
}
