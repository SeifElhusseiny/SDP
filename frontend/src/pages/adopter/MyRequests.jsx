import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../../api/client";
import { Badge, Button, Card, EmptyState, Spinner } from "../../components/ui";

// The adopter's own requests with their status.
const TIMELINE = ["Pending", "Approved", "Rejected"];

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
                {TIMELINE.map((step) => (
                  <div
                    key={step}
                    className={`h-1.5 flex-1 rounded-full ${
                      request.status === step || (request.status === "Approved" && step === "Pending") || (request.status === "Rejected" && step === "Pending")
                        ? request.status === "Rejected" ? "bg-rose-400" : "bg-accent-400"
                        : "bg-cream-200"
                    }`}
                    title={step}
                  />
                ))}
              </div>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
