import useApiData from "../hooks/useApiData";
import { fetchOwnerDashboard } from "../services/ownerApi";

const STATUSES = ["PENDING", "APPROVED", "REJECTED", "SUSPENDED"];

export default function OwnerDashboardPage() {
  const { loading, error, data } = useApiData(fetchOwnerDashboard, []);

  if (loading) return <p role="status">Loading dashboard...</p>;
  if (error) return <p className="message message-error" role="alert">{error}</p>;

  return (
    <section aria-label="Owner metrics">
      <h2>Overview</h2>
      <dl className="owner-metrics">
        <div><dt>Listings</dt><dd>{data.listingCount}</dd></div>
        <div><dt>Offers</dt><dd>{data.offerCount}</dd></div>
        <div><dt>Reviews</dt><dd>{data.reviewCount}</dd></div>
        <div><dt>Average rating</dt><dd>{data.averageRating.toFixed(1)} / 5</dd></div>
      </dl>
      <h3>Listings by status</h3>
      <ul className="owner-status-counts">
        {STATUSES.map((status) => (
          <li key={status}>
            <span className={`status-badge status-${status.toLowerCase()}`}>{status}</span>
            <strong>{data.listingsByStatus[status] ?? 0}</strong>
          </li>
        ))}
      </ul>
    </section>
  );
}
