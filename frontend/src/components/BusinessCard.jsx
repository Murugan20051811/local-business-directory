import { Link } from "react-router-dom";
import { prettyCategory, priceSymbols } from "../utils/price";

export default function BusinessCard({ business }) {
  const hasReviews = business.reviewCount > 0;

  return (
    <li className="card">
      <Link to={`/businesses/${business.id}`} className="card-link">
        <div className="card-image">
          {business.imageUrl
            ? <img src={business.imageUrl} alt={`Photo of ${business.name}`} loading="lazy" />
            : <span aria-hidden="true">{business.name.charAt(0).toUpperCase()}</span>}
        </div>
        <div className="card-body">
          <h2 className="card-title">{business.name}</h2>
          <p className="card-meta">
            {prettyCategory(business.categorySlug)} · {business.city}
            {priceSymbols(business.priceRange) && ` · ${priceSymbols(business.priceRange)}`}
          </p>
          <p className="card-rating">
            {hasReviews
              ? `★ ${business.averageRating.toFixed(1)} (${business.reviewCount})`
              : "No reviews yet"}
          </p>
          {business.studentDiscount && <span className="badge">Student discount</span>}
        </div>
      </Link>
    </li>
  );
}