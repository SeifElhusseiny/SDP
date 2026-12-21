import { useEffect, useState } from "react";
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, Legend } from "recharts";
import { api } from "../../api/client";
import { Card, EmptyState, Spinner, StatCard } from "../../components/ui";

const PIE_COLORS = ["#f97316", "#14b8a6", "#38bdf8", "#a78bfa", "#fb7185", "#facc15"];

// The shelter impact report, visualised.
export default function AdminReports() {
  const [report, setReport] = useState(null);

  useEffect(() => {
    api.get("/api/reports").then(setReport).catch(() => setReport(null));
  }, []);

  if (!report) return <Spinner />;

  const animalData = [
    { name: "Available", value: report.animals.available },
    { name: "Under treatment", value: report.animals.underTreatment },
    { name: "Adopted", value: report.animals.adopted },
  ];
  const donationData = Object.entries(report.donations.byType || {}).map(([type, amount]) => ({
    name: type,
    amount,
  }));
  const careData = Object.entries(report.care.quantityByItem || {}).map(([item, quantity]) => ({
    name: item,
    quantity,
  }));
  const availableBySpeciesData = Object.entries(report.availableBySpecies || {}).map(([species, count]) => ({
    name: species,
    count,
  }));

  return (
    <div>
      <h1 className="mb-1 text-2xl font-extrabold">📈 Reports</h1>
      <p className="mb-6 text-sm text-stone-500">Monitoring and evaluating the shelter's impact</p>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard icon="🐾" value={report.animals.total} label="Animals" tone="brand" />
        <StatCard icon="❤️" value={`${report.adoptions.approved + (report.adoptions.completed || 0)}/${report.adoptions.total}`} label="Adoptions approved" tone="accent" />
        <StatCard icon="💛" value={`${report.donations.moneyTotal} EGP`} label="Money donations" tone="sky" />
        <StatCard icon="⏱️" value={report.volunteers.totalHours} label="Volunteer hours" tone="violet" />
      </div>

      <div className="mt-6 grid gap-4 lg:grid-cols-2">
        <Card>
          <h2 className="mb-3 font-extrabold">🐾 Animals by status</h2>
          {report.animals.total === 0 ? (
            <EmptyState icon="🐾" title="No animals yet" />
          ) : (
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie data={animalData} dataKey="value" nameKey="name" innerRadius={55} outerRadius={85} paddingAngle={3}>
                    {animalData.map((entry, index) => <Cell key={entry.name} fill={PIE_COLORS[index % PIE_COLORS.length]} />)}
                  </Pie>
                  <Legend />
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>

        <Card>
          <h2 className="mb-3 font-extrabold">💛 Donations by type (EGP)</h2>
          {donationData.length === 0 ? (
            <EmptyState icon="💛" title="No donations yet" />
          ) : (
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={donationData}>
                  <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                  <YAxis tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Bar dataKey="amount" fill="#f97316" radius={[8, 8, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>

        <Card>
          <h2 className="mb-3 font-extrabold">🩺 Care given (quantity per item)</h2>
          {careData.length === 0 ? (
            <EmptyState icon="🩺" title="No care records yet" />
          ) : (
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={careData}>
                  <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                  <YAxis tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Bar dataKey="quantity" fill="#14b8a6" radius={[8, 8, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>

        <Card>
          <h2 className="mb-3 font-extrabold">🐶 Available animals by species</h2>
          {availableBySpeciesData.length === 0 ? (
            <EmptyState icon="🐾" title="No available animals yet" />
          ) : (
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={availableBySpeciesData}>
                  <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                  <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Bar dataKey="count" fill="#8b5cf6" radius={[8, 8, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>

        <Card>
          <h2 className="mb-3 font-extrabold">📊 Key numbers</h2>
          <ul className="space-y-2 text-sm">
            <li className="flex justify-between rounded-xl bg-cream-100 px-4 py-2.5">
              <span>🎪 Events</span>
              <b>{report.events.count} events · {report.events.registrations} registrations · {report.events.attended} attended</b>
            </li>
            <li className="flex justify-between rounded-xl bg-cream-100 px-4 py-2.5">
              <span>📅 Attendance rate</span>
              <b>{report.events.attendanceRate === null ? "—" : `${Math.round(report.events.attendanceRate)}%`}</b>
            </li>
            <li className="flex justify-between rounded-xl bg-cream-100 px-4 py-2.5">
              <span>❤️ Adoption fees collected</span>
              <b className="text-brand-600">{report.adoptions.feesCollected} EGP</b>
            </li>
            <li className="flex justify-between rounded-xl bg-cream-100 px-4 py-2.5">
              <span>🎁 In-kind donations (estimated)</span>
              <b>{report.donations.inKindTotal} EGP</b>
            </li>
            <li className="flex justify-between rounded-xl bg-cream-100 px-4 py-2.5">
              <span>👥 Volunteers</span>
              <b>{report.volunteers.count} · {report.volunteers.totalHours} h total</b>
            </li>
            <li className="flex justify-between rounded-xl bg-cream-100 px-4 py-2.5">
              <span>🩺 Care records</span>
              <b>{report.care.recordCount}</b>
            </li>
          </ul>
        </Card>
      </div>
    </div>
  );
}
