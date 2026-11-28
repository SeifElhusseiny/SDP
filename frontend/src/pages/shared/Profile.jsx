import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useAuth } from "../../context/AuthContext";
import { useToast } from "../../context/ToastContext";
import { Button, Card, ErrorText, Input, Select, Spinner } from "../../components/ui";

// Self-service profile settings, shared by every role.
export default function Profile() {
  const { user, refreshUser } = useAuth();
  const toast = useToast();
  const [options, setOptions] = useState(null);
  const [form, setForm] = useState(null);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    Promise.all([api.get("/api/options"), api.get(`/api/users/${user.id}`)])
      .then(([optionsData, userData]) => {
        setOptions(optionsData);
        setForm({
          name: userData.name,
          email: userData.email,
          phone: userData.phone,
          homeType: userData.homeType || "Apartment",
          channels: userData.channels,
        });
      })
      .catch((exception) => setError(exception.message));
  }, [user.id]);

  if (!form) return <Spinner />;
  if (error) return <ErrorText>{error}</ErrorText>;

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function toggleChannel(channel) {
    update(
      "channels",
      form.channels.includes(channel)
        ? form.channels.filter((value) => value !== channel)
        : [...form.channels, channel]
    );
  }

  async function save(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      await api.put("/api/me/profile", form);
      await refreshUser();
      toast.success("Profile settings saved.");
    } catch (exception) {
      setError(exception.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="mx-auto max-w-2xl">
      <h1 className="mb-1 text-2xl font-extrabold">🙂 My profile</h1>
      <p className="mb-5 text-sm text-stone-500">
        {user.role} · ID #{user.id}
        {user.totalDonated !== undefined && ` · Donated ${user.totalDonated} EGP`}
        {user.hoursWorked !== undefined && ` · ${user.hoursWorked} volunteer hours`}
      </p>
      <Card>
        <form onSubmit={save} className="space-y-4">
          <Input label="Full name" value={form.name} onChange={(event) => update("name", event.target.value)} />
          <Input label="Email" type="email" value={form.email} onChange={(event) => update("email", event.target.value)} />
          <Input label="Phone" value={form.phone} onChange={(event) => update("phone", event.target.value)} />
          {options?.homeTypes && (user.role === "Adopter" || form.homeType) && (
            <Select label="Home type" value={form.homeType} onChange={(event) => update("homeType", event.target.value)}>
              {options.homeTypes.map((homeType) => (
                <option key={homeType}>{homeType}</option>
              ))}
            </Select>
          )}
          <div>
            <label className="label">Notification channels</label>
            <div className="flex flex-wrap gap-2">
              {(options?.channels || []).map((channel) => (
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
          <Button type="submit" disabled={busy}>{busy ? "Saving…" : "Save changes"}</Button>
        </form>
      </Card>
    </div>
  );
}
