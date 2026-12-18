import { useState } from "react";
import useApiData from "../hooks/useApiData";
import { changeAdminBusinessStatus, fetchAdminBusinesses } from "../services/adminApi";
import { errorMessage } from "../utils/errors";

const STATUSES = ["PENDING", "APPROVED", "REJECTED", "SUSPENDED"];

export default function AdminBusinessesPage() {
  const [status, setStatus] = useState("PENDING");
  const [refreshKey, setRefreshKey] = useState(0);
  const [reasonFor, setReasonFor] = useState(null);
  const [reason, setReason] = useState("");
  const [busyId, setBusyId] = useState(null);
  const [actionError, setActionError] = useState("");
  const { loading, error, data } = useApiData(fetchAdminBusinesses, [status], refreshKey);
  const businesses = data?.content ?? [];

  async function updateStatus(business, nextStatus, explanation = "") {
    setActionError("");
    setBusyId(business.id);
    try {
      await changeAdminBusinessStatus(business.id, nextStatus, explanation);
      setReasonFor(null);
      setReason("");
      setRefreshKey((current) => current + 1);
    } catch (err) {
      setActionError(errorMessage(err));
    } finally {
      setBusyId(null);
    }
  }

  function beginReasonAction(business, nextStatus) {
    setReasonFor({ business, status: nextStatus });
    setReason("");
  }

  function submitReason(event) {
    event.preventDefault();
    if (!reason.trim()) {
      setActionError("A reason is required.");
      return;
    }
    updateStatus(reasonFor.business, reasonFor.status, reason.trim());
  }

  return (
    <section>
      <h2>Business approval queue</h2>
      <label className="field admin-status-filter">
        <span>Filter by status</span>
        <select value={status} onChange={(event) => setStatus(event.target.value)}>
          {STATUSES.map((value) => <option key={value} value={value}>{value}</option>)}
        </select>
      </label>
      {(error || actionError) && (
        <p className="message message-error" role="alert">{actionError || error}</p>
      )}
      {loading && <p role="status">Loading businesses...</p>}
      {!loading && businesses.length === 0 && <p>No businesses in this queue.</p>}
      <ul className="plain-list">
        {businesses.map((business) => (
          <li className="card admin-business" key={business.id}>
            <h3>{business.name}</h3>
            <p>{business.description}</p>
            <p className="muted">{business.categorySlug} · {business.address?.city}</p>
            {business.rejectionReason && <p><strong>Reason:</strong> {business.rejectionReason}</p>}
            <div className="form-actions">
              {business.status === "PENDING" && (
                <>
                  <button className="button" disabled={busyId === business.id}
                    onClick={() => updateStatus(business, "APPROVED")}>Approve</button>
                  <button className="button button-danger" disabled={busyId === business.id}
                    onClick={() => beginReasonAction(business, "REJECTED")}>Reject</button>
                </>
              )}
              {business.status === "APPROVED" && (
                <button className="button button-danger" disabled={busyId === business.id}
                  onClick={() => beginReasonAction(business, "SUSPENDED")}>Suspend</button>
              )}
              {business.status === "SUSPENDED" && (
                <button className="button" disabled={busyId === business.id}
                  onClick={() => updateStatus(business, "APPROVED")}>Restore</button>
              )}
            </div>
            {reasonFor?.business.id === business.id && (
              <form className="form admin-reason-form" onSubmit={submitReason}>
                <label className="field">
                  <span>{reasonFor.status === "REJECTED" ? "Rejection reason" : "Suspension reason"}</span>
                  <textarea value={reason} onChange={(event) => setReason(event.target.value)} required />
                </label>
                <div className="form-actions">
                  <button className="button button-danger" type="submit" disabled={busyId === business.id}>
                    Confirm {reasonFor.status === "REJECTED" ? "rejection" : "suspension"}
                  </button>
                  <button className="button button-secondary" type="button" onClick={() => setReasonFor(null)}>
                    Cancel
                  </button>
                </div>
              </form>
            )}
          </li>
        ))}
      </ul>
    </section>
  );
}
