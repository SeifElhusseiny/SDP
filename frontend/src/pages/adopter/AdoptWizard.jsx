import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { speciesIcon } from "../../components/AnimalCard";
import { Button, Card, ErrorText, Spinner } from "../../components/ui";

// Adoption wizard (DECORATOR pattern): pick add-ons and watch the package
// description and price grow, powered by live previews from the backend.
export default function AdoptWizard() {
  const { animalId } = useParams();
  const navigate = useNavigate();
  const toast = useToast();
  const [animal, setAnimal] = useState(null);
  const [addOns, setAddOns] = useState([]);
  const [previews, setPreviews] = useState(null); // {addonName, displayLabel, price}
  const [preview, setPreview] = useState({ description: "Basic adoption", cost: 500 });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    Promise.all([api.get(`/api/animals/${animalId}`), api.get("/api/options")])
      .then(([animalData, options]) => {
        setAnimal(animalData);
        setPreviews(options.adoptionAddOns);
        refreshPreview([]);
      })
      .catch((exception) => setError(exception.message));
  }, [animalId]);

  async function refreshPreview(addOns) {
    const data = await api.post("/api/adoptions/package-preview", { addOns });
    setPreview(data);
  }

  async function toggle(addOn) {
    const next = addOns.includes(addOn) ? addOns.filter((value) => value !== addOn) : [...addOns, addOn];
    setAddOns(next);
    refreshPreview(next);
  }

  async function submit() {
    setBusy(true);
    setError("");
    try {
      const request = await api.post("/api/adoptions", { animalId: Number(animalId), addOns });
      toast.success(`Request submitted! The shelter will review it soon. 🤞`);
      navigate("/adopter/requests");
    } catch (exception) {
      setError(exception.message);
    } finally {
      setBusy(false);
    }
  }

  if (!animal && !error) return <Spinner />;

  return (
    <div className="mx-auto max-w-2xl">
      <Link to="/adopter" className="text-sm font-bold text-brand-600 hover:underline">← Back to pets</Link>
      <h1 className="mb-5 mt-2 text-2xl font-extrabold">Adoption wizard</h1>
      <ErrorText>{error}</ErrorText>
      {animal && (
        <div className="space-y-4">
          <Card className="flex items-center gap-4">
            <div className="flex h-16 w-16 items-center justify-center rounded-2xl bg-cream-200 text-4xl">
              {speciesIcon(animal.species)}
            </div>
            <div>
              <h2 className="text-lg font-extrabold">{animal.name}</h2>
              <p className="text-sm text-stone-500">{animal.species} · {animal.breed} · {animal.age} yr</p>
            </div>
          </Card>

          <Card>
            <h3 className="mb-1 font-extrabold">🎁 Build the package</h3>
            <p className="mb-4 text-xs text-stone-400">Decorator pattern — each add-on wraps the basic adoption.</p>
            <div className="space-y-2">
              {previews?.map((addOn) => (
                <label
                  key={addOn}
                  className={`flex cursor-pointer items-center justify-between rounded-xl px-4 py-3 ring-1 transition ${
                    addOns.includes(addOn) ? "bg-brand-50 ring-brand-400" : "bg-white ring-stone-200 hover:bg-cream-100"
                  }`}
                >
                  <span className="flex items-center gap-3 text-sm font-bold">
                    <input
                      type="checkbox"
                      className="h-4 w-4 accent-brand-500"
                      checked={addOns.includes(addOn)}
                      onChange={() => toggle(addOn)}
                    />
                    {addOn}
                  </span>
                </label>
              ))}
            </div>
          </Card>

          <Card className="bg-brand-50 ring-brand-200">
            <p className="text-xs font-extrabold uppercase tracking-wide text-brand-600">Your package</p>
            <p className="mt-1 font-bold text-stone-700">{preview.description}</p>
            <p className="mt-1 text-2xl font-extrabold text-brand-600">{preview.cost} EGP</p>
          </Card>

          <Button size="lg" className="w-full" onClick={submit} disabled={busy}>
            {busy ? "Submitting…" : "💌 Submit adoption request"}
          </Button>
          <p className="text-center text-xs text-stone-400">
            The shelter admins will approve or reject your request; you will be notified.
          </p>
        </div>
      )}
    </div>
  );
}
