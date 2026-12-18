import { useState } from "react";
import useApiData from "../hooks/useApiData";
import { fetchAdminCategories, saveAdminCategory, setAdminCategoryActive } from "../services/adminApi";
import { errorMessage } from "../utils/errors";

const EMPTY = { name: "", slug: "", description: "" };

export default function AdminCategoriesPage() {
  const [version, setVersion] = useState(0);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [errorMessageText, setErrorMessageText] = useState("");
  const { loading, error, data } = useApiData(fetchAdminCategories, [], version);

  function startEdit(category = null) {
    setEditing(category);
    setForm(category ? {
      name: category.name,
      slug: category.slug,
      description: category.description ?? "",
    } : EMPTY);
    setErrorMessageText("");
  }

  async function submit(event) {
    event.preventDefault();
    setErrorMessageText("");
    try {
      await saveAdminCategory(editing?.id, form);
      startEdit();
      setVersion((value) => value + 1);
    } catch (err) {
      setErrorMessageText(errorMessage(err));
    }
  }

  async function toggle(category) {
    setErrorMessageText("");
    try {
      await setAdminCategoryActive(category.id, !category.active);
      setVersion((value) => value + 1);
    } catch (err) {
      setErrorMessageText(errorMessage(err));
    }
  }

  return (
    <section>
      <h2>Categories</h2>
      {(error || errorMessageText) && (
        <p className="message message-error" role="alert">{errorMessageText || error}</p>
      )}
      <form className="form admin-category-form" onSubmit={submit}>
        <h3>{editing ? "Edit category" : "Add category"}</h3>
        <label className="field"><span>Name</span>
          <input required maxLength={60} value={form.name}
            onChange={(event) => setForm({ ...form, name: event.target.value })} /></label>
        <label className="field"><span>Slug</span>
          <input required maxLength={60} pattern="[a-z0-9]+(-[a-z0-9]+)*" value={form.slug}
            onChange={(event) => setForm({ ...form, slug: event.target.value })} /></label>
        <label className="field"><span>Description</span>
          <textarea maxLength={200} value={form.description}
            onChange={(event) => setForm({ ...form, description: event.target.value })} /></label>
        <div className="form-actions">
          <button className="button" type="submit">{editing ? "Save category" : "Add category"}</button>
          {editing && <button className="button button-secondary" type="button" onClick={() => startEdit()}>
            Cancel
          </button>}
        </div>
      </form>
      {loading && <p role="status">Loading categories...</p>}
      <ul className="plain-list">
        {(data ?? []).map((category) => (
          <li className="card admin-business" key={category.id}>
            <h3>{category.name}</h3>
            <p>{category.slug} · {category.active ? "Active" : "Inactive"}</p>
            <div className="form-actions">
              <button className="button button-secondary" type="button" onClick={() => startEdit(category)}>Edit</button>
              <button className="button button-secondary" type="button" onClick={() => toggle(category)}>
                {category.active ? "Deactivate" : "Activate"}
              </button>
            </div>
          </li>
        ))}
      </ul>
    </section>
  );
}
