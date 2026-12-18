import { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import BusinessForm from "../components/BusinessForm";
import ImageUploader from "../components/ImageUploader";
import useApiData from "../hooks/useApiData";
import { createOwnerBusiness, fetchOwnerBusiness, updateOwnerBusiness } from "../services/ownerApi";

function fetchExistingBusiness(id, signal) {
  return id ? fetchOwnerBusiness(id, signal) : Promise.resolve(null);
}

export default function OwnerBusinessFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const editing = Boolean(id);
  const [imageVersion, setImageVersion] = useState(0);
  const existing = useApiData(fetchExistingBusiness, [id ?? null], imageVersion);
  const [busy, setBusy] = useState(false);

  if (editing && existing.loading) return <p role="status">Loading listing...</p>;
  if (editing && existing.error) {
    return <p className="message message-error" role="alert">{existing.error}</p>;
  }

  async function handleSubmit(payload) {
    setBusy(true);
    try {
      if (editing) await updateOwnerBusiness(id, payload);
      else await createOwnerBusiness(payload);
      navigate("/owner/listings");
    } finally {
      setBusy(false);
    }
  }

  return (
    <section>
      <p><Link to="/owner/listings">Back to my listings</Link></p>
      <h2>{editing ? "Edit business" : "Add a business"}</h2>
      <BusinessForm business={existing.data} busy={busy} onSubmit={handleSubmit} />
      {editing && existing.data && (
        <ImageUploader businessId={id} businessName={existing.data.name}
          images={existing.data.images} onChanged={() => setImageVersion((version) => version + 1)} />
      )}
    </section>
  );
}
