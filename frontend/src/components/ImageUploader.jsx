import { useRef, useState } from "react";
import { deleteOwnerBusinessImage, uploadOwnerBusinessImage } from "../services/ownerApi";
import { errorMessage } from "../utils/errors";

const IMAGE_LIMIT = 8;

export default function ImageUploader({ businessId, businessName, images = [], onChanged }) {
  const [file, setFile] = useState(null);
  const inputRef = useRef(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function upload(event) {
    event.preventDefault();
    if (!file) return;
    setBusy(true);
    setError("");
    try {
      await uploadOwnerBusinessImage(businessId, file);
      setFile(null);
      inputRef.current.value = "";
      onChanged();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  async function remove(image) {
    setBusy(true);
    setError("");
    try {
      await deleteOwnerBusinessImage(businessId, image.publicId);
      onChanged();
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="image-uploader" aria-label="Business images">
      <h3>Business images ({images.length}/{IMAGE_LIMIT})</h3>
      {error && <p className="message message-error" role="alert">{error}</p>}
      {images.length > 0 && (
        <ul className="image-gallery">
          {images.map((image) => (
            <li key={image.publicId}>
              <img src={image.url} alt={`Photo of ${businessName}`} />
              <button type="button" className="button button-danger" disabled={busy}
                onClick={() => remove(image)}>Remove image</button>
            </li>
          ))}
        </ul>
      )}
      {images.length < IMAGE_LIMIT && (
        <form className="form" onSubmit={upload}>
          <label className="field">
            <span>Add an image (JPEG, PNG, or WebP; max 5 MB)</span>
            <input ref={inputRef} type="file" accept="image/jpeg,image/png,image/webp"
              onChange={(event) => setFile(event.target.files?.[0] ?? null)} />
          </label>
          <button type="submit" className="button" disabled={busy || !file}>
            {busy ? "Uploading..." : "Upload image"}
          </button>
        </form>
      )}
    </section>
  );
}
