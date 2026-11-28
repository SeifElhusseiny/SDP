import { Card, Badge } from "./ui";

const SPECIES_ICONS = {
  Dog: "🐶",
  Cat: "🐱",
  Rabbit: "🐰",
  Bird: "🐦",
  Hamster: "🐹",
};

export function speciesIcon(species) {
  return SPECIES_ICONS[species] || "🐾";
}

// The animal's own avatar if the admin picked one, then the species icon, then 🐾.
export function animalIcon(animal) {
  return animal.icon || speciesIcon(animal.species);
}

// A pet card for galleries (browse, admin animals, landing page).
export function AnimalCard({ animal, action, onClick }) {
  return (
    <Card className="flex flex-col overflow-hidden !p-0">
      <button
        onClick={onClick}
        className="flex h-32 items-center justify-center bg-cream-200 text-6xl hover:bg-cream-300"
        title="View details"
      >
        {animalIcon(animal)}
      </button>
      <div className="flex flex-1 flex-col gap-2 p-4">
        <div className="flex items-center justify-between">
          <h3 className="font-extrabold">{animal.name}</h3>
          <Badge value={animal.status} />
        </div>
        <p className="text-sm text-stone-500">
          {animal.species} · {animal.breed || "—"} · {animal.age} yr
        </p>
        <p className="text-sm">
          <Badge value={animal.healthStatus} />
        </p>
        <div className="mt-auto pt-1">{action}</div>
      </div>
    </Card>
  );
}
