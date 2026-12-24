import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { Button, Card, EmptyState, ErrorText, Input, Modal, Select, Spinner, Tabs } from "../../components/ui";

const EMPTY_FORM = { role: "Adopter", name: "", email: "", phone: "", password: "", channels: ["Email"], skill: "", availability: "", homeType: "Apartment" };

// Admin user management: role tabs, search, add/edit modal, guarded deletes.
export default function AdminUsers() {
  const toast = useToast();
  const [users, setUsers] = useState(null);
  const [options, setOptions] = useState(null);
  const [tab, setTab] = useState("All");
  const [search, setSearch] = useState("");
  const [modal, setModal] = useState(null); // {mode, form}
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([api.get("/api/users"), api.get("/api/options")])
      .then(([userList, optionsData]) => {
        setUsers(userList);
        setOptions(optionsData);
      })
      .catch((exception) => toast.error(exception.message));
  }, [toast]);

  if (!users || !options) return <Spinner />;

  const visible = users
    .filter((user) => tab === "All" || user.role === tab)
    .filter((user) => `${user.name} ${user.email}`.toLowerCase().includes(search.toLowerCase()));

  function openAdd() {
    setError("");
    const defaultSkill = options.lookups["Volunteer skills"]?.[0] || "";
    setModal({ mode: "add", form: { ...EMPTY_FORM, skill: defaultSkill } });
  }

  function openEdit(user) {
    setError("");
    setModal({ mode: "edit", form: { ...user, password: "", channels: [...user.channels] } });
  }

  function update(field, value) {
    setModal((current) => {
      const next = { ...current.form, [field]: value };
      if (field === "role" && value === "Volunteer" && !next.skill) {
        next.skill = options.lookups["Volunteer skills"]?.[0] || "";
      }
      return { ...current, form: next };
    });
  }

  function toggleChannel(channel) {
    const channels = modal.form.channels.includes(channel)
      ? modal.form.channels.filter((value) => value !== channel)
      : [...modal.form.channels, channel];
    update("channels", channels);
  }

  async function save(event) {
    event.preventDefault();
    setError("");
    const body = { ...modal.form };
    if (modal.mode === "edit") {
      delete body.role;
      if (!body.password) delete body.password;
    }
    try {
      if (modal.mode === "add") {
        const created = await api.post("/api/users", body);
        setUsers((current) => [...current, created]);
        toast.success(`${created.name} (${created.role}) added.`);
      } else {
        const updated = await api.put(`/api/users/${modal.form.id}`, body);
        setUsers((current) => current.map((user) => (user.id === updated.id ? updated : user)));
        toast.success(`${updated.name} updated.`);
      }
      setModal(null);
    } catch (exception) {
      setError(exception.message);
    }
  }

  async function destroy() {
    try {
      await api.del(`/api/users/${deleteTarget.id}`);
      setUsers((current) => current.filter((user) => user.id !== deleteTarget.id));
      toast.success(`${deleteTarget.name} deleted.`);
    } catch (exception) {
      toast.error(exception.message);
    } finally {
      setDeleteTarget(null);
    }
  }

  const form = modal?.form;

  return (
    <div>
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold">👥 Users</h1>
          <p className="text-sm text-stone-500">Manage admins, volunteers, adopters and donors</p>
        </div>
        <div className="flex gap-2">
          <input className="field w-56" placeholder="Search name or email…" value={search} onChange={(event) => setSearch(event.target.value)} />
          <Button onClick={openAdd}>+ Add user</Button>
        </div>
      </div>

      <div className="mb-4">
        <Tabs tabs={["All", "Admin", "Volunteer", "Adopter", "Donor"]} active={tab} onChange={setTab} />
      </div>

      {visible.length === 0 ? (
        <Card><EmptyState icon="👥" title="No users match" /></Card>
      ) : (
        <div className="overflow-x-auto rounded-2xl bg-white ring-1 ring-cream-200">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-cream-200 bg-cream-50 text-left text-xs font-extrabold uppercase tracking-wide text-stone-500">
                <th className="px-4 py-3">ID</th>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">Phone</th>
                <th className="px-4 py-3">Channels</th>
                <th className="px-4 py-3">Details</th>
                <th className="px-4 py-3"></th>
              </tr>
            </thead>
            <tbody>
              {visible.map((user) => (
                <tr key={user.id} className="border-b border-cream-100 last:border-0 hover:bg-cream-50">
                  <td className="px-4 py-3 font-bold">#{user.id}</td>
                  <td className="px-4 py-3 font-bold">{user.name}</td>
                  <td className="px-4 py-3">{user.role}</td>
                  <td className="px-4 py-3 text-stone-500">{user.email}</td>
                  <td className="px-4 py-3 text-stone-500">{user.phone}</td>
                  <td className="px-4 py-3 text-xs text-accent-700 font-bold">{user.channels.join(", ")}</td>
                  <td className="px-4 py-3 text-xs text-stone-500">
                    {user.skill && `🛠 ${user.skill} (${user.availability})`}
                    {user.homeType && `🏠 ${user.homeType}`}
                    {user.totalDonated !== undefined && `💛 ${user.totalDonated} EGP`}
                    {user.hoursWorked !== undefined && `⏱ ${user.hoursWorked} h`}
                  </td>
                  <td className="px-4 py-3">
                    <div className="flex justify-end gap-1.5">
                      <Button size="sm" variant="ghost" onClick={() => openEdit(user)}>Edit</Button>
                      <Button size="sm" variant="danger" onClick={() => setDeleteTarget(user)}>Delete</Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal open={!!modal} onClose={() => setModal(null)} title={modal?.mode === "add" ? "Add a user" : `Edit ${form?.name}`} wide>
        {form && (
          <form onSubmit={save} className="space-y-4">
            {modal.mode === "add" && (
              <Select label="Role" value={form.role} onChange={(event) => update("role", event.target.value)}>
                {options.roles.map((role) => <option key={role}>{role}</option>)}
              </Select>
            )}
            <Input label="Name" value={form.name} onChange={(event) => update("name", event.target.value)} required />
            <div className="grid grid-cols-2 gap-3">
              <Input label="Email" type="email" value={form.email} onChange={(event) => update("email", event.target.value)} required />
              <Input label="Phone" value={form.phone} onChange={(event) => update("phone", event.target.value)} required />
            </div>
            <Input
              label={modal.mode === "add" ? "Password (min 6, optional)" : "New password (leave empty to keep)"}
              type="password"
              value={form.password}
              onChange={(event) => update("password", event.target.value)}
            />
            {form.role === "Volunteer" && (
              <div className="grid grid-cols-2 gap-3">
                <Select label="Skill" value={form.skill || options.lookups["Volunteer skills"][0]} onChange={(event) => update("skill", event.target.value)}>
                  {options.lookups["Volunteer skills"].map((skill) => <option key={skill}>{skill}</option>)}
                </Select>
                <Input label="Availability" placeholder="e.g. weekends" value={form.availability || ""} onChange={(event) => update("availability", event.target.value)} />
              </div>
            )}
            {form.role === "Adopter" && (
              <Select label="Home type" value={form.homeType || "Apartment"} onChange={(event) => update("homeType", event.target.value)}>
                {options.homeTypes.map((homeType) => <option key={homeType}>{homeType}</option>)}
              </Select>
            )}
            <div>
              <label className="label">Notification channels</label>
              <div className="flex flex-wrap gap-2">
                {options.channels.map((channel) => (
                  <button
                    key={channel}
                    type="button"
                    onClick={() => toggleChannel(channel)}
                    className={`rounded-full px-3 py-1.5 text-xs font-bold ring-1 transition ${
                      form.channels.includes(channel)
                        ? "bg-accent-500 text-white ring-accent-600"
                        : "bg-white text-stone-500 ring-stone-300 hover:bg-accent-50"
                    }`}
                  >
                    {channel}
                  </button>
                ))}
              </div>
            </div>
            <ErrorText>{error}</ErrorText>
            <Button type="submit" className="w-full">{modal.mode === "add" ? "Create user" : "Save changes"}</Button>
          </form>
        )}
      </Modal>

      <Modal open={!!deleteTarget} onClose={() => setDeleteTarget(null)} title="Delete user?">
        <p className="text-sm text-stone-600">
          Really delete <b>{deleteTarget?.name}</b>? Users with donation records or adoption requests
          cannot be deleted.
        </p>
        <div className="mt-5 flex justify-end gap-2">
          <Button variant="ghost" onClick={() => setDeleteTarget(null)}>Cancel</Button>
          <Button variant="danger" onClick={destroy}>Delete</Button>
        </div>
      </Modal>
    </div>
  );
}
