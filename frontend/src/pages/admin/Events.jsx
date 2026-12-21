import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { Badge, Button, Card, Drawer, EmptyState, ErrorText, Input, Modal, Select, Spinner, Tabs } from "../../components/ui";

const EMPTY_FORM = { title: "", category: "Adoption day", date: "", location: "", capacity: "", requiredSkill: "Any" };

// Admin event management: card grid + detail drawer (registrations,
// volunteer assignments, attendance) + reminders and cancellation.
export default function AdminEvents() {
  const toast = useToast();
  const [events, setEvents] = useState(null);
  const [options, setOptions] = useState(null);
  const [form, setForm] = useState(null); // add/edit modal
  const [detail, setDetail] = useState(null); // drawer: {event, tab, registrations, recommended, users}
  const [assignForm, setAssignForm] = useState({ volunteerId: "", task: "" });
  const [registerId, setRegisterId] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([api.get("/api/events"), api.get("/api/options")])
      .then(([eventList, optionsData]) => {
        setEvents(eventList);
        setOptions(optionsData);
      })
      .catch((exception) => toast.error(exception.message));
  }, [toast]);

  if (!events || !options) return <Spinner />;

  async function openDetail(event) {
    const [registrations, recommended] = await Promise.all([
      api.get(`/api/events/${event.id}/registrations`),
      api.get(`/api/events/${event.id}/recommended-volunteers`),
    ]);
    setDetail({ event, tab: "Registrations", registrations, recommended, users: await api.get("/api/users") });
    setAssignForm({ volunteerId: "", task: "" });
    setRegisterId("");
  }

  async function refreshDetail(eventId) {
    const [event, registrations, recommended] = await Promise.all([
      api.get(`/api/events/${eventId}`),
      api.get(`/api/events/${eventId}/registrations`),
      api.get(`/api/events/${eventId}/recommended-volunteers`),
    ]);
    setDetail((current) => ({ ...current, event, registrations, recommended }));
    setEvents((current) => current.map((row) => (row.id === event.id ? event : row)));
  }

  async function save(event) {
    event.preventDefault();
    setError("");
    const body = { ...form, capacity: Number(form.capacity) };
    try {
      if (form.id) {
        const updated = await api.put(`/api/events/${form.id}`, body);
        setEvents((current) => current.map((row) => (row.id === updated.id ? updated : row)));
        toast.success(`Event "${updated.title}" updated. Registered users notified. 💌`);
      } else {
        const created = await api.post("/api/events", body);
        setEvents((current) => [...current, created]);
        toast.success(`Event "${created.title}" created.`);
      }
      setForm(null);
    } catch (exception) {
      setError(exception.message);
    }
  }

  async function cancelEvent(event) {
    if (!window.confirm(`Cancel "${event.title}"? Registered users will be notified.`)) return;
    try {
      await api.del(`/api/events/${event.id}`);
      setEvents((current) => current.filter((row) => row.id !== event.id));
      setDetail(null);
      toast.success("Event cancelled. Registered users were notified. 💌");
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  async function sendReminder(event) {
    try {
      await api.post(`/api/events/${event.id}/reminder`);
      toast.success("Reminders sent to all registered users. 💌");
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  async function register() {
    if (!registerId) return;
    try {
      const result = await api.post(`/api/events/${detail.event.id}/register`, { userId: Number(registerId) });
      await refreshDetail(detail.event.id);
      toast.success(`${result.userName} registered — ticket ${result.ticket} 🎟️`);
      setRegisterId("");
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  async function assign() {
    try {
      const result = await api.post(`/api/events/${detail.event.id}/assignments`, {
        volunteerId: Number(assignForm.volunteerId),
        task: assignForm.task,
      });
      await refreshDetail(detail.event.id);
      toast.success(`${result.volunteerName} assigned to "${result.task}".`);
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  async function markAttended(userId) {
    try {
      await api.post(`/api/events/${detail.event.id}/attendance`, { userId });
      await refreshDetail(detail.event.id);
      toast.success("Attendance marked.");
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  return (
    <div>
      <div className="mb-5 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-extrabold">🎪 Events</h1>
          <p className="text-sm text-stone-500">{events.length} events planned</p>
        </div>
        <Button onClick={() => { setError(""); setForm({ ...EMPTY_FORM }); }}>+ Create event</Button>
      </div>

      {events.length === 0 ? (
        <Card><EmptyState icon="🎪" title="No events yet" /></Card>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {events.map((event) => (
            <Card key={event.id} className="flex flex-col">
              <div className="flex items-start justify-between">
                <h3 className="font-extrabold">{event.title}</h3>
                {event.registeredUserIds.length >= event.capacity ? (
                  <span className="rounded-full bg-rose-100 px-2.5 py-0.5 text-xs font-bold text-rose-700">Full</span>
                ) : (
                  <span className="rounded-full bg-accent-100 px-2.5 py-0.5 text-xs font-bold text-accent-800">Open</span>
                )}
              </div>
              <p className="mt-1 text-sm text-stone-500">{event.category} · {event.date}</p>
              <p className="text-sm text-stone-500">📍 {event.location}</p>
              <p className="mt-2 text-xs font-bold text-stone-400">
                👥 {event.registeredUserIds.length}/{event.capacity} · attended {event.attendedUserIds.length} · needs: {event.requiredSkill}
              </p>
              <div className="mt-3 flex flex-wrap gap-1.5">
                <Button size="sm" variant="ghost" onClick={() => openDetail(event)}>Manage</Button>
                <Button size="sm" variant="ghost" onClick={() => { setError(""); setForm({ ...event, capacity: String(event.capacity) }); }}>Edit</Button>
                <Button size="sm" variant="subtle" onClick={() => sendReminder(event)}>Remind</Button>
                <Button size="sm" variant="danger" onClick={() => cancelEvent(event)}>Cancel</Button>
              </div>
            </Card>
          ))}
        </div>
      )}

      <Modal open={!!form} onClose={() => setForm(null)} title={form?.id ? `Edit ${form.title}` : "Create event"} wide>
        {form && (
          <form onSubmit={save} className="space-y-4">
            <Input label="Title" value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} required />
            <div className="grid grid-cols-2 gap-3">
              <Select label="Category" value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })}>
                {options.lookups["Event categories"].map((category) => <option key={category}>{category}</option>)}
              </Select>
              <Input label="Date (e.g. 2026-12-20)" value={form.date} onChange={(event) => setForm({ ...form, date: event.target.value })} required />
            </div>
            <div className="grid grid-cols-2 gap-3">
              <Input label="Location" value={form.location} onChange={(event) => setForm({ ...form, location: event.target.value })} required />
              <Input label="Capacity (1–10000)" type="number" min="1" max="10000" value={form.capacity} onChange={(event) => setForm({ ...form, capacity: event.target.value })} required />
            </div>
            <Select label="Volunteer skill needed" value={form.requiredSkill} onChange={(event) => setForm({ ...form, requiredSkill: event.target.value })}>
              {options.skills.map((skill) => <option key={skill}>{skill}</option>)}
            </Select>
            <ErrorText>{error}</ErrorText>
            <Button type="submit" className="w-full">{form.id ? "Save changes" : "Create event"}</Button>
          </form>
        )}
      </Modal>

      <Drawer open={!!detail} onClose={() => setDetail(null)} title={detail?.event?.title} wide>
        {detail && (
          <div className="space-y-4">
            <Tabs
              tabs={["Registrations", "Volunteers"]}
              active={detail.tab}
              onChange={(tab) => setDetail({ ...detail, tab })}
            />

            {detail.tab === "Registrations" && (
              <>
                <Card className="bg-cream-50">
                  <div className="flex items-end gap-2">
                    <div className="flex-1">
                      <Select label="Register a user" value={registerId} onChange={(event) => setRegisterId(event.target.value)}>
                        <option value="">Choose a user…</option>
                        {detail.users.map((user) => (
                          <option key={user.id} value={user.id}>#{user.id} {user.name} ({user.role})</option>
                        ))}
                      </Select>
                    </div>
                    <Button variant="secondary" onClick={register}>Register</Button>
                  </div>
                </Card>
                {detail.registrations.length === 0 ? (
                  <EmptyState icon="🎟️" title="Nobody registered yet" />
                ) : (
                  <ul className="space-y-2">
                    {detail.registrations.map((row) => (
                      <li key={row.userId} className="flex items-center justify-between rounded-xl bg-white px-4 py-2.5 ring-1 ring-cream-200">
                        <span className="text-sm">
                          <b>{row.name}</b> ({row.role})
                          <span className="ml-2 rounded bg-cream-100 px-1.5 py-0.5 font-mono text-xs">{row.ticket}</span>
                        </span>
                        {row.attended ? (
                          <Badge value="Approved" className="!bg-accent-100 !text-accent-800">attended ✓</Badge>
                        ) : (
                          <Button size="sm" variant="subtle" onClick={() => markAttended(row.userId)}>Mark attended</Button>
                        )}
                      </li>
                    ))}
                  </ul>
                )}
              </>
            )}

            {detail.tab === "Volunteers" && (
              <>
                <Card className="bg-cream-50">
                  <p className="mb-2 text-xs font-extrabold uppercase text-stone-500">
                    Skill needed: <b className="text-brand-600">{detail.recommended.requiredSkill}</b>
                  </p>
                  <div className="space-y-3">
                    <Select label="Volunteer" value={assignForm.volunteerId} onChange={(event) => setAssignForm({ ...assignForm, volunteerId: event.target.value })}>
                      <option value="">Choose a volunteer…</option>
                      <optgroup label="⭐ Recommended (matching skill)">
                        {detail.recommended.recommended.map((volunteer) => (
                          <option key={volunteer.id} value={volunteer.id}>#{volunteer.id} {volunteer.name} — {volunteer.skill}</option>
                        ))}
                      </optgroup>
                      <optgroup label="Other volunteers">
                        {detail.recommended.others.map((volunteer) => (
                          <option key={volunteer.id} value={volunteer.id}>#{volunteer.id} {volunteer.name} — {volunteer.skill}</option>
                        ))}
                      </optgroup>
                    </Select>
                    <Input label="Task" placeholder="e.g. walk the dogs, registration desk" value={assignForm.task} onChange={(event) => setAssignForm({ ...assignForm, task: event.target.value })} />
                    <Button variant="secondary" onClick={assign}>Assign volunteer</Button>
                  </div>
                </Card>
                {detail.event.assignments.length === 0 ? (
                  <EmptyState icon="🛠️" title="No volunteers assigned yet" />
                ) : (
                  <ul className="space-y-2">
                    {detail.event.assignments.map((assignment, index) => (
                      <li key={index} className="rounded-xl bg-white px-4 py-2.5 text-sm ring-1 ring-cream-200">
                        🛠️ <b>{detail.recommended.recommended.concat(detail.recommended.others).find((v) => v.id === assignment.volunteerId)?.name || `#${assignment.volunteerId}`}</b> → {assignment.task}
                      </li>
                    ))}
                  </ul>
                )}
              </>
            )}
          </div>
        )}
      </Drawer>
    </div>
  );
}
