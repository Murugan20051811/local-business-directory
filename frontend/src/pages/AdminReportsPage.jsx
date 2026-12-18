import { useState } from "react";
import useApiData from "../hooks/useApiData";
import { fetchAdminReports, setAdminReportStatus } from "../services/adminApi";
import { errorMessage } from "../utils/errors";

const STATUSES = ["OPEN", "RESOLVED", "DISMISSED"];

export default function AdminReportsPage() {
  const [status, setStatus] = useState("OPEN");
  const [version, setVersion] = useState(0);
  const [actionError, setActionError] = useState("");
  const { loading, error, data } = useApiData(fetchAdminReports, [status], version);
  const reports = data?.content ?? [];

  async function update(report, nextStatus) {
    setActionError("");
    try {
      await setAdminReportStatus(report.id, nextStatus);
      setVersion((value) => value + 1);
    } catch (err) {
      setActionError(errorMessage(err));
    }
  }

  return (
    <section>
      <h2>Reports</h2>
      <label className="field admin-status-filter">
        <span>Filter by status</span>
        <select value={status} onChange={(event) => setStatus(event.target.value)}>
          {STATUSES.map((value) => <option key={value} value={value}>{value}</option>)}
        </select>
      </label>
      {(error || actionError) && <p className="message message-error" role="alert">{actionError || error}</p>}
      {loading && <p role="status">Loading reports...</p>}
      {!loading && reports.length === 0 && <p>No reports in this queue.</p>}
      <ul className="plain-list">
        {reports.map((report) => (
          <li className="card admin-business" key={report.id}>
            <h3>{report.targetType} report</h3>
            <p>{report.reason}</p>
            <p className="muted">Target {report.targetId} · Reporter {report.reporterId}</p>
            {report.status === "OPEN" ? (
              <div className="form-actions">
                <button className="button" type="button" onClick={() => update(report, "RESOLVED")}>Resolve</button>
                <button className="button button-secondary" type="button"
                  onClick={() => update(report, "DISMISSED")}>Dismiss</button>
              </div>
            ) : (
              <button className="button button-secondary" type="button" onClick={() => update(report, "OPEN")}>
                Reopen
              </button>
            )}
          </li>
        ))}
      </ul>
    </section>
  );
}
