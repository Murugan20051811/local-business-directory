import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import OfferList from "../components/OfferList";
import ReviewSection from "../components/ReviewSection";
import useApiData from "../hooks/useApiData";
import { fetchBusiness, fetchOffers } from "../services/businessApi";
import { dayLabel, hoursText, sortedHours } from "../utils/hours";
import { prettyCategory, priceSymbols } from "../utils/price";
import ReportButton from "../components/ReportButton";

function isWebLink(value) {
  return typeof value === "string" && /^https?:\/\//i.test(value);
}

export default function BusinessPage() {
  const { id } = useParams();
  const [reviewVersion, setReviewVersion] = useState(0);
  const business = useApiData(fetchBusiness, [id], reviewVersion);
  const offers = useApiData(fetchOffers, [id]);

  if (business.loading) return <p role="status">Loading...</p>;

  if (business.status === 404) {
    return (
      <section>
        <h1>Business not found</h1>
        <p>It may have been removed. <Link to="/">Back to the list</Link>.</p>
      </section>
    );
  }

  if (business.error) {
    return <p className="message message-error" role="alert">{business.error}</p>;
  }

  const b = business.data;
  const address = b.address ?? {};
  const addressLine = [address.street, address.city, address.state, address.postalCode].filter(Boolean).join(", ");
  const hasReviews = b.reviewCount > 0;

  return (
    <article className="detail">
      <p><Link to="/">&larr; All businesses</Link></p>

      <h1>{b.name}</h1>
      <ReportButton targetType="BUSINESS" targetId={b.id ?? id} />
      <p className="muted">
        {prettyCategory(b.categorySlug)}
        {priceSymbols(b.priceRange) && ` · ${priceSymbols(b.priceRange)}`}
        {" · "}
        {hasReviews ? `★ ${b.averageRating.toFixed(1)} (${b.reviewCount} reviews)` : "No reviews yet"}
      </p>
      {b.studentDiscount && <span className="badge">Student discount</span>}

      {b.description && <p>{b.description}</p>}
      {b.imageUrls?.length > 0 && (
        <ul className="image-gallery" aria-label={`${b.name} photos`}>
          {b.imageUrls.map((url) => (
            <li key={url}><img src={url} alt={`Photo of ${b.name}`} loading="lazy" /></li>
          ))}
        </ul>
      )}

      {b.tags?.length > 0 && (
        <ul className="tags" aria-label="Tags">
          {b.tags.map((tag) => <li key={tag}>{tag}</li>)}
        </ul>
      )}

      <div className="detail-grid">
        <section>
          <h2>Contact</h2>
          {addressLine && <p>{addressLine}</p>}
          {b.phone && <p>Phone: {b.phone}</p>}
          {isWebLink(b.website) && (
            <p><a href={b.website} target="_blank" rel="noopener noreferrer">Website</a></p>
          )}
        </section>

        <section>
          <h2>Opening hours</h2>
          {b.hours?.length > 0 ? (
            <dl className="hours">
              {sortedHours(b.hours).map((entry) => (
                <div key={entry.day} className="hours-row">
                  <dt>{dayLabel(entry.day)}</dt>
                  <dd>{hoursText(entry)}</dd>
                </div>
              ))}
            </dl>
          ) : (
            <p className="muted">Hours not listed.</p>
          )}
        </section>
      </div>

      <section>
        <h2>Offers</h2>
        {offers.loading && <p role="status">Loading offers...</p>}
        {offers.error && <p className="message message-error" role="alert">{offers.error}</p>}
        {offers.data && <OfferList offers={offers.data} />}
      </section>

      <section>
        <h2>Reviews</h2>
        <ReviewSection
          key={id}
          businessId={id}
          onChanged={() => setReviewVersion((version) => version + 1)}
        />
      </section>
    </article>
  );
}