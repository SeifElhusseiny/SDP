import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { Badge, Button, Card, EmptyState, Spinner } from "../../components/ui";

// Admin adoption management: the DECORATOR package details are expanded,
// approve/reject act on pending requests only.
export default function AdminAdoptions() {
  const toast = useToast();
  const [requests, setRequests] = useState(null);
  const [expanded, setExpanded] = useState(null);

  useEffect(() => {
    api
      .get("/api/adoptions")
      .then(setRequests)
      .catch((exception) => toast.error(exception.message));
  }, [toast]);

  if (!requests) return <Spinner />;

  async function decide(request, action) {
    try {
      const updated = await api.post(`/api/adoptions/${request.id}/${action}`);
      setRequests((current) => current.map((row) => (row.id === updated.id ? updated : row)));
      toast.success(
        action === "approve"
          ? `${updated.animalName} adopted by ${updated.adopterName}! 🎉`
          : `Request for ${updated.animalName} rejected.`
      );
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
      <h1 className="mb-1 text-2xl font-extrabold">❤️ Adoptions</h1>
      <p className="mb-5 text-sm text-stone-500">
        {requests.filter((r) => r.status === "Pending").length} pending ·{" "}
        {requests.filter((r) => r.status === "Approved").length} approved
      </p>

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
                <div className="mt-3 flex gap-2">
                  <Button size="sm" variant="secondary" onClick={() => decide(request, "approve")}>
                    ✅ Approve
                  </Button>
                  <Button size="sm" variant="danger" onClick={() => decide(request, "reject")}>
                    ✖ Reject
                  </Button>
                </div>
              )}
              {request.status !== "Pending" && (
                <div className="mt-3">
                  <Button size="sm" variant="ghost" onClick={() => destroy(request)}>Delete request</Button>
                </div>
              )}
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
