import { EmptyState, Spinner } from "./ui";

// Generic table with a search box. `columns` = [{key, label, render?}].
export function DataTable({ columns, rows, loading, search, onSearch, searchPlaceholder, empty }) {
  return (
    <div>
      {search !== undefined && (
        <div className="mb-3">
          <input
            className="field max-w-xs"
            placeholder={searchPlaceholder || "Search…"}
            value={search}
            onChange={(event) => onSearch(event.target.value)}
          />
        </div>
      )}
      {loading ? (
        <Spinner />
      ) : rows.length === 0 ? (
        <EmptyState {...(empty || {})} />
      ) : (
        <div className="overflow-x-auto rounded-2xl ring-1 ring-cream-200">
          <table className="w-full bg-white text-sm">
            <thead>
              <tr className="border-b border-cream-200 bg-cream-50 text-left text-xs font-extrabold uppercase tracking-wide text-stone-500">
                {columns.map((column) => (
                  <th key={column.key} className="px-4 py-3">
                    {column.label}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {rows.map((row, index) => (
                <tr key={row.id ?? index} className="border-b border-cream-100 last:border-0 hover:bg-cream-50">
                  {columns.map((column) => (
                    <td key={column.key} className="px-4 py-3 align-middle">
                      {column.render ? column.render(row) : row[column.key]}
                    </td>
                  ))}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
