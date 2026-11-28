import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../../api/client";
import { useAuth } from "../../context/AuthContext";
import { useToast } from "../../context/ToastContext";
import { Badge, Button, Card, EmptyState, Spinner } from "../../components/ui";

// The volunteer's assigned events and the events they can register for.
export default function VolunteerHome() {
  const { user } = useAuth();
  const toast = useToast();
  const [events, setEvents] = useState(null);
  const [mine, setMine] = useState(null);

  useEffect(() => {
    api.get("/api/events").then((all) => {
      setEvents(all);
      const assignedIds = new Set(
        all.filter((event) => event.assignments.some((assignment) => assignment.volunteerId === user.id)).map((event) => event.id)
      );
      setMine(all.filter((event) => assignedIds.has(event.id) || event.registeredUserIds.includes(user.id)));
    });
  }, [user.id]);

  if (!events || !mine) return <Spinner />;

  async function register(event) {
    try {
      const result = await api.post(`/api/events/${event.id}/register`);
      toast.success(`Registered! Your ticket is ${result.ticket} 🎟️`);
      window.location.reload();
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  function taskAt(event) {
    const assignment = event.assignments.find((assignment) => assignment.volunteerId === user.id);
    return assignment?.task;
  }

  return (
    <div>
      <h1 className="mb-1 text-2xl font-extrabold">🎪 My events</h1>
      <p className="mb-6 text-sm text-stone-500">Your assignments and registrations</p>

      {mine.length === 0 ? (
        <Card className="mb-6">
          <EmptyState icon="🎪" title="Nothing assigned yet" hint="Register for an event below." />
        </Card>
      ) : (
        <div className="mb-8 space-y-3">
          {mine.map((event) => (
            <Card key={event.id} className="!p-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div>
                  <p className="font-extrabold">{event.title}</p>
                  <p className="text-xs text-stone-400">{event.category} · {event.date} · 📍 {event.location}</p>
                </div>
                <div className="flex items-center gap-2">
                  {taskAt(event) && <Badge value={taskAt(event)} className="!bg-brand-100 !text-brand-800">🛠 {taskAt(event)}</Badge>}
                  {event.registeredUserIds.includes(user.id) ? (
                    <span className="font-mono text-xs text-stone-500">🎟 {`EVT${event.id}-U${user.id}`}</span>
                  ) : (
                    <Button size="sm" variant="secondary" onClick={() => register(event)}>Register too</Button>
                  )}
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      <h2 className="mb-3 text-xl font-extrabold">📅 Open events</h2>
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {events
          .filter((event) => !event.registeredUserIds.includes(user.id))
          .map((event) => (
            <Card key={event.id}>
              <h3 className="font-extrabold">{event.title}</h3>
              <p className="mt-1 text-sm text-stone-500">{event.date} · 📍 {event.location}</p>
              <p className="mt-1 text-xs font-bold text-stone-400">
                {event.registeredUserIds.length}/{event.capacity} · needs: {event.requiredSkill}
              </p>
              <div className="mt-3">
                <Button size="sm" onClick={() => register(event)}>🎟 Register</Button>
              </div>
            </Card>
          ))}
      </div>
    </div>
  );
}
