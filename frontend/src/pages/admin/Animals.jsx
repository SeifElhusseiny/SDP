import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { AnimalCard, speciesIcon } from "../../components/AnimalCard";
import { Badge, Button, Card, Drawer, EmptyState, ErrorText, Input, Modal, Select, Spinner } from "../../components/ui";

const EMPTY_FORM = { name: "", species: "Dog", breed: "", age: "", healthStatus: "Healthy", needs: "", status: "Available", icon: "" };

// Curated avatars the admin can assign to an animal (stored per animal).
const PET_EMOJIS = ["🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔", "🐧", "🐦", "🦆", "🦉", "🐴", "🦄", "🐢", "🐠", "🐬", "🐾"];

// Admin animal management: gallery, add/edit drawer, care records.
export default function AdminAnimals() {
  const toast = useToast();
  const [animals, setAnimals] = useState(null);
  const [options, setOptions] = useState(null);
  const [search, setSearch] = useState("");
  const [drawer, setDrawer] = useState(null); // {mode: "add"|"edit", form}
  const [care, setCare] = useState(null); // {animal, records}
  const [careForm, setCareForm] = useState({ item: "", quantity: "" });
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [error, setError] = useState("");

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

  function openAdd() {
    setError("");
    setDrawer({ mode: "add", form: { ...EMPTY_FORM } });
  }

  function openEdit(animal) {
    setError("");
    setDrawer({ mode: "edit", form: { ...animal } });
  }

  async function openCare(animal) {
    setCare({ animal, records: animal.careRecords });
    setCareForm({ item: options.lookups["Care and resource types"]?.[0] || "", quantity: "" });
  }

  async function saveDrawer(event) {
    event.preventDefault();
    setError("");
    const body = { ...drawer.form, age: Number(drawer.form.age) };
    try {
      if (drawer.mode === "add") {
        const created = await api.post("/api/animals", body);
        setAnimals((current) => [...current, created]);
        toast.success(`${created.name} joined the shelter! 🐾`);
      } else {
        const updated = await api.put(`/api/animals/${drawer.form.id}`, body);
        setAnimals((current) => current.map((animal) => (animal.id === updated.id ? updated : animal)));
        toast.success(`${updated.name} updated.`);
      }
      setDrawer(null);
    } catch (exception) {
      setError(exception.message);
    }
  }

  async function destroy() {
    try {
      await api.del(`/api/animals/${deleteTarget.id}`);
      setAnimals((current) => current.filter((animal) => animal.id !== deleteTarget.id));
      toast.success(`${deleteTarget.name} removed.`);
    } catch (exception) {
      toast.error(exception.message);
    } finally {
      setDeleteTarget(null);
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
      toast.success("Care recorded.");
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
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold">🐶 Animals</h1>
          <p className="text-sm text-stone-500">{animals.length} friends in the shelter</p>
        </div>
        <div className="flex gap-2">
          <input className="field w-56" placeholder="Search…" value={search} onChange={(event) => setSearch(event.target.value)} />
          <Button onClick={openAdd}>+ Add animal</Button>
        </div>
      </div>

      {visible.length === 0 ? (
        <Card><EmptyState icon="🔍" title="No animals match" /></Card>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {visible.map((animal) => (
            <AnimalCard
              key={animal.id}
              animal={animal}
              onClick={() => openEdit(animal)}
              action={
                <div className="flex flex-wrap gap-1.5">
                  <Button size="sm" variant="ghost" onClick={() => openEdit(animal)}>Edit</Button>
                  <Button size="sm" variant="subtle" onClick={() => openCare(animal)}>Care</Button>
                  <Button size="sm" variant="secondary" onClick={() => runCareRoutine(animal)}>Routine</Button>
                  <Button size="sm" variant="danger" onClick={() => setDeleteTarget(animal)}>Delete</Button>
                </div>
              }
            />
          ))}
        </div>
      )}

      <Drawer open={!!drawer} onClose={() => setDrawer(null)} title={drawer?.mode === "add" ? "Add an animal" : `Edit ${drawer?.form.name}`} wide>
        {drawer && (
          <form onSubmit={saveDrawer} className="space-y-4">
            <div className="flex items-center gap-3 rounded-xl bg-cream-100 p-3 text-3xl">
              {drawer.form.icon || speciesIcon(drawer.form.species)}
              <span className="text-sm font-bold text-stone-500">Hello there!</span>
            </div>
            <div>
              <label className="label">Avatar (optional)</label>
              <div className="flex flex-wrap gap-1.5">
                <button
                  type="button"
                  onClick={() => setDrawer({ ...drawer, form: { ...drawer.form, icon: "" } })}
                  className={`h-9 w-9 rounded-xl text-lg ring-1 transition ${
                    !drawer.form.icon ? "bg-brand-500 text-white ring-brand-600" : "bg-white ring-stone-300 hover:bg-cream-100"
                  }`}
                  title="No avatar (use the species icon)"
                >
                  ➖
                </button>
                {PET_EMOJIS.map((emoji) => (
                  <button
                    key={emoji}
                    type="button"
                    onClick={() => setDrawer({ ...drawer, form: { ...drawer.form, icon: emoji } })}
                    className={`h-9 w-9 rounded-xl text-lg ring-1 transition ${
                      drawer.form.icon === emoji ? "bg-brand-500 ring-brand-600" : "bg-white ring-stone-300 hover:bg-cream-100"
                    }`}
                  >
                    {emoji}
                  </button>
                ))}
              </div>
            </div>
            <Input label="Name" value={drawer.form.name} onChange={(event) => setDrawer({ ...drawer, form: { ...drawer.form, name: event.target.value } })} required />
            <div className="grid grid-cols-2 gap-3">
              <Select label="Species" value={drawer.form.species} onChange={(event) => setDrawer({ ...drawer, form: { ...drawer.form, species: event.target.value } })}>
                {options.lookups["Species"].map((species) => <option key={species}>{species}</option>)}
              </Select>
              <Input label="Breed" value={drawer.form.breed} onChange={(event) => setDrawer({ ...drawer, form: { ...drawer.form, breed: event.target.value } })} />
            </div>
            <div className="grid grid-cols-2 gap-3">
              <Input label="Age (0–40)" type="number" min="0" max="40" value={drawer.form.age} onChange={(event) => setDrawer({ ...drawer, form: { ...drawer.form, age: event.target.value } })} required />
              <Select label="Health" value={drawer.form.healthStatus} onChange={(event) => setDrawer({ ...drawer, form: { ...drawer.form, healthStatus: event.target.value } })}>
                {options.animalHealth.map((health) => <option key={health}>{health}</option>)}
              </Select>
            </div>
            <Select label="Shelter status" value={drawer.form.status || "Available"} onChange={(event) => setDrawer({ ...drawer, form: { ...drawer.form, status: event.target.value } })}>
              {options.animalStatuses.map((status) => <option key={status}>{status}</option>)}
            </Select>
            <Input label="Special needs" value={drawer.form.needs || ""} onChange={(event) => setDrawer({ ...drawer, form: { ...drawer.form, needs: event.target.value } })} />
            <ErrorText>{error}</ErrorText>
            <Button type="submit" className="w-full">{drawer.mode === "add" ? "Add animal" : "Save changes"}</Button>
          </form>
        )}
      </Drawer>

      <Drawer open={!!care} onClose={() => setCare(null)} title={`Care records — ${care?.animal?.name}`} wide>
        {care && (
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-brand-50 px-4 py-3 ring-1 ring-brand-200">
              <div className="text-sm">
                <p className="font-extrabold text-brand-700">🩺 Species care routine (Template Method)</p>
                <p className="text-xs text-stone-500">
                  Runs examine → {care.animal.species} treatment → food → health status update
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
              <table className="w-full bg-white text-sm ring-1 ring-cream-200">
                <thead>
                  <tr className="bg-cream-50 text-left text-xs font-extrabold uppercase text-stone-500">
                    <th className="px-4 py-2">Item</th>
                    <th className="px-4 py-2">Quantity</th>
                    <th className="px-4 py-2">Date</th>
                  </tr>
                </thead>
                <tbody>
                  {[...care.records].reverse().map((record, index) => (
                    <tr key={index} className="border-t border-cream-100">
                      <td className="px-4 py-2 font-bold">{record.item}</td>
                      <td className="px-4 py-2">×{record.quantity}</td>
                      <td className="px-4 py-2 text-stone-500">{record.date}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
            <div className="flex gap-2">
              <Badge value={care.animal.status} />
              <span className="text-sm text-stone-400">Needs: {care.animal.needs}</span>
            </div>
          </div>
        )}
      </Drawer>

      <Modal open={!!deleteTarget} onClose={() => setDeleteTarget(null)} title="Delete animal?">
        <p className="text-sm text-stone-600">
          Really remove <b>{deleteTarget?.name}</b> from the shelter? Animals with adoption requests
          cannot be deleted.
        </p>
        <div className="mt-5 flex justify-end gap-2">
          <Button variant="ghost" onClick={() => setDeleteTarget(null)}>Cancel</Button>
          <Button variant="danger" onClick={destroy}>Delete</Button>
        </div>
      </Modal>
    </div>
  );
}
