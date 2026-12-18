import { useState } from "react";
import Pagination from "./Pagination";
import ReplyForm from "./ReplyForm";
import useApiData from "../hooks/useApiData";
import { fetchReviews } from "../services/businessApi";
import { formatDate } from "../utils/dates";
import ReportButton from "./ReportButton";

export default function ReviewList({ businessId, canReply = false, onReplied }) {
  const [page, setPage] = useState(1);
  const [replyingTo, setReplyingTo] = useState(null);
  const { loading, error, data } = useApiData(fetchReviews, [businessId, page - 1]);
  const reviews = data?.content ?? [];

  return (
    <div>
      {error && <p className="message message-error" role="alert">{error}</p>}
      {loading && <p role="status">Loading reviews...</p>}
      {!loading && !error && reviews.length === 0 && <p className="muted">No reviews yet.</p>}

      <ul className="plain-list">
        {reviews.map((review) => (
          <li key={review.id} className="review">
            <p className="review-head">
              <strong>{review.userName}</strong>
              <span aria-label={`${review.rating} out of 5`}>{"★".repeat(review.rating)}{"☆".repeat(5 - review.rating)}</span>
              <small className="muted">{formatDate(review.createdAt)}</small>
            </p>
            {review.comment && <p>{review.comment}</p>}
            <ReportButton targetType="REVIEW" targetId={review.id} />
            {review.ownerReply && (
              <blockquote className="owner-reply">
                <strong>Reply from the owner</strong>
                <p>{review.ownerReply.text}</p>
              </blockquote>
            )}
            {canReply && (
              <div className="review-reply-actions">
                {replyingTo === review.id ? (
                  <ReplyForm
                    review={review}
                    onSaved={() => {
                      setReplyingTo(null);
                      onReplied?.();
                    }}
                    onCancel={() => setReplyingTo(null)}
                  />
                ) : (
                  <button
                    className="button button-secondary"
                    type="button"
                    onClick={() => setReplyingTo(review.id)}
                  >
                    {review.ownerReply ? "Edit reply" : "Reply"}
                  </button>
                )}
              </div>
            )}
          </li>
        ))}
      </ul>

      {data && <Pagination page={page} totalPages={data.totalPages} onChange={setPage} />}
    </div>
  );
}