import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { Button, ErrorText, Input, Select } from "../components/ui";

const LOGIN_ROLES = ["", "Admin", "Volunteer", "Adopter", "Donor"];

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [role, setRole] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      const user = await login(email, password, role);
      navigate(user.landingRoute || "/");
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
          <h1 className="mt-2 text-2xl font-extrabold text-brand-600">Welcome back</h1>
          <p className="text-sm text-stone-500">Log in to your PawKind account</p>
        </div>
        <form onSubmit={handleSubmit} className="space-y-4 rounded-2xl bg-white p-6 shadow-sm ring-1 ring-cream-200">
          <Select label="Role (optional)" value={role} onChange={(event) => setRole(event.target.value)}>
            {LOGIN_ROLES.map((option) => (
              <option key={option || "auto"} value={option}>
                {option || "Detect from account"}
              </option>
            ))}
          </Select>
          <Input
            label="Email"
            type="email"
            placeholder="you@example.com"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            required
            autoFocus
          />
          <Input
            label="Password"
            type="password"
            placeholder="••••••••"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            required
          />
          <ErrorText>{error}</ErrorText>
          <Button type="submit" size="lg" className="w-full" disabled={busy}>
            {busy ? "Logging in…" : "Log in"}
          </Button>
          <p className="text-center text-sm text-stone-500">
            New here?{" "}
            <Link to="/signup" className="font-bold text-brand-600 hover:underline">
              Create an account
            </Link>
          </p>
        </form>
        <p className="mt-4 text-center text-xs text-stone-400">
          Demo accounts use the password <b>demo1234</b> — e.g. ahmed@shelter.org (Admin)
        </p>
      </div>
    </div>
  );
}
