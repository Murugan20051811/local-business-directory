import { useSearchParams } from "react-router-dom";
import BusinessCard from "../components/BusinessCard";
import FilterBar from "../components/FilterBar";
import Pagination from "../components/Pagination";
import useBusinessSearch from "../hooks/useBusinessSearch";

const PAGE_SIZE = 12;

export default function HomePage() {
  const [searchParams, setSearchParams] = useSearchParams();

  const q = searchParams.get("q") ?? "";
  const category = searchParams.get("category") ?? "";
  const studentDiscount = searchParams.get("studentDiscount") === "true";
  const page = Math.max(1, Number(searchParams.get("page")) || 1);

  const { loading, error, data } = useBusinessSearch({
    q: q || undefined,
    category: category || undefined,
    studentDiscount: studentDiscount || undefined,
    page: page - 1,
    size: PAGE_SIZE,
  });

  function update(patch) {
    const next = new URLSearchParams(searchParams);
    Object.entries(patch).forEach(([name, value]) => {
      if (value === "" || value === false || value == null) next.delete(name);
      else next.set(name, String(value));
    });
    if (!("page" in patch)) next.delete("page");
    setSearchParams(next);
  }

  const items = data?.content ?? [];

  return (
    <section>
      <h1>Find local businesses</h1>
      <FilterBar q={q} category={category} studentDiscount={studentDiscount} onChange={update} />

      {error && <p className="message message-error" role="alert">{error}</p>}
      {loading && <p role="status">Loading...</p>}
      {!loading && !error && items.length === 0 && (
        <p>No businesses match these filters. Try removing one.</p>
      )}

      {items.length > 0 && (
        <>
          <p className="muted">{data.totalElements} result{data.totalElements === 1 ? "" : "s"}</p>
          <ul className="card-grid">
            {items.map((business) => (
              <BusinessCard key={business.id} business={business} />
            ))}
          </ul>
          <Pagination page={page} totalPages={data.totalPages} onChange={(p) => update({ page: p })} />
        </>
      )}
    </section>
  );
}