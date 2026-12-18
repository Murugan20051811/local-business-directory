import { useState } from "react";

function localDateTime(value) {
  if (!value) return "";
  const date = new Date(value);
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 16);
}

function initialValues(offer) {
  return {
    title: offer?.title ?? "",
    description: offer?.description ?? "",
    studentOnly: offer?.studentOnly ?? false,
    startDate: localDateTime(offer?.startDate),
    endDate: localDateTime(offer?.endDate),
  };
}

export default function OfferForm({ offer, busy, onSubmit, onCancel }) {
  const editing = Boolean(offer);
  const [values, setValues] = useState(() => initialValues(offer));
  const [error, setError] = useState("");

  function setField(field, value) {
    setValues((current) => ({ ...current, [field]: value }));
    setError("");
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    try {
      await onSubmit({
        title: values.title.trim(),
        description: values.description.trim() || null,
        studentOnly: values.studentOnly,
        startDate: new Date(values.startDate).toISOString(),
        endDate: new Date(values.endDate).toISOString(),
      });
    } catch (err) {
      setError(err.response?.data?.message ?? err.message ?? "Unable to save offer.");
    }
  }

  return (
    <form className="form offer-form" onSubmit={handleSubmit}>
      <h3>{editing ? "Edit offer" : "Create offer"}</h3>
      {error && <p className="message message-error" role="alert">{error}</p>}
      <div className="field">
        <label htmlFor="offer-title">Title</label>
        <input id="offer-title" required minLength={3} maxLength={100} value={values.title}
               onChange={(event) => setField("title", event.target.value)} />
      </div>
      <div className="field">
        <label htmlFor="offer-description">Description (optional)</label>
        <textarea id="offer-description" rows={3} maxLength={500} value={values.description}
                  onChange={(event) => setField("description", event.target.value)} />
      </div>
      <label className="checkbox">
        <input type="checkbox" checked={values.studentOnly}
               onChange={(event) => setField("studentOnly", event.target.checked)} />
        Student-only offer
      </label>
      <div className="field">
        <label htmlFor="offer-start-date">Starts</label>
        <input id="offer-start-date" type="datetime-local" required value={values.startDate}
               onChange={(event) => setField("startDate", event.target.value)} />
      </div>
      <div className="field">
        <label htmlFor="offer-end-date">Ends</label>
        <input id="offer-end-date" type="datetime-local" required value={values.endDate}
               onChange={(event) => setField("endDate", event.target.value)} />
      </div>
      <div className="form-actions">
        <button className="button" type="submit" disabled={busy}>
          {busy ? "Saving..." : editing ? "Save offer" : "Create offer"}
        </button>
        {onCancel && (
          <button className="button button-secondary" type="button" onClick={onCancel} disabled={busy}>
            Cancel
          </button>
        )}
      </div>
    </form>
  );
}
