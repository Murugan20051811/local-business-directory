import useApiData from "../hooks/useApiData";
import { fetchAdminStats } from "../services/adminApi";

export default function AdminDashboardPage() {
  const { loading, error, data } = useApiData(fetchAdminStats, []);

  if (loading) return <p role="status">Loading admin stats...</p>;
  if (error) return <p className="message message-error" role="alert">{error}</p>;

  return (
    <section>
      <h2>Overview</h2>
      <dl className="owner-metrics">
        <div><dt>Reviews</dt><dd>{data.reviewCount}</dd></div>
        <div><dt>Open reports</dt><dd>{data.openReportCount}</dd></div>
        {Object.entries(data.usersByRole).map(([role, count]) => (
          <div key={role}><dt>{role} users</dt><dd>{count}</dd></div>
        ))}
      </dl>
      <h3>Businesses by status</h3>
      <ul className="owner-status-counts">
        {Object.entries(data.businessesByStatus).map(([status, count]) => (
          <li key={status}>
            <span className={`status-badge status-${status.toLowerCase()}`}>{status}</span>
            <strong>{count}</strong>
          </li>
        ))}
      </ul>
    </section>
  );
}
