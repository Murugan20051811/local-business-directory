import { Link } from "react-router-dom";
import useApiData from "../hooks/useApiData";
import { setOwnerBusinessActive, fetchOwnerListings } from "../services/ownerApi";
import { useState } from "react";
import { errorMessage } from "../utils/errors";

const STATUSES = new Set(["PENDING", "APPROVED", "REJECTED", "SUSPENDED"]);

export default function OwnerListingsPage() {
  const [version, setVersion] = useState(0);
  const [actionError, setActionError] = useState("");
  const [busyId, setBusyId] = useState(null);
  const { loading, error, data } = useApiData(fetchOwnerListings, [], version);
  const listings = data?.content ?? [];

  async function toggleActive(listing) {
    setActionError("");
    setBusyId(listing.id);
    try {
      await setOwnerBusinessActive(listing.id, !listing.active);
      setVersion((current) => current + 1);
    } catch (err) {
      setActionError(errorMessage(err));
    } finally {
      setBusyId(null);
    }
  }

  return (
    <section>
      <div className="owner-listings-heading">
        <h2>My listings</h2>
        <Link className="button" to="/owner/listings/new">Add business</Link>
      </div>
      {(error || actionError) && (
        <p className="message message-error" role="alert">{actionError || error}</p>
      )}
      {loading && <p role="status">Loading your listings...</p>}
      {!loading && listings.length === 0 && <p>You have no business listings yet.</p>}

      <ul className="plain-list owner-listings">
        {listings.map((listing) => {
          const status = STATUSES.has(listing.status) ? listing.status : "PENDING";
          return (
            <li className="owner-listing card" key={listing.id}>
              <div className="owner-listing-heading">
                <h3>{listing.name}</h3>
                <span className={`status-badge status-${status.toLowerCase()}`}>{status}</span>
              </div>
              {listing.rejectionReason && (
                <p className="message message-notice">
                  <strong>Reason:</strong> {listing.rejectionReason}
                </p>
              )}
              <p className="muted">
                {listing.reviewCount} reviews · {listing.averageRating.toFixed(1)} average rating
              </p>
              <div className="form-actions">
                <Link to={`/owner/listings/${listing.id}/edit`}>Edit</Link>
                <Link to={`/owner/listings/${listing.id}/offers`}>Offers</Link>
                <Link to={`/owner/listings/${listing.id}/reviews`}>Reviews</Link>
                <label className="owner-active-toggle">
                  <input
                    type="checkbox"
                    checked={listing.active}
                    disabled={busyId === listing.id || listing.status === "SUSPENDED"}
                    onChange={() => toggleActive(listing)}
                  />
                  {listing.status === "SUSPENDED" ? "Suspended by admin" : "Show listing publicly"}
                </label>
              </div>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
