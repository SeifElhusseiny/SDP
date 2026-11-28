import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";
import { useAuth } from "../context/AuthContext";
import { AnimalCard } from "../components/AnimalCard";
import { Button, Card, Spinner } from "../components/ui";

// Public landing page: hero, live shelter stats and featured pets.
export default function Landing() {
  const { user } = useAuth();
  const [pets, setPets] = useState(null);

  useEffect(() => {
    api
      .get("/api/animals/available")
      .then(setPets)
      .catch(() => setPets([]));
  }, []);

  const dashboardPath = { Admin: "/admin", Adopter: "/adopter", Donor: "/donor", Volunteer: "/volunteer" }[user?.role];

  return (
    <div className="min-h-screen">
      <header className="flex items-center justify-between px-6 py-4 lg:px-10">
        <div className="flex items-center gap-2">
          <span className="text-3xl">🐾</span>
          <span className="text-xl font-extrabold text-brand-600">PawKind Shelter</span>
        </div>
        <nav className="flex items-center gap-2">
          {user ? (
            <Link to={dashboardPath || "/login"}>
              <Button variant="subtle">Go to my dashboard →</Button>
            </Link>
          ) : (
            <>
              <Link to="/login">
                <Button variant="ghost">Log in</Button>
              </Link>
              <Link to="/signup">
                <Button>Sign up</Button>
              </Link>
            </>
          )}
        </nav>
      </header>

      <section className="mx-auto max-w-5xl px-6 pb-10 pt-8 text-center lg:pt-16">
        <p className="text-sm font-extrabold uppercase tracking-widest text-accent-600">
          Every paw deserves a home
        </p>
        <h1 className="mx-auto mt-3 max-w-2xl text-4xl font-extrabold leading-tight lg:text-5xl">
          Adopt a friend.
          <br />
          <span className="text-brand-500">Change a life today.</span>
        </h1>
        <p className="mx-auto mt-4 max-w-xl text-stone-500">
          PawKind connects loving families with rescued dogs, cats, rabbits and birds — and lets
          donors and volunteers support the shelter every day.
        </p>
        <div className="mt-7 flex flex-wrap items-center justify-center gap-3">
          <Link to="/signup">
            <Button size="lg">🐾 I want to adopt</Button>
          </Link>
          <Link to="/signup">
            <Button size="lg" variant="secondary">
              💛 I want to donate
            </Button>
          </Link>
        </div>
      </section>

      <section className="mx-auto max-w-5xl px-6 pb-16">
        <h2 className="mb-4 text-xl font-extrabold">✨ Friends waiting for a home</h2>
        {pets === null ? (
          <Spinner label="Fetching our friends…" />
        ) : pets.length === 0 ? (
          <Card>All our animals have found homes — check back soon!</Card>
        ) : (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {pets.slice(0, 8).map((animal) => (
              <AnimalCard key={animal.id} animal={animal} />
            ))}
          </div>
        )}
      </section>

      <footer className="border-t border-cream-200 py-6 text-center text-sm font-semibold text-stone-400">
        🐾 PawKind Shelter — a Java design-patterns project (Singleton · Factory · Strategy ·
        Decorator · Observer · MVC)
      </footer>
    </div>
  );
}
