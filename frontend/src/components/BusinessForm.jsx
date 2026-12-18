import { useEffect, useMemo, useState } from "react";
import { fetchCategories } from "../services/businessApi";
import { businessPayload } from "../utils/businessForm";
import { errorMessage } from "../utils/errors";

const DAYS = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"];

function defaultHours(hours = []) {
  const byDay = new Map(hours.map((entry) => [entry.day, entry]));
  return DAYS.map((day) => {
    const entry = byDay.get(day);
    return {
      day,
      open: entry?.open ?? "",
      close: entry?.close ?? "",
      closed: entry?.closed ?? true,
    };
  });
}

function initialValues(business) {
  return {
    name: business?.name ?? "",
    description: business?.description ?? "",
    categorySlug: business?.categorySlug ?? "",
    tags: business?.tags?.join(", ") ?? "",
    street: business?.address?.street ?? "",
    city: business?.address?.city ?? "",
    state: business?.address?.state ?? "",
    postalCode: business?.address?.postalCode ?? "",
    latitude: business?.latitude ?? "",
    longitude: business?.longitude ?? "",
    phone: business?.phone ?? "",
    email: business?.email ?? "",
    website: business?.website ?? "",
    priceRange: business?.priceRange ?? 1,
    hours: defaultHours(business?.hours),
  };
}

function normalized(value) {
  return String(value ?? "").trim().replace(/\s+/g, " ").toLowerCase();
}

function hasCriticalChanges(values, business) {
  if (!business || business.status !== "APPROVED") return false;
  return normalized(values.name) !== normalized(business.name)
    || values.categorySlug !== business.categorySlug
    || normalized(values.street) !== normalized(business.address?.street)
    || normalized(values.city) !== normalized(business.address?.city)
    || normalized(values.postalCode) !== normalized(business.address?.postalCode)
    || Number(values.latitude) !== business.latitude
    || Number(values.longitude) !== business.longitude;
}

export default function BusinessForm({ business, busy = false, onSubmit }) {
  const [values, setValues] = useState(() => initialValues(business));
  const [categories, setCategories] = useState([]);
  const [categoryError, setCategoryError] = useState("");
  const [fieldErrors, setFieldErrors] = useState({});
  const [formError, setFormError] = useState("");
  const editing = Boolean(business);
  const criticalChanges = useMemo(() => hasCriticalChanges(values, business), [values, business]);

  useEffect(() => {
    let active = true;
    fetchCategories()
      .then((items) => {
        if (active) setCategories(items);
      })
      .catch(() => {
        if (active) setCategoryError("Unable to load categories. Please try again.");
      });
    return () => {
      active = false;
    };
  }, []);

  function setField(name, value) {
    setValues((current) => ({ ...current, [name]: value }));
    setFieldErrors((current) => {
      const next = { ...current };
      const target = name === "street" || name === "city" || name === "state" || name === "postalCode"
        ? `address.${name}`
        : name;
      Object.keys(next).forEach((key) => {
        if (key === target || key.startsWith(`${target}[`) || key.startsWith(`${target}.`)) delete next[key];
      });
      return next;
    });
  }

  function setHour(index, field, value) {
    setValues((current) => ({
      ...current,
      hours: current.hours.map((entry, entryIndex) =>
        entryIndex === index ? { ...entry, [field]: value } : entry
      ),
    }));
    setFieldErrors((current) => {
      const next = { ...current };
      delete next[`hours[${index}].${field}`];
      return next;
    });
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setFieldErrors({});
    setFormError("");
    try {
      await onSubmit(businessPayload(values));
    } catch (error) {
      const errors = error.response?.data?.fieldErrors;
      if (errors && Object.keys(errors).length > 0) setFieldErrors(errors);
      else setFormError(errorMessage(error));
    }
  }

  function errorFor(name) {
    const normalizedName = name.replace(/\[(\d+)\]/g, ".$1");
    const errors = Object.entries(fieldErrors)
      .filter(([key]) => key === name || key === normalizedName
        || key.startsWith(`${name}[`) || key.startsWith(`${name}.`))
      .map(([, message]) => message);
    return [...new Set(errors)].join(". ") || undefined;
  }

  return (
    <form className="form business-form" onSubmit={handleSubmit}>
      {formError && <p className="message message-error" role="alert">{formError}</p>}
      <div className="field">
        <label htmlFor="business-name">Business name</label>
        <input id="business-name" required maxLength={100} value={values.name}
               onChange={(event) => setField("name", event.target.value)} />
        {errorFor("name") && <small className="field-error" role="alert">{errorFor("name")}</small>}
      </div>

      <div className="field">
        <label htmlFor="business-description">Description</label>
        <textarea id="business-description" rows={3} maxLength={1000} value={values.description}
                  onChange={(event) => setField("description", event.target.value)} />
        {errorFor("description") && <small className="field-error" role="alert">{errorFor("description")}</small>}
      </div>

      <div className="field">
        <label htmlFor="business-category">Category</label>
        <select id="business-category" required value={values.categorySlug}
                onChange={(event) => setField("categorySlug", event.target.value)}>
          <option value="">Choose a category</option>
          {categories.map((category) => (
            <option key={category.slug} value={category.slug}>{category.name}</option>
          ))}
        </select>
        {categoryError && <small className="field-error" role="alert">{categoryError}</small>}
        {errorFor("categorySlug") && <small className="field-error" role="alert">{errorFor("categorySlug")}</small>}
      </div>

      <div className="field">
        <label htmlFor="business-tags">Tags (comma-separated, up to 10)</label>
        <input id="business-tags" value={values.tags} onChange={(event) => setField("tags", event.target.value)} />
        {errorFor("tags") && <small className="field-error" role="alert">{errorFor("tags")}</small>}
      </div>

      <fieldset className="business-fieldset">
        <legend>Address</legend>
        {[
          ["street", "Street", 150],
          ["city", "City", 80],
          ["state", "State", 80],
          ["postalCode", "Postal code", 12],
        ].map(([name, label, maxLength]) => (
          <div className="field" key={name}>
            <label htmlFor={`business-${name}`}>{label}</label>
            <input id={`business-${name}`} maxLength={maxLength} value={values[name]}
                   onChange={(event) => setField(name, event.target.value)} />
            {errorFor(`address.${name}`) && (
              <small className="field-error" role="alert">{errorFor(`address.${name}`)}</small>
            )}
          </div>
        ))}
      </fieldset>

      <fieldset className="business-fieldset">
        <legend>Location coordinates</legend>
        {[
          ["latitude", "Latitude", -90, 90],
          ["longitude", "Longitude", -180, 180],
        ].map(([name, label, min, max]) => (
          <div className="field" key={name}>
            <label htmlFor={`business-${name}`}>{label}</label>
            <input id={`business-${name}`} type="number" step="any" min={min} max={max} required
                   value={values[name]} onChange={(event) => setField(name, event.target.value)} />
            {errorFor(name) && <small className="field-error" role="alert">{errorFor(name)}</small>}
          </div>
        ))}
      </fieldset>

      <div className="field">
        <label htmlFor="business-phone">Phone</label>
        <input id="business-phone" type="tel" value={values.phone}
               onChange={(event) => setField("phone", event.target.value)} />
        {errorFor("phone") && <small className="field-error" role="alert">{errorFor("phone")}</small>}
      </div>

      <div className="field">
        <label htmlFor="business-email">Contact email</label>
        <input id="business-email" type="email" value={values.email}
               onChange={(event) => setField("email", event.target.value)} />
        {errorFor("email") && <small className="field-error" role="alert">{errorFor("email")}</small>}
      </div>

      <div className="field">
        <label htmlFor="business-website">Website</label>
        <input id="business-website" type="url" value={values.website}
               onChange={(event) => setField("website", event.target.value)} />
        {errorFor("website") && <small className="field-error" role="alert">{errorFor("website")}</small>}
      </div>

      <div className="field">
        <label htmlFor="business-price-range">Price range</label>
        <select id="business-price-range" value={values.priceRange}
                onChange={(event) => setField("priceRange", event.target.value)}>
          <option value={1}>Budget ($)</option>
          <option value={2}>Moderate ($$)</option>
          <option value={3}>Premium ($$$)</option>
        </select>
        {errorFor("priceRange") && <small className="field-error" role="alert">{errorFor("priceRange")}</small>}
      </div>

      <fieldset className="business-fieldset">
        <legend>Opening hours</legend>
        {values.hours.map((entry, index) => (
          <div className="business-hours-row" key={entry.day}>
            <strong>{entry.day}</strong>
            <label>
              <input type="checkbox" checked={entry.closed}
                     onChange={(event) => setHour(index, "closed", event.target.checked)} />
              Closed
            </label>
            {!entry.closed && (
              <>
                <label htmlFor={`hours-${index}-open`}>Opens</label>
                <input id={`hours-${index}-open`} type="time" value={entry.open}
                       onChange={(event) => setHour(index, "open", event.target.value)} />
                <label htmlFor={`hours-${index}-close`}>Closes</label>
                <input id={`hours-${index}-close`} type="time" value={entry.close}
                       onChange={(event) => setHour(index, "close", event.target.value)} />
              </>
            )}
            {errorFor(`hours[${index}].open`) && (
              <small className="field-error" role="alert">{errorFor(`hours[${index}].open`)}</small>
            )}
          </div>
        ))}
      </fieldset>
      {errorFor("hours") && <p className="field-error" role="alert">{errorFor("hours")}</p>}

      {criticalChanges && (
        <p className="message message-notice" role="status">
          Changing the name, category, address, or location will require admin re-approval.
        </p>
      )}
      <button className="button" type="submit" disabled={busy || Boolean(categoryError)}>
        {busy ? "Saving..." : editing ? "Save changes" : "Create listing"}
      </button>
    </form>
  );
}
