import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { AnimalCard } from "../../components/AnimalCard";
import { Button, Card, Drawer, EmptyState, ErrorText, Input, Modal, Select, Spinner } from "../../components/ui";

// Volunteers view all animals, record care, run species care routines (Template Method),
// and update health status & needs (enforced by ProtectiveAnimalProxy).
export default function VolunteerAnimals() {
  const toast = useToast();
  const [animals, setAnimals] = useState(null);
  const [options, setOptions] = useState(null);
  const [search, setSearch] = useState("");
  const [care, setCare] = useState(null); // {animal, records}
  const [careForm, setCareForm] = useState({ item: "", quantity: "" });
  const [editTarget, setEditTarget] = useState(null); // {id, name, healthStatus, needs}
  const [editError, setEditError] = useState("");

  useEffect(() => {
    Promise.all([api.get("/api/animals"), api.get("/api/options")])
      .then(([animalList, optionsData]) => {
        setAnimals(animalList);
        setOptions(optionsData);
      })
      .catch((exception) => toast.error(exception.message));
  }, [toast]);

  if (!animals || !options) return <Spinner />;

  const visible = animals.filter((animal) =>
    `${animal.name} ${animal.species} ${animal.breed}`.toLowerCase().includes(search.toLowerCase())
  );

  function openCare(animal) {
    setCare({ animal, records: animal.careRecords });
    setCareForm({ item: options.lookups["Care and resource types"]?.[0] || "", quantity: "" });
  }

  function openHealthEdit(animal) {
    setEditError("");
    setEditTarget({
      id: animal.id,
      name: animal.name,
      healthStatus: animal.healthStatus,
      needs: animal.needs || "",
    });
  }

  async function saveHealthEdit(event) {
    event.preventDefault();
    setEditError("");
    try {
      const updated = await api.put(`/api/animals/${editTarget.id}`, {
        healthStatus: editTarget.healthStatus,
        needs: editTarget.needs,
      });
      setAnimals((current) => current.map((animal) => (animal.id === updated.id ? updated : animal)));
      if (care?.animal?.id === updated.id) {
        setCare({ animal: updated, records: updated.careRecords });
      }
      setEditTarget(null);
      toast.success(`Updated health & needs for ${updated.name}.`);
    } catch (exception) {
      setEditError(exception.message);
    }
  }

  async function addCare(event) {
    event.preventDefault();
    try {
      const updated = await api.post(`/api/animals/${care.animal.id}/care`, {
        item: careForm.item,
        quantity: Number(careForm.quantity),
      });
      setCare({ animal: updated, records: updated.careRecords });
      setAnimals((current) => current.map((animal) => (animal.id === updated.id ? updated : animal)));
      setCareForm((current) => ({ ...current, quantity: "" }));
      toast.success(`Care recorded for ${updated.name}. 🩺`);
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  async function runCareRoutine(animal) {
    try {
      const updated = await api.post(`/api/animals/${animal.id}/care-routine`);
      setAnimals((current) => current.map((row) => (row.id === updated.id ? updated : row)));
      if (care?.animal?.id === updated.id) {
        setCare({ animal: updated, records: updated.careRecords });
      }
      const addedCount = updated.addedCareRecords?.length ?? 4;
      toast.success(`Care routine finished for ${updated.name} (+${addedCount} records, health: ${updated.healthStatus}).`);
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  return (
    <div>
      <div className="mb-5 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-extrabold">🐶 Animals & care</h1>
          <p className="text-sm text-stone-500">Record care, run species routines, and update health & needs</p>
        </div>
        <input className="field w-56" placeholder="Search…" value={search} onChange={(event) => setSearch(event.target.value)} />
      </div>

      {visible.length === 0 ? (
        <Card><EmptyState icon="🔍" title="No animals match" /></Card>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {visible.map((animal) => (
            <AnimalCard
              key={animal.id}
              animal={animal}
              onClick={() => openCare(animal)}
              action={
                <div className="flex flex-wrap gap-1.5">
                  <Button size="sm" variant="subtle" onClick={() => openCare(animal)}>🩺 Care</Button>
                  <Button size="sm" variant="secondary" onClick={() => runCareRoutine(animal)}>Routine</Button>
                  <Button size="sm" variant="ghost" onClick={() => openHealthEdit(animal)}>Health/Needs</Button>
                </div>
              }
            />
          ))}
        </div>
      )}

      <Drawer open={!!care} onClose={() => setCare(null)} title={`Care — ${care?.animal?.name}`} wide>
        {care && (
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-brand-50 px-4 py-3 ring-1 ring-brand-200">
              <div className="text-sm">
                <p className="font-extrabold text-brand-700">🩺 Species care routine</p>
                <p className="text-xs text-stone-500">
                  Runs examine → {care.animal.species} treatment → food → health update
                </p>
              </div>
              <Button size="sm" variant="primary" onClick={() => runCareRoutine(care.animal)}>
                Run care routine
              </Button>
            </div>
            <Card className="bg-cream-50">
              <form onSubmit={addCare} className="flex flex-wrap items-end gap-3">
                <div className="min-w-40 flex-1">
                  <Select label="What was given" value={careForm.item} onChange={(event) => setCareForm({ ...careForm, item: event.target.value })}>
                    {options.lookups["Care and resource types"].map((item) => <option key={item}>{item}</option>)}
                  </Select>
                </div>
                <Input label="Quantity (1–1000)" type="number" min="1" max="1000" value={careForm.quantity} onChange={(event) => setCareForm({ ...careForm, quantity: event.target.value })} required />
                <Button type="submit" variant="secondary">Record</Button>
              </form>
            </Card>
            {care.records.length === 0 ? (
              <EmptyState icon="🩺" title="No care recorded yet" />
            ) : (
              <ul className="space-y-2">
                {[...care.records].reverse().map((record, index) => (
                  <li key={index} className="flex justify-between rounded-xl bg-white px-4 py-2.5 text-sm ring-1 ring-cream-200">
                    <span><b>{record.item}</b> ×{record.quantity}</span>
                    <span className="text-stone-400">{record.date}</span>
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}
      </Drawer>

      <Modal open={!!editTarget} onClose={() => setEditTarget(null)} title={`Update health & needs — ${editTarget?.name}`}>
        {editTarget && (
          <form onSubmit={saveHealthEdit} className="space-y-4">
            <Select
              label="Health status"
              value={editTarget.healthStatus}
              onChange={(event) => setEditTarget({ ...editTarget, healthStatus: event.target.value })}
            >
              {options.animalHealth.map((health) => <option key={health}>{health}</option>)}
            </Select>
            <Input
              label="Special needs"
              value={editTarget.needs}
              onChange={(event) => setEditTarget({ ...editTarget, needs: event.target.value })}
            />
            <ErrorText>{editError}</ErrorText>
            <Button type="submit" className="w-full">Save health & needs</Button>
          </form>
        )}
      </Modal>
    </div>
  );
}
