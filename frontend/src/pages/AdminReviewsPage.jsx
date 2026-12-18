import { useState } from "react";
import useApiData from "../hooks/useApiData";
import { fetchAdminReviews, setAdminReviewHidden } from "../services/adminApi";
import { errorMessage } from "../utils/errors";

export default function AdminReviewsPage() {
  const [hidden, setHidden] = useState(false);
  const [version, setVersion] = useState(0);
  const [actionError, setActionError] = useState("");
  const { loading, error, data } = useApiData(fetchAdminReviews, [hidden], version);
  const reviews = data?.content ?? [];

  async function toggle(review) {
    setActionError("");
    try {
      await setAdminReviewHidden(review.id, !review.hidden);
      setVersion((value) => value + 1);
    } catch (err) {
      setActionError(errorMessage(err));
    }
  }

  return (
    <section>
      <h2>Review moderation</h2>
      <label className="checkbox">
        <input type="checkbox" checked={hidden} onChange={(event) => setHidden(event.target.checked)} />
        Show hidden reviews
      </label>
      {(error || actionError) && <p className="message message-error" role="alert">{actionError || error}</p>}
      {loading && <p role="status">Loading reviews...</p>}
      {!loading && reviews.length === 0 && <p>No reviews in this view.</p>}
      <ul className="plain-list">
        {reviews.map((review) => (
          <li className="review" key={review.id}>
            <p className="review-head">
              <strong>{review.userName}</strong>
              <span>{review.rating} / 5</span>
              <span className="muted">Business {review.businessId}</span>
              <span className="status-badge">{review.hidden ? "Hidden" : "Public"}</span>
            </p>
            {review.comment && <p>{review.comment}</p>}
            <button type="button" className="button button-secondary" onClick={() => toggle(review)}>
              {review.hidden ? "Unhide" : "Hide"}
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
