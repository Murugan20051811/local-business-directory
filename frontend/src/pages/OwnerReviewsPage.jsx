import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import Pagination from "../components/Pagination";
import ReplyForm from "../components/ReplyForm";
import useApiData from "../hooks/useApiData";
import { fetchOwnerBusiness, fetchOwnerReviews } from "../services/ownerApi";
import { formatDate } from "../utils/dates";

export default function OwnerReviewsPage() {
  const { id: businessId } = useParams();
  const [page, setPage] = useState(1);
  const [version, setVersion] = useState(0);
  const [replyingTo, setReplyingTo] = useState(null);
  const business = useApiData(fetchOwnerBusiness, [businessId]);
  const reviewsResult = useApiData(fetchOwnerReviews, [businessId, page - 1], version);
  const reviews = reviewsResult.data?.content ?? [];

  if (business.loading || reviewsResult.loading) return <p role="status">Loading reviews...</p>;
  if (business.error) return <p className="message message-error" role="alert">{business.error}</p>;
  if (reviewsResult.error) return <p className="message message-error" role="alert">{reviewsResult.error}</p>;

  return (
    <section>
      <p><Link to="/owner/listings">Back to my listings</Link></p>
      <h2>Reviews for {business.data.name}</h2>
      {reviews.length === 0 && <p>No visible reviews yet.</p>}
      <ul className="plain-list">
        {reviews.map((review) => (
          <li className="review" key={review.id}>
            <p className="review-head">
              <strong>{review.userName}</strong>
              <span aria-label={`${review.rating} out of 5`}>
                {"★".repeat(review.rating)}{"☆".repeat(5 - review.rating)}
              </span>
              <small className="muted">{formatDate(review.createdAt)}</small>
            </p>
            {review.comment && <p>{review.comment}</p>}
            {review.ownerReply && (
              <blockquote className="owner-reply">
                <strong>Your reply</strong>
                <p>{review.ownerReply.text}</p>
              </blockquote>
            )}
            {replyingTo === review.id ? (
              <ReplyForm
                review={review}
                onSaved={() => {
                  setReplyingTo(null);
                  setVersion((current) => current + 1);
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
          </li>
        ))}
      </ul>
      {reviewsResult.data && (
        <Pagination
          page={page}
          totalPages={reviewsResult.data.totalPages}
          onChange={setPage}
        />
      )}
    </section>
  );
}
