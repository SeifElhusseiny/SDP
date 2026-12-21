import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../../api/client";
import { Badge, Button, Card, EmptyState, Spinner } from "../../components/ui";

// The adopter's own requests with their lifecycle timeline (Pending -> Approved -> Completed, or Rejected).
const TIMELINE = ["Pending", "Approved", "Completed"];

function stepColor(status, step) {
  if (status === "Rejected") {
    return step === "Pending" ? "bg-rose-400" : "bg-cream-200";
  }
  const order = { Pending: 0, Approved: 1, Completed: 2 };
  const current = order[status] ?? -1;
  const target = order[step] ?? 99;
  if (target > current) return "bg-cream-200";
  return status === "Completed" ? "bg-violet-500" : "bg-accent-400";
}

export default function MyRequests() {
  const [requests, setRequests] = useState(null);

  useEffect(() => {
    api.get("/api/adoptions/mine").then(setRequests);
  }, []);

  if (!requests) return <Spinner />;

  return (
    <div className="mx-auto max-w-3xl">
      <div className="mb-5 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-extrabold">📋 My requests</h1>
          <p className="text-sm text-stone-500">{requests.length} adoption request(s)</p>
        </div>
        <Link to="/adopter">
          <Button variant="ghost">+ New request</Button>
        </Link>
      </div>

      {requests.length === 0 ? (
        <Card>
          <EmptyState icon="📋" title="No requests yet" hint="Browse the pets and pick a friend!" />
          <div className="text-center">
            <Link to="/adopter"><Button>🐾 Browse pets</Button></Link>
          </div>
        </Card>
      ) : (
        <div className="space-y-3">
          {[...requests].reverse().map((request) => (
            <Card key={request.id} className="!p-4">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <p className="font-extrabold">❤️ {request.animalName}</p>
                  <p className="text-xs text-stone-400">
                    Request #{request.id} · {request.package.description}
                  </p>
                </div>
                <div className="text-right">
                  <Badge value={request.status} />
                  <p className="mt-1 text-sm font-extrabold text-brand-600">{request.package.cost} EGP</p>
                </div>
              </div>
              <div className="mt-3 flex gap-1.5">
                {(request.status === "Rejected" ? ["Pending", "Rejected"] : TIMELINE).map((step) => (
                  <div key={step} className="flex-1">
                    <div
                      className={`h-1.5 rounded-full ${
                        request.status === "Rejected" ? "bg-rose-400" : stepColor(request.status, step)
                      }`}
                      title={step}
                    />
                    <p className="mt-1 text-[10px] font-bold text-stone-400">{step}</p>
                  </div>
                ))}
              </div>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
