import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer } from "recharts";
import { api } from "../../api/client";
import { Badge, Button, Card, EmptyState, Spinner, StatCard } from "../../components/ui";

// Admin overview: stat cards, the pending-adoption queue and a donation chart.
export default function AdminHome() {
  const [data, setData] = useState(null);

  useEffect(() => {
    Promise.all([api.get("/api/reports"), api.get("/api/adoptions"), api.get("/api/events")])
      .then(([report, adoptions, events]) => setData({ report, adoptions, events }))
      .catch(() => setData({ report: null, adoptions: [], events: [] }));
  }, []);

  if (!data) return <Spinner />;

  const { report, adoptions, events } = data;
  if (!report) return <EmptyState title="Could not load the dashboard" />;

  const pending = adoptions.filter((request) => request.status === "Pending");
  const donationChart = Object.entries(report.donations.byType || {}).map(([type, amount]) => ({
    type,
    amount,
  }));

  return (
    <div>
      <h1 className="mb-1 text-2xl font-extrabold">🏠 Dashboard</h1>
      <p className="mb-6 text-sm text-stone-500">A quick look at the shelter today</p>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard icon="🐾" value={report.animals.total} label="Animals" tone="brand" />
        <StatCard icon="🏠" value={report.adoptions.approved} label="Adopted" tone="accent" />
        <StatCard icon="💛" value={`${report.donations.moneyTotal} EGP`} label="Money donated" tone="sky" />
        <StatCard icon="⏱️" value={report.volunteers.totalHours} label="Volunteer hours" tone="violet" />
      </div>

      <div className="mt-6 grid gap-4 lg:grid-cols-2">
        <Card>
          <div className="mb-3 flex items-center justify-between">
            <h2 className="font-extrabold">⏳ Pending adoptions ({pending.length})</h2>
            <Link to="/admin/adoptions">
              <Button variant="ghost" size="sm">View all</Button>
            </Link>
          </div>
          {pending.length === 0 ? (
            <EmptyState icon="🎉" title="No pending requests" hint="All adoption requests are handled." />
          ) : (
            <ul className="space-y-2">
              {pending.map((request) => (
                <li key={request.id} className="flex items-center justify-between rounded-xl bg-cream-100 px-4 py-2.5 ring-1 ring-cream-200">
                  <span>
                    <b>{request.adopterName}</b> wants to adopt <b>{request.animalName}</b>
                    <span className="ml-2 text-xs text-stone-400">({request.package.cost} EGP)</span>
                  </span>
                  <Badge value={request.status} />
                </li>
              ))}
            </ul>
          )}
        </Card>

        <Card>
          <h2 className="mb-3 font-extrabold">📅 Upcoming events ({events.length})</h2>
          {events.length === 0 ? (
            <EmptyState icon="📅" title="No events yet" hint="Create one from the Events page." />
          ) : (
            <ul className="space-y-2">
              {events.slice(0, 4).map((event) => (
                <li key={event.id} className="flex items-center justify-between rounded-xl bg-cream-100 px-4 py-2.5 ring-1 ring-cream-200">
                  <span>
                    <b>{event.title}</b>
                    <span className="ml-2 text-xs text-stone-400">{event.date} · {event.location}</span>
                  </span>
                  <span className="text-xs font-bold text-stone-500">
                    {event.registeredUserIds.length}/{event.capacity}
                  </span>
                </li>
              ))}
            </ul>
          )}
        </Card>
      </div>

      <Card className="mt-6">
        <h2 className="mb-3 font-extrabold">💛 Donations by type</h2>
        {donationChart.length === 0 ? (
          <EmptyState icon="💛" title="No donations yet" />
        ) : (
          <div className="h-56">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={donationChart}>
                <XAxis dataKey="type" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip formatter={(value) => [`${value} EGP`, "Amount"]} />
                <Bar dataKey="amount" fill="#f97316" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        )}
      </Card>
    </div>
  );
}
