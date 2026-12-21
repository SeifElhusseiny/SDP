import { useCallback, useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { Button, Card, EmptyState, Spinner, Tabs } from "../../components/ui";

// Lookup table editors — the shelter's reference data (species, skills…),
// with Command pattern Undo and action history.
export default function AdminLookups() {
  const toast = useToast();
  const [tables, setTables] = useState(null);
  const [tab, setTab] = useState(null);
  const [history, setHistory] = useState([]);
  const [newValue, setNewValue] = useState("");
  const [editingIndex, setEditingIndex] = useState(null);
  const [editingValue, setEditingValue] = useState("");
  const [undoBusy, setUndoBusy] = useState(false);

  const loadHistory = useCallback(async () => {
    try {
      const items = await api.get("/api/lookups/history");
      setHistory(Array.isArray(items) ? items : items?.history || []);
    } catch {
      setHistory([]);
    }
  }, []);

  useEffect(() => {
    api
      .get("/api/lookups")
      .then((data) => {
        setTables(data);
        setTab(Object.keys(data)[0]);
      })
      .catch((exception) => toast.error(exception.message));
    loadHistory();
  }, [toast, loadHistory]);

  if (!tables || !tab) return <Spinner />;

  const values = tables[tab] || [];

  async function mutate(promise, message) {
    try {
      const updated = await promise;
      setTables((current) => ({ ...current, [tab]: updated }));
      toast.success(message);
      loadHistory();
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  async function handleUndo() {
    setUndoBusy(true);
    try {
      await api.post("/api/lookups/undo");
      const refreshed = await api.get("/api/lookups");
      setTables(refreshed);
      await loadHistory();
      toast.success("Last lookup change undone.");
    } catch (exception) {
      toast.error(exception.message);
    } finally {
      setUndoBusy(false);
    }
  }

  return (
    <div className="mx-auto max-w-3xl">
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="mb-1 text-2xl font-extrabold">⚙️ Lookup tables</h1>
          <p className="text-sm text-stone-500">The reference lists used across the whole app</p>
        </div>
        <Button variant="ghost" onClick={handleUndo} disabled={undoBusy}>
          ↩ {undoBusy ? "Undoing…" : "Undo last action"}
        </Button>
      </div>

      <Tabs tabs={Object.keys(tables)} active={tab} onChange={(next) => { setTab(next); setEditingIndex(null); setNewValue(""); }} />

      <Card className="mt-4">
        <form
          className="mb-4 flex gap-2"
          onSubmit={(event) => {
            event.preventDefault();
            if (!newValue.trim()) return;
            mutate(api.post(`/api/lookups/${encodeURIComponent(tab)}/values`, { value: newValue.trim() }), "Value added.");
            setNewValue("");
          }}
        >
          <input className="field flex-1" placeholder={`Add a new value to "${tab}"…`} value={newValue} onChange={(event) => setNewValue(event.target.value)} />
          <Button type="submit">Add</Button>
        </form>

        {values.length === 0 ? (
          <EmptyState icon="📝" title="This table is empty" />
        ) : (
          <ul className="space-y-2">
            {values.map((value, index) => (
              <li key={index} className="flex items-center justify-between rounded-xl bg-cream-100 px-4 py-2.5 ring-1 ring-cream-200">
                {editingIndex === index ? (
                  <form
                    className="flex flex-1 gap-2"
                    onSubmit={(event) => {
                      event.preventDefault();
                      mutate(
                        api.put(`/api/lookups/${encodeURIComponent(tab)}/values/${index}`, { value: editingValue }),
                        "Value updated."
                      );
                      setEditingIndex(null);
                    }}
                  >
                    <input className="field flex-1" value={editingValue} onChange={(event) => setEditingValue(event.target.value)} autoFocus />
                    <Button type="submit" size="sm" variant="secondary">Save</Button>
                    <Button type="button" size="sm" variant="ghost" onClick={() => setEditingIndex(null)}>Cancel</Button>
                  </form>
                ) : (
                  <>
                    <span className="text-sm"><b className="mr-2 text-stone-400">{index + 1}.</b>{value}</span>
                    <span className="flex gap-1.5">
                      <Button size="sm" variant="ghost" onClick={() => { setEditingIndex(index); setEditingValue(value); }}>Edit</Button>
                      <Button size="sm" variant="danger" onClick={() => mutate(api.del(`/api/lookups/${encodeURIComponent(tab)}/values/${index}`), "Value deleted.")}>Delete</Button>
                    </span>
                  </>
                )}
              </li>
            ))}
          </ul>
        )}
      </Card>

      <Card className="mt-4">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="font-extrabold">🕒 Action history (Command)</h2>
          <span className="text-xs font-bold text-stone-400">{history.length} action(s)</span>
        </div>
        {history.length === 0 ? (
          <p className="text-sm text-stone-400">No lookup changes recorded in this session yet.</p>
        ) : (
          <ul className="space-y-1.5">
            {[...history].reverse().map((entry, index) => (
              <li key={index} className="rounded-xl bg-cream-50 px-3.5 py-2 text-sm text-stone-600 ring-1 ring-cream-200">
                {typeof entry === "string" ? entry : entry.description || JSON.stringify(entry)}
              </li>
            ))}
          </ul>
        )}
      </Card>
    </div>
  );
}
