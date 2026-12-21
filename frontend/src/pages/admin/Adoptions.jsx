import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { Badge, Button, Card, EmptyState, ErrorText, Modal, Select, Spinner } from "../../components/ui";

const EMPTY_FORM = { adopterId: "", animalId: "", addOns: [] };

// Admin adoption management: full CRUD (create, view, approve/reject/complete, delete)
// with expanded DECORATOR package details.
export default function AdminAdoptions() {
  const toast = useToast();
  const [requests, setRequests] = useState(null);
  const [adopters, setAdopters] = useState([]);
  const [animals, setAnimals] = useState([]);
  const [options, setOptions] = useState(null);
  const [expanded, setExpanded] = useState(null);
  const [modal, setModal] = useState(null);
  const [preview, setPreview] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([
      api.get("/api/adoptions"),
      api.get("/api/users?role=Adopter"),
      api.get("/api/animals/available"),
      api.get("/api/options"),
    ])
      .then(([adoptionList, adopterList, availableAnimals, optionsData]) => {
        setRequests(adoptionList);
        setAdopters(adopterList);
        setAnimals(availableAnimals);
        setOptions(optionsData);
      })
      .catch((exception) => toast.error(exception.message));
  }, [toast]);

  if (!requests) return <Spinner />;

  async function openCreate() {
    setError("");
    setModal({ ...EMPTY_FORM, addOns: [] });
    try {
      const [availableAnimals, initialPreview] = await Promise.all([
        api.get("/api/animals/available"),
        api.post("/api/adoptions/package-preview", { addOns: [] }),
      ]);
      setAnimals(availableAnimals);
      setPreview(initialPreview);
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  async function toggleAddOn(addOn) {
    const nextAddOns = modal.addOns.includes(addOn)
      ? modal.addOns.filter((item) => item !== addOn)
      : [...modal.addOns, addOn];
    setModal((current) => ({ ...current, addOns: nextAddOns }));
    try {
      setPreview(await api.post("/api/adoptions/package-preview", { addOns: nextAddOns }));
    } catch {
      // ignore transient preview error
    }
  }

  async function createRequest(event) {
    event.preventDefault();
    setError("");
    try {
      const created = await api.post("/api/adoptions", {
        adopterId: Number(modal.adopterId),
        animalId: Number(modal.animalId),
        addOns: modal.addOns,
      });
      setRequests((current) => [...current, created]);
      setModal(null);
      toast.success(`Adoption request #${created.id} created.`);
    } catch (exception) {
      setError(exception.message);
    }
  }

  async function decide(request, action) {
    try {
      const updated = await api.post(`/api/adoptions/${request.id}/${action}`);
      setRequests((current) => current.map((row) => (row.id === updated.id ? updated : row)));
      if (action === "approve") {
        toast.success(`${updated.animalName} approved for ${updated.adopterName}! 🎉`);
      } else if (action === "complete") {
        toast.success(`Adoption of ${updated.animalName} completed! 🏠`);
      } else {
        toast.success(`Request for ${updated.animalName} rejected.`);
      }
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  async function destroy(request) {
    if (!window.confirm(`Delete request #${request.id}?`)) return;
    try {
      await api.del(`/api/adoptions/${request.id}`);
      setRequests((current) => current.filter((row) => row.id !== request.id));
      toast.success("Request deleted.");
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  return (
    <div>
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="mb-1 text-2xl font-extrabold">❤️ Adoptions</h1>
          <p className="text-sm text-stone-500">
            {requests.filter((r) => r.status === "Pending").length} pending ·{" "}
            {requests.filter((r) => r.status === "Approved").length} approved ·{" "}
            {requests.filter((r) => r.status === "Completed").length} completed
          </p>
        </div>
        <Button onClick={openCreate}>+ New request</Button>
      </div>

      {requests.length === 0 ? (
        <Card><EmptyState icon="📋" title="No adoption requests yet" /></Card>
      ) : (
        <div className="space-y-3">
          {[...requests].reverse().map((request) => (
            <Card key={request.id} className="!p-4">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <p className="font-extrabold">
                    #{request.id} · {request.adopterName} → {request.animalName}
                  </p>
                  <p className="mt-0.5 text-xs text-stone-400">
                    Add-ons: {request.addOns.length ? request.addOns.join(", ") : "none"}
                  </p>
                </div>
                <div className="flex items-center gap-2">
                  <Badge value={request.status} />
                  <button
                    onClick={() => setExpanded(expanded === request.id ? null : request.id)}
                    className="rounded-lg px-2 py-1 text-xs font-bold text-stone-400 hover:bg-cream-200"
                  >
                    {expanded === request.id ? "Hide package ▲" : "Package details ▼"}
                  </button>
                </div>
              </div>

              {expanded === request.id && (
                <div className="mt-3 rounded-xl bg-cream-100 p-4 ring-1 ring-cream-200">
                  <p className="text-sm font-bold text-stone-600">🎁 {request.package.description}</p>
                  <p className="mt-1 text-lg font-extrabold text-brand-600">{request.package.cost} EGP</p>
                </div>
              )}

              {request.status === "Pending" && (
                <div className="mt-3 flex flex-wrap gap-2">
                  <Button size="sm" variant="secondary" onClick={() => decide(request, "approve")}>
                    ✅ Approve
                  </Button>
                  <Button size="sm" variant="danger" onClick={() => decide(request, "reject")}>
                    ✖ Reject
                  </Button>
                </div>
              )}
              {request.status === "Approved" && (
                <div className="mt-3 flex flex-wrap gap-2">
                  <Button size="sm" variant="primary" onClick={() => decide(request, "complete")}>
                    🏠 Complete adoption
                  </Button>
                  <Button size="sm" variant="ghost" onClick={() => destroy(request)}>Delete request</Button>
                </div>
              )}
              {request.status !== "Pending" && request.status !== "Approved" && (
                <div className="mt-3">
                  <Button size="sm" variant="ghost" onClick={() => destroy(request)}>Delete request</Button>
                </div>
              )}
            </Card>
          ))}
        </div>
      )}

      <Modal open={!!modal} onClose={() => setModal(null)} title="New adoption request" wide>
        {modal && (
          <form onSubmit={createRequest} className="space-y-4">
            <Select
              label="Adopter"
              value={modal.adopterId}
              onChange={(event) => setModal((current) => ({ ...current, adopterId: event.target.value }))}
              required
            >
              <option value="">Choose an adopter…</option>
              {adopters.map((adopter) => (
                <option key={adopter.id} value={adopter.id}>
                  #{adopter.id} {adopter.name} ({adopter.email})
                </option>
              ))}
            </Select>
            <Select
              label="Available animal"
              value={modal.animalId}
              onChange={(event) => setModal((current) => ({ ...current, animalId: event.target.value }))}
              required
            >
              <option value="">Choose an animal…</option>
              {animals.map((animal) => (
                <option key={animal.id} value={animal.id}>
                  #{animal.id} {animal.name} ({animal.species} · {animal.breed})
                </option>
              ))}
            </Select>
            {options?.adoptionAddOns?.length > 0 && (
              <div>
                <label className="label">Package add-ons (Decorator)</label>
                <div className="flex flex-wrap gap-2">
                  {options.adoptionAddOns.map((addOn) => (
                    <button
                      key={addOn}
                      type="button"
                      onClick={() => toggleAddOn(addOn)}
                      className={`rounded-full px-3 py-1.5 text-xs font-bold ring-1 transition ${
                        modal.addOns.includes(addOn)
                          ? "bg-brand-500 text-white ring-brand-600"
                          : "bg-white text-stone-500 ring-stone-300 hover:bg-brand-50"
                      }`}
                    >
                      {addOn}
                    </button>
                  ))}
                </div>
              </div>
            )}
            {preview && (
              <div className="rounded-xl bg-cream-100 p-3 text-sm ring-1 ring-cream-200">
                <p className="font-bold text-stone-600">🎁 {preview.description}</p>
                <p className="mt-1 font-extrabold text-brand-600">{preview.cost} EGP</p>
              </div>
            )}
            <ErrorText>{error}</ErrorText>
            <Button type="submit" className="w-full">Create adoption request</Button>
          </form>
        )}
      </Modal>
    </div>
  );
}
