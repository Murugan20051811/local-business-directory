import { useState } from "react";
import StarRatingInput from "./StarRatingInput";
import { createReview, updateReview } from "../services/reviewApi";
import { errorMessage } from "../utils/errors";

const MAX_COMMENT = 1000;

export default function ReviewForm({ businessId, review, onSaved, onCancel }) {
  const editing = Boolean(review);
  const [rating, setRating] = useState(review?.rating ?? 0);
  const [comment, setComment] = useState(review?.comment ?? "");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    if (rating < 1) {
      setError("Please choose a rating from 1 to 5.");
      return;
    }

    setError("");
    setBusy(true);
    try {
      const trimmedComment = comment.trim();
      const payload = trimmedComment ? { rating, comment: trimmedComment } : { rating };
      const saved = editing
        ? await updateReview(review.id, payload)
        : await createReview(businessId, payload);
      onSaved(saved);
    } catch (err) {
      setError(
        err.response?.status === 401
          ? "Your session has expired. Please log in again."
          : errorMessage(err)
      );
    } finally {
      setBusy(false);
    }
  }

  return (
    <form className="form review-form" onSubmit={handleSubmit}>
      <h3>{editing ? "Edit your review" : "Write a review"}</h3>
      {error && <p className="message message-error" role="alert">{error}</p>}

      <StarRatingInput value={rating} onChange={(value) => {
        setRating(value);
        setError("");
      }} />

      <div className="field">
        <label htmlFor="review-comment">Comment (optional)</label>
        <textarea
          id="review-comment"
          rows={4}
          maxLength={MAX_COMMENT}
          value={comment}
          onChange={(event) => {
            setComment(event.target.value);
            setError("");
          }}
        />
        <small className="muted">{comment.length} / {MAX_COMMENT}</small>
      </div>

      <div className="form-actions">
        <button className="button" type="submit" disabled={busy}>
          {busy ? "Saving..." : editing ? "Save changes" : "Post review"}
        </button>
        {editing && (
          <button className="button button-secondary" type="button" onClick={onCancel} disabled={busy}>
            Cancel
          </button>
        )}
      </div>
    </form>
  );
}
