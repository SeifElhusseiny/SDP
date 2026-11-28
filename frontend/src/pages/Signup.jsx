import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../api/client";
import { useAuth } from "../context/AuthContext";
import { Button, ErrorText, Input, Select } from "../components/ui";

// Public signup creates Adopter or Donor accounts only (FACTORY pattern:
// the role pickers are driven by the same factories the backend uses).
export default function Signup() {
  const { signup } = useAuth();
  const navigate = useNavigate();
  const [channels, setChannels] = useState([]);
  const [form, setForm] = useState({
    role: "Adopter",
    name: "",
    email: "",
    phone: "",
    password: "",
    homeType: "Apartment",
  });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    // The available notification channels come from the backend factories.
    api
      .get("/api/options")
      .catch(() => ({ channels: ["Email", "SMS", "Social media"] }))
      .then((options) => {
        setChannels(options.channels);
        setForm((current) => ({ ...current, channels: options.channels }));
      });
  }, []);

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function toggleChannel(channel) {
    setForm((current) => ({
      ...current,
      channels: current.channels.includes(channel)
        ? current.channels.filter((value) => value !== channel)
        : [...current.channels, channel],
    }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      await signup(form);
      navigate("/login");
    } catch (exception) {
      setError(exception.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center p-6">
      <div className="w-full max-w-md">
        <div className="mb-6 text-center">
          <span className="text-5xl">🐾</span>
          <h1 className="mt-2 text-2xl font-extrabold text-brand-600">Join PawKind</h1>
          <p className="text-sm text-stone-500">Create an adopter or donor account</p>
        </div>
        <form onSubmit={handleSubmit} className="space-y-4 rounded-2xl bg-white p-6 shadow-sm ring-1 ring-cream-200">
          <div>
            <label className="label">I want to</label>
            <div className="grid grid-cols-2 gap-2">
              {[
                { role: "Adopter", icon: "🏠", text: "Adopt a pet" },
                { role: "Donor", icon: "💛", text: "Support the shelter" },
              ].map((choice) => (
                <button
                  key={choice.role}
                  type="button"
                  onClick={() => update("role", choice.role)}
                  className={`rounded-xl px-3 py-3 text-sm font-bold ring-1 transition ${
                    form.role === choice.role
                      ? "bg-brand-500 text-white ring-brand-600"
                      : "bg-white text-stone-600 ring-stone-300 hover:bg-cream-100"
                  }`}
                >
                  {choice.icon} {choice.text}
                </button>
              ))}
            </div>
          </div>
          <Input label="Full name" value={form.name} onChange={(event) => update("name", event.target.value)} required />
          <Input label="Email" type="email" value={form.email} onChange={(event) => update("email", event.target.value)} required />
          <Input label="Phone" placeholder="01012345678" value={form.phone} onChange={(event) => update("phone", event.target.value)} required />
          {form.role === "Adopter" && (
            <Select label="Home type" value={form.homeType} onChange={(event) => update("homeType", event.target.value)}>
              {["Apartment", "House with garden", "Farm"].map((homeType) => (
                <option key={homeType}>{homeType}</option>
              ))}
            </Select>
          )}
          <Input
            label="Password (min 6 characters)"
            type="password"
            value={form.password}
            onChange={(event) => update("password", event.target.value)}
            required
          />
          <div>
            <label className="label">How should we notify you?</label>
            <div className="flex flex-wrap gap-2">
              {channels.map((channel) => (
                <button
                  key={channel}
                  type="button"
                  onClick={() => toggleChannel(channel)}
                  className={`rounded-full px-3 py-1.5 text-xs font-bold ring-1 transition ${
                    form.channels?.includes(channel)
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
          <Button type="submit" size="lg" className="w-full" disabled={busy}>
            {busy ? "Creating account…" : "Create my account"}
          </Button>
          <p className="text-center text-sm text-stone-500">
            Already have an account?{" "}
            <Link to="/login" className="font-bold text-brand-600 hover:underline">
              Log in
            </Link>
          </p>
        </form>
      </div>
    </div>
  );
}
