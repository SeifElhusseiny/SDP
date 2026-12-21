import { useEffect } from "react";

// ---------- Button ----------
export function Button({ variant = "primary", size = "md", className = "", ...props }) {
  const base =
    "inline-flex items-center justify-center gap-1.5 rounded-xl font-bold transition focus:outline-none focus:ring-2 disabled:opacity-50 disabled:cursor-not-allowed";
  const variants = {
    primary: "bg-brand-500 text-white hover:bg-brand-600 focus:ring-brand-300 shadow-sm",
    secondary: "bg-accent-500 text-white hover:bg-accent-600 focus:ring-accent-300 shadow-sm",
    ghost: "bg-white text-stone-700 ring-1 ring-stone-300 hover:bg-cream-100 focus:ring-brand-200",
    danger: "bg-rose-500 text-white hover:bg-rose-600 focus:ring-rose-300 shadow-sm",
    subtle: "bg-brand-100 text-brand-700 hover:bg-brand-200 focus:ring-brand-300",
  };
  const sizes = {
    sm: "px-3 py-1.5 text-xs",
    md: "px-4 py-2 text-sm",
    lg: "px-6 py-3 text-base",
  };
  return <button className={`${base} ${variants[variant]} ${sizes[size]} ${className}`} {...props} />;
}

// ---------- Card ----------
export function Card({ className = "", children }) {
  return (
    <div className={`rounded-2xl bg-white p-5 shadow-sm ring-1 ring-cream-200 ${className}`}>{children}</div>
  );
}

// ---------- Badges ----------
const BADGE_STYLES = {
  Available: "bg-accent-100 text-accent-800",
  Adopted: "bg-brand-100 text-brand-800",
  "Under treatment": "bg-sky-100 text-sky-800",
  Healthy: "bg-accent-100 text-accent-800",
  Sick: "bg-rose-100 text-rose-700",
  Injured: "bg-amber-100 text-amber-800",
  Recovering: "bg-sky-100 text-sky-800",
  Pending: "bg-amber-100 text-amber-800",
  Approved: "bg-accent-100 text-accent-800",
  Completed: "bg-violet-100 text-violet-800",
  Rejected: "bg-rose-100 text-rose-700",
};

export function Badge({ value, className = "" }) {
  const style = BADGE_STYLES[value] || "bg-stone-100 text-stone-700";
  return (
    <span className={`inline-block rounded-full px-2.5 py-0.5 text-xs font-bold ${style} ${className}`}>
      {value}
    </span>
  );
}

// ---------- StatCard ----------
export function StatCard({ icon, value, label, tone = "brand" }) {
  const tones = {
    brand: "bg-brand-100 text-brand-700",
    accent: "bg-accent-100 text-accent-700",
    sky: "bg-sky-100 text-sky-700",
    violet: "bg-violet-100 text-violet-700",
  };
  return (
    <Card className="flex items-center gap-4">
      <div className={`flex h-12 w-12 items-center justify-center rounded-2xl text-2xl ${tones[tone]}`}>
        {icon}
      </div>
      <div>
        <div className="text-2xl font-extrabold leading-tight">{value}</div>
        <div className="text-xs font-bold uppercase tracking-wide text-stone-500">{label}</div>
      </div>
    </Card>
  );
}

// ---------- Modal ----------
export function Modal({ open, onClose, title, children, wide = false }) {
  useEffect(() => {
    if (!open) return;
    const handler = (event) => event.key === "Escape" && onClose?.();
    window.addEventListener("keydown", handler);
    return () => window.removeEventListener("keydown", handler);
  }, [open, onClose]);

  if (!open) return null;
  return (
    <div className="fixed inset-0 z-40 flex items-center justify-center p-4">
      <div className="absolute inset-0 bg-stone-900/40" onClick={onClose} />
      <div
        className={`relative max-h-[90vh] w-full overflow-y-auto rounded-2xl bg-white p-6 shadow-2xl ${
          wide ? "max-w-3xl" : "max-w-lg"
        }`}
      >
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-lg font-extrabold">{title}</h2>
          <button onClick={onClose} className="rounded-lg px-2 py-1 text-stone-400 hover:bg-cream-200">
            ✕
          </button>
        </div>
        {children}
      </div>
    </div>
  );
}

// ---------- Drawer (side panel for forms/details) ----------
export function Drawer({ open, onClose, title, children, wide = false }) {
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-40">
      <div className="absolute inset-0 bg-stone-900/40" onClick={onClose} />
      <div
        className={`absolute right-0 top-0 h-full w-full overflow-y-auto bg-white shadow-2xl ${
          wide ? "max-w-2xl" : "max-w-md"
        }`}
      >
        <div className="sticky top-0 flex items-center justify-between border-b border-cream-200 bg-white px-6 py-4">
          <h2 className="text-lg font-extrabold">{title}</h2>
          <button onClick={onClose} className="rounded-lg px-2 py-1 text-stone-400 hover:bg-cream-200">
            ✕
          </button>
        </div>
        <div className="px-6 py-5">{children}</div>
      </div>
    </div>
  );
}

// ---------- Form fields ----------
export function Field({ label, error, children }) {
  return (
    <div>
      <label className="label">{label}</label>
      {children}
      {error && <p className="mt-1 text-xs font-semibold text-rose-600">{error}</p>}
    </div>
  );
}

export function Input({ label, error, ...props }) {
  return (
    <Field label={label} error={error}>
      <input className="field" {...props} />
    </Field>
  );
}

export function Select({ label, error, children, ...props }) {
  return (
    <Field label={label} error={error}>
      <select className="field" {...props}>
        {children}
      </select>
    </Field>
  );
}

export function Textarea({ label, error, ...props }) {
  return (
    <Field label={label} error={error}>
      <textarea className="field" rows={4} {...props} />
    </Field>
  );
}

// ---------- Tabs ----------
export function Tabs({ tabs, active, onChange }) {
  return (
    <div className="flex flex-wrap gap-1 rounded-xl bg-cream-200 p-1">
      {tabs.map((tab) => (
        <button
          key={tab}
          onClick={() => onChange(tab)}
          className={`rounded-lg px-3.5 py-1.5 text-sm font-bold transition ${
            active === tab ? "bg-white text-brand-600 shadow-sm" : "text-stone-500 hover:text-stone-700"
          }`}
        >
          {tab}
        </button>
      ))}
    </div>
  );
}

// ---------- Misc ----------
export function Spinner({ label = "Loading…" }) {
  return (
    <div className="flex items-center justify-center gap-2 py-10 text-sm font-semibold text-stone-400">
      <span className="h-4 w-4 animate-spin rounded-full border-2 border-brand-400 border-t-transparent" />
      {label}
    </div>
  );
}

export function EmptyState({ icon = "🐾", title, hint }) {
  return (
    <div className="py-12 text-center">
      <div className="text-4xl">{icon}</div>
      <p className="mt-2 font-bold text-stone-600">{title}</p>
      {hint && <p className="mt-1 text-sm text-stone-400">{hint}</p>}
    </div>
  );
}

export function ErrorText({ children }) {
  if (!children) return null;
  return (
    <p className="rounded-xl bg-rose-50 px-3 py-2 text-sm font-semibold text-rose-600 ring-1 ring-rose-200">
      {children}
    </p>
  );
}
