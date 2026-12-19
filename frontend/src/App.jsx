import { useEffect, useState } from 'react';

const CATEGORIES = ['', 'TOOLS', 'OFFICE', 'ELECTRONICS'];
const PAGE_SIZES = [5, 10, 20];

const priceFormatter = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
});

export default function App() {
  const [query, setQuery] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(5);

  const [items, setItems] = useState([]);
  const [total, setTotal] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  // Debounce: wait ~300 ms after the last keystroke before searching,
  // so we do not send a request for every character typed.
  useEffect(() => {
    const timer = setTimeout(() => setDebouncedQuery(query), 300);
    return () => clearTimeout(timer);
  }, [query]);

  // Fetch one page from the server. Pagination is done by the API -
  // the client never downloads everything and filters locally.
  useEffect(() => {
    const controller = new AbortController();

    async function load() {
      setLoading(true);
      setError('');
      const params = new URLSearchParams({
        q: debouncedQuery,
        category,
        page: String(page),
        size: String(size),
      });
      try {
        const response = await fetch(`/api/products/search?${params}`, {
          signal: controller.signal,
        });
        const body = await response.json().catch(() => ({}));
        if (!response.ok) {
          throw new Error(body.error || `Request failed (${response.status})`);
        }
        setItems(body.items);
        setTotal(body.total);
        setTotalPages(body.totalPages);
      } catch (err) {
        // An aborted request is not an error: it just means a newer
        // search replaced this one, so its (stale) result is ignored.
        if (err.name !== 'AbortError') {
          setError(err.message || 'Something went wrong. Is the backend running?');
          setItems([]);
          setTotal(0);
          setTotalPages(0);
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    load();
    // Cancel the in-flight request when inputs change or on unmount,
    // so a slow earlier response can never overwrite a newer one.
    return () => controller.abort();
  }, [debouncedQuery, category, page, size]);

  // Any change to what we are searching for goes back to the first page.
  function handleQueryChange(event) {
    setQuery(event.target.value);
    setPage(0);
  }

  function handleCategoryChange(event) {
    setCategory(event.target.value);
    setPage(0);
  }

  function handleSizeChange(event) {
    setSize(Number(event.target.value));
    setPage(0);
  }

  return (
    <main className="page">
      <h1>Product Search</h1>

      <div className="controls">
        <div className="field">
          <label htmlFor="search-input">Search by name</label>
          <input
            id="search-input"
            type="search"
            value={query}
            onChange={handleQueryChange}
            placeholder="Start typing, e.g. alpha"
          />
        </div>

        <div className="field">
          <label htmlFor="category-select">Category</label>
          <select id="category-select" value={category} onChange={handleCategoryChange}>
            {CATEGORIES.map((value) => (
              <option key={value || 'all'} value={value}>
                {value === '' ? 'All categories' : value}
              </option>
            ))}
          </select>
        </div>

        <div className="field">
          <label htmlFor="size-select">Per page</label>
          <select id="size-select" value={size} onChange={handleSizeChange}>
            {PAGE_SIZES.map((value) => (
              <option key={value} value={value}>
                {value}
              </option>
            ))}
          </select>
        </div>
      </div>

      <p className="total" aria-live="polite">
        {loading ? 'Searching…' : `${total} product${total === 1 ? '' : 's'} found`}
      </p>

      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}

      {!loading && !error && items.length === 0 && (
        <p className="empty">No products match your search.</p>
      )}

      {items.length > 0 && (
        <ul className="results">
          {items.map((item) => (
            <li key={item.id} className="result">
              <span className="result-name">{item.name}</span>
              <span className="result-category">{item.category}</span>
              <span className="result-price">
                {priceFormatter.format(item.priceCents / 100)}
              </span>
            </li>
          ))}
        </ul>
      )}

      <nav className="pagination" aria-label="Search results pages">
        <button
          type="button"
          onClick={() => setPage((current) => Math.max(0, current - 1))}
          disabled={loading || page === 0}
        >
          Previous
        </button>
        <span>
          {totalPages === 0 ? 'Page 0 of 0' : `Page ${page + 1} of ${totalPages}`}
        </span>
        <button
          type="button"
          onClick={() => setPage((current) => current + 1)}
          disabled={loading || page + 1 >= totalPages}
        >
          Next
        </button>
      </nav>
    </main>
  );
}
