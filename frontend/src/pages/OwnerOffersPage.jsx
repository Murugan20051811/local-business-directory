import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import OfferForm from "../components/OfferForm";
import useApiData from "../hooks/useApiData";
import {
  createOwnerOffer,
  deleteOwnerOffer,
  fetchOwnerBusiness,
  fetchOwnerOffers,
  setOwnerOfferActive,
  updateOwnerOffer,
} from "../services/ownerApi";
import { errorMessage } from "../utils/errors";

const OFFER_LIMIT = 20;

export default function OwnerOffersPage() {
  const { id: businessId } = useParams();
  const [version, setVersion] = useState(0);
  const [editingId, setEditingId] = useState(null);
  const [creating, setCreating] = useState(false);
  const [busy, setBusy] = useState(false);
  const [actionError, setActionError] = useState("");
  const [deletingId, setDeletingId] = useState(null);
  const business = useApiData(fetchOwnerBusiness, [businessId]);
  const offersResult = useApiData(fetchOwnerOffers, [businessId], version);
  const offers = offersResult.data ?? [];
  const atLimit = offers.length >= OFFER_LIMIT;

  async function saveOffer(payload, offerId) {
    setBusy(true);
    setActionError("");
    try {
      if (offerId) await updateOwnerOffer(offerId, payload);
      else await createOwnerOffer(businessId, payload);
      setCreating(false);
      setEditingId(null);
      setVersion((current) => current + 1);
    } finally {
      setBusy(false);
    }
  }

  async function toggleActive(offer) {
    setActionError("");
    setBusy(true);
    try {
      await setOwnerOfferActive(offer.id, !offer.active);
      setVersion((current) => current + 1);
    } catch (err) {
      setActionError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function deleteOffer(offerId) {
    setActionError("");
    setBusy(true);
    try {
      await deleteOwnerOffer(offerId);
      setDeletingId(null);
      setVersion((current) => current + 1);
    } catch (err) {
      setActionError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  if (business.loading || offersResult.loading) return <p role="status">Loading offers...</p>;
  if (business.error) return <p className="message message-error" role="alert">{business.error}</p>;
  if (offersResult.error) return <p className="message message-error" role="alert">{offersResult.error}</p>;

  return (
    <section>
      <p><Link to="/owner/listings">Back to my listings</Link></p>
      <h2>Offers for {business.data.name}</h2>
      {actionError && <p className="message message-error" role="alert">{actionError}</p>}
      {atLimit && (
        <p className="message message-notice" role="status">
          This business has reached the limit of 20 offers.
        </p>
      )}
      {!creating && !atLimit && (
        <button className="button" type="button" onClick={() => setCreating(true)}>Add offer</button>
      )}
      {creating && (
        <OfferForm
          busy={busy}
          onSubmit={(payload) => saveOffer(payload)}
          onCancel={() => setCreating(false)}
        />
      )}
      {!creating && offers.length === 0 && <p>No offers yet.</p>}
      <ul className="plain-list owner-offers">
        {offers.map((offer) => (
          <li className="offer" key={offer.id}>
            {editingId === offer.id ? (
              <OfferForm
                offer={offer}
                busy={busy}
                onSubmit={(payload) => saveOffer(payload, offer.id)}
                onCancel={() => setEditingId(null)}
              />
            ) : (
              <>
                <h3>{offer.title}</h3>
                {offer.description && <p>{offer.description}</p>}
                <p className="muted">
                  {offer.state} · {offer.studentOnly ? "Student-only · " : ""}
                  {new Date(offer.startDate).toLocaleString()} – {new Date(offer.endDate).toLocaleString()}
                </p>
                <div className="form-actions">
                  <button className="button button-secondary" type="button"
                          onClick={() => setEditingId(offer.id)} disabled={busy}>
                    Edit
                  </button>
                  <label className="owner-active-toggle">
                    <input type="checkbox" checked={offer.active} disabled={busy}
                           onChange={() => toggleActive(offer)} />
                    Active
                  </label>
                  {deletingId === offer.id ? (
                    <>
                      <span>Delete this offer?</span>
                      <button className="button button-danger" type="button"
                              onClick={() => deleteOffer(offer.id)} disabled={busy}>
                        Confirm delete
                      </button>
                      <button className="button button-secondary" type="button"
                              onClick={() => setDeletingId(null)} disabled={busy}>
                        Cancel
                      </button>
                    </>
                  ) : (
                    <button className="button button-secondary" type="button"
                            onClick={() => setDeletingId(offer.id)} disabled={busy}>
                      Delete
                    </button>
                  )}
                </div>
              </>
            )}
          </li>
        ))}
      </ul>
    </section>
  );
}
