import { useState } from "react";
import useAuth from "../hooks/useAuth";
import useApiData from "../hooks/useApiData";
import { fetchAdminUsers, setAdminUserEnabled } from "../services/adminApi";
import { errorMessage } from "../utils/errors";

export default function AdminUsersPage() {
  const { user: currentUser } = useAuth();
  const [version, setVersion] = useState(0);
  const [busyId, setBusyId] = useState(null);
  const [actionError, setActionError] = useState("");
  const { loading, error, data } = useApiData(fetchAdminUsers, [], version);
  const users = data?.content ?? [];

  async function toggle(user) {
    setActionError("");
    setBusyId(user.id);
    try {
      await setAdminUserEnabled(user.id, !user.enabled);
      setVersion((value) => value + 1);
    } catch (err) {
      setActionError(errorMessage(err));
    } finally {
      setBusyId(null);
    }
  }

  return (
    <section>
      <h2>Users</h2>
      {(error || actionError) && <p className="message message-error" role="alert">{actionError || error}</p>}
      {loading && <p role="status">Loading users...</p>}
      <ul className="plain-list">
        {users.map((user) => (
          <li className="card admin-business" key={user.id}>
            <h3>{user.name} <span className="muted">({user.role})</span></h3>
            <p>{user.email}</p>
            <p>Status: {user.enabled ? "Enabled" : "Disabled"}</p>
            <button type="button" className="button button-secondary"
              disabled={busyId === user.id || user.id === currentUser?.id}
              onClick={() => toggle(user)}>
              {user.enabled ? "Disable" : "Enable"}
            </button>
            {user.id === currentUser?.id && <span className="muted">You cannot disable your own account.</span>}
          </li>
        ))}
      </ul>
    </section>
  );
}
