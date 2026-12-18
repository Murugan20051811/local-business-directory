import { useState } from "react";
import { deleteReview } from "../services/reviewApi";
import { formatDate } from "../utils/dates";
import { errorMessage } from "../utils/errors";

export default function MyReview({ review, onEdit, onDeleted }) {
  const [confirming, setConfirming] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function handleDelete() {
    setError("");
    setBusy(true);
    try {
      await deleteReview(review.id);
      onDeleted();
    } catch (err) {
      setError(
        err.response?.status === 401
          ? "Your session has expired. Please log in again."
          : errorMessage(err)
      );
      setConfirming(false);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="review my-review">
      <p className="review-head">
        <strong>Your review</strong>
        <span aria-label={`${review.rating} out of 5`}>
          {"★".repeat(review.rating)}{"☆".repeat(5 - review.rating)}
        </span>
        <small className="muted">{formatDate(review.createdAt)}</small>
      </p>
      {review.comment && <p className="review-comment">{review.comment}</p>}
      {review.ownerReply && (
        <blockquote className="owner-reply">
          <strong>Reply from the owner</strong>
          <p>{review.ownerReply.text}</p>
        </blockquote>
      )}

      {error && <p className="message message-error" role="alert">{error}</p>}

      {confirming ? (
        <div className="form-actions" role="group" aria-label="Confirm delete">
          <span>Delete this review?</span>
          <button className="button button-danger" type="button" onClick={handleDelete} disabled={busy}>
            {busy ? "Deleting..." : "Yes, delete"}
          </button>
          <button
            className="button button-secondary"
            type="button"
            onClick={() => setConfirming(false)}
            disabled={busy}
          >
            Cancel
          </button>
        </div>
      ) : (
        <div className="form-actions">
          <button className="button button-secondary" type="button" onClick={onEdit}>Edit</button>
          <button className="button button-secondary" type="button" onClick={() => setConfirming(true)}>
            Delete
          </button>
        </div>
      )}
    </div>
  );
}
