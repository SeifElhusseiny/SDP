import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { AnimalCard } from "../../components/AnimalCard";
import { Button, Card, Drawer, EmptyState, Input, Modal, Select, Spinner } from "../../components/ui";

// Volunteers view all animals and can record care for them.
export default function VolunteerAnimals() {
  const toast = useToast();
  const [animals, setAnimals] = useState(null);
  const [options, setOptions] = useState(null);
  const [search, setSearch] = useState("");
  const [care, setCare] = useState(null); // {animal, records}
  const [careForm, setCareForm] = useState({ item: "", quantity: "" });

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
      toast.success(updated.message || `Care recorded for ${updated.name}. 🩺`); // summary from the care template
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  return (
    <div>
      <div className="mb-5 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-extrabold">🐶 Animals & care</h1>
          <p className="text-sm text-stone-500">Record the food, medicine and services you give</p>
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
              onClick={() => { setCare({ animal, records: animal.careRecords }); setCareForm({ item: options.lookups["Care and resource types"]?.[0] || "", quantity: "" }); }}
              action={<Button size="sm" variant="subtle" className="w-full" onClick={() => { setCare({ animal, records: animal.careRecords }); setCareForm({ item: options.lookups["Care and resource types"]?.[0] || "", quantity: "" }); }}>🩺 Record care</Button>}
            />
          ))}
        </div>
      )}

      <Drawer open={!!care} onClose={() => setCare(null)} title={`Care — ${care?.animal?.name}`} wide>
        {care && (
          <div className="space-y-4">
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
    </div>
  );
}
