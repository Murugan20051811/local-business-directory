export default function StarRatingInput({ value, onChange }) {
  return (
    <div className="field">
      <span>Rating</span>
      <div className="rating-stars" role="group" aria-label="Rating from 1 to 5 stars">
        {[1, 2, 3, 4, 5].map((rating) => (
          <button
            key={rating}
            className={`rating-star${rating <= value ? " rating-star-selected" : ""}`}
            type="button"
            aria-label={`${rating} ${rating === 1 ? "star" : "stars"}`}
            aria-pressed={rating === value}
            onClick={() => onChange(rating)}
          >
            ★
          </button>
        ))}
      </div>
      <small className="muted">{value ? `${value} out of 5` : "Choose 1 to 5 stars"}</small>
    </div>
  );
}
