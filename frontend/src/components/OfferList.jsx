import { formatDate } from "../utils/dates";

function stateLabel(offer) {
  if (offer.state === "LIVE") return `Live now, until ${formatDate(offer.endDate)}`;
  if (offer.state === "UPCOMING") return `Starts ${formatDate(offer.startDate)}`;
  return `Ended ${formatDate(offer.endDate)}`;
}

export default function OfferList({ offers }) {
  if (offers.length === 0) {
    return <p className="muted">No offers right now.</p>;
  }

  return (
    <ul className="plain-list">
      {offers.map((offer) => (
        <li key={offer.id} className={`offer offer-${offer.state.toLowerCase()}`}>
          <strong>{offer.title}</strong>
          {offer.studentOnly && <span className="badge">Students</span>}
          {offer.description && <p>{offer.description}</p>}
          <small className="muted">{stateLabel(offer)}</small>
        </li>
      ))}
    </ul>
  );
}