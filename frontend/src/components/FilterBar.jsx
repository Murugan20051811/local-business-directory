import { useEffect, useState } from "react";
import { fetchCategories } from "../services/businessApi";

export default function FilterBar({ q, category, studentDiscount, onChange }) {
  const [categories, setCategories] = useState([]);

  useEffect(() => {
    fetchCategories().then(setCategories).catch(() => setCategories([]));
  }, []);

  function handleSubmit(event) {
    event.preventDefault();
    const value = new FormData(event.currentTarget).get("q");
    onChange({ q: String(value).trim() });
  }

  return (
    <form className="filter-bar" onSubmit={handleSubmit} role="search">
      <div className="field filter-keyword">
        <label htmlFor="q">Search</label>
        <input id="q" name="q" key={q} defaultValue={q} placeholder="Name, tag or keyword" maxLength={100} />
      </div>

      <div className="field">
        <label htmlFor="category">Category</label>
        <select id="category" value={category} onChange={(e) => onChange({ category: e.target.value })}>
          <option value="">All categories</option>
          {categories.map((c) => (
            <option key={c.slug} value={c.slug}>{c.name}</option>
          ))}
        </select>
      </div>

      <label className="checkbox">
        <input type="checkbox" checked={studentDiscount}
               onChange={(e) => onChange({ studentDiscount: e.target.checked })} />
        Student discount
      </label>

      <button className="button" type="submit">Search</button>
    </form>
  );
}
