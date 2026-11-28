import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../../api/client";
import { AnimalCard } from "../../components/AnimalCard";
import { Badge, Button, Card, EmptyState, Modal, Select, Spinner } from "../../components/ui";

// Browse available pets, with filters and a detail modal.
export default function AdopterBrowse() {
  const [pets, setPets] = useState(null);
  const [species, setSpecies] = useState("All");
  const [health, setHealth] = useState("All");
  const [selected, setSelected] = useState(null);
  const [speciesOptions, setSpeciesOptions] = useState(["All"]);
  const [healthOptions, setHealthOptions] = useState(["All"]);

  useEffect(() => {
    api.get("/api/animals/available").then((list) => {
      setPets(list);
      setSpeciesOptions(["All", ...new Set(list.map((animal) => animal.species))]);
      setHealthOptions(["All", ...new Set(list.map((animal) => animal.healthStatus))]);
    });
  }, []);

  if (!pets) return <Spinner />;

  const visible = pets
    .filter((animal) => species === "All" || animal.species === species)
    .filter((animal) => health === "All" || animal.healthStatus === health);

  return (
    <div>
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold">🔍 Browse pets</h1>
          <p className="text-sm text-stone-500">{visible.length} friends looking for a home</p>
        </div>
        <div className="flex gap-2">
          <Select value={species} onChange={(event) => setSpecies(event.target.value)}>
            {speciesOptions.map((option) => <option key={option}>{option === "All" ? "All species" : option}</option>)}
          </Select>
          <Select value={health} onChange={(event) => setHealth(event.target.value)}>
            {healthOptions.map((option) => <option key={option}>{option === "All" ? "Any health" : option}</option>)}
          </Select>
        </div>
      </div>

      {visible.length === 0 ? (
        <Card><EmptyState icon="🐾" title="No pets match your filters" hint="Try widening the search." /></Card>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {visible.map((animal) => (
            <AnimalCard
              key={animal.id}
              animal={animal}
              onClick={() => setSelected(animal)}
              action={
                <Link to={`/adopter/adopt/${animal.id}`}>
                  <Button size="sm" className="w-full">❤️ Adopt me</Button>
                </Link>
              }
            />
          ))}
        </div>
      )}

      <Modal open={!!selected} onClose={() => setSelected(null)} title={selected?.name}>
        {selected && (
          <div className="space-y-3 text-sm">
            <div className="flex justify-center rounded-xl bg-cream-100 py-8 text-6xl">{selected.species === "Dog" ? "🐶" : selected.species === "Cat" ? "🐱" : selected.species === "Rabbit" ? "🐰" : selected.species === "Bird" ? "🐦" : "🐾"}</div>
            <div className="flex gap-2">
              <Badge value={selected.status} />
              <Badge value={selected.healthStatus} />
            </div>
            <p><b>Species:</b> {selected.species} · <b>Breed:</b> {selected.breed || "—"} · <b>Age:</b> {selected.age} years</p>
            <p><b>Special needs:</b> {selected.needs}</p>
            <p className="text-stone-500">{selected.name} is waiting for a loving family. The adoption starts
              from the basic fee, and you can add care extras in the next step.</p>
          </div>
        )}
      </Modal>
    </div>
  );
}
