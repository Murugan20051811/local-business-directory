import { useState } from "react";
import useAuth from "../hooks/useAuth";
import { createReport } from "../services/adminApi";
import { errorMessage } from "../utils/errors";

export default function ReportButton({ targetType, targetId }) {
  const { isLoggedIn } = useAuth();
  const [open, setOpen] = useState(false);
  const [reason, setReason] = useState("");
  const [error, setError] = useState("");
  const [submitted, setSubmitted] = useState(false);
  const [busy, setBusy] = useState(false);

  if (!isLoggedIn || submitted) {
    return submitted ? <span className="muted" role="status">Report submitted</span> : null;
  }

  async function submit(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      await createReport({ targetType, targetId, reason });
      setSubmitted(true);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  if (!open) {
    return <button className="button button-secondary" type="button" onClick={() => setOpen(true)}>Report</button>;
  }

  return (
    <form className="form report-form" onSubmit={submit}>
      <label className="field">
        <span>Reason for report</span>
        <textarea required maxLength={1000} value={reason} onChange={(event) => setReason(event.target.value)} />
      </label>
      {error && <p className="message message-error" role="alert">{error}</p>}
      <div className="form-actions">
        <button className="button" type="submit" disabled={busy}>Submit report</button>
        <button className="button button-secondary" type="button" onClick={() => setOpen(false)}>Cancel</button>
      </div>
    </form>
  );
}
