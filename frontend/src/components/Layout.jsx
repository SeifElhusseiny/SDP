import { NavLink, Outlet, useNavigate, Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

// Sidebar menu per role.
const MENUS = {
  Admin: [
    { to: "/admin", icon: "🏠", label: "Dashboard", end: true },
    { to: "/admin/animals", icon: "🐶", label: "Animals" },
    { to: "/admin/users", icon: "👥", label: "Users" },
    { to: "/admin/adoptions", icon: "❤️", label: "Adoptions" },
    { to: "/admin/donations", icon: "💛", label: "Donations" },
    { to: "/admin/events", icon: "🎪", label: "Events" },
    { to: "/admin/lookups", icon: "⚙️", label: "Lookup tables" },
    { to: "/admin/communication", icon: "💬", label: "Communication" },
    { to: "/admin/reports", icon: "📈", label: "Reports" },
    { to: "/notifications", icon: "🔔", label: "Notifications" },
  ],
  Adopter: [
    { to: "/adopter", icon: "🔍", label: "Browse pets", end: true },
    { to: "/adopter/requests", icon: "📋", label: "My requests" },
    { to: "/profile", icon: "🙂", label: "My profile" },
    { to: "/notifications", icon: "🔔", label: "Notifications" },
  ],
  Donor: [
    { to: "/donor", icon: "💛", label: "Donate", end: true },
    { to: "/donor/donations", icon: "🧾", label: "My donations" },
    { to: "/profile", icon: "🙂", label: "My profile" },
    { to: "/notifications", icon: "🔔", label: "Notifications" },
  ],
  Volunteer: [
    { to: "/volunteer", icon: "🎪", label: "My events", end: true },
    { to: "/volunteer/animals", icon: "🐶", label: "Animals & care" },
    { to: "/volunteer/hours", icon: "⏱️", label: "Hours & certificate" },
    { to: "/profile", icon: "🙂", label: "My profile" },
    { to: "/notifications", icon: "🔔", label: "Notifications" },
  ],
};

const ROLE_TAGLINES = {
  Admin: "Shelter administrator",
  Adopter: "Looking for a friend",
  Donor: "Supporting the shelter",
  Volunteer: "Helping paws",
};

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const menu = MENUS[user?.role] || [];
  const notificationCount =
    (user?.inAppNotifications?.length || 0) +
    (user?.emailNotifications?.length || 0) +
    (user?.phoneNotifications?.length || 0) +
    (user?.socialMediaNotifications?.length || 0);

  async function handleLogout() {
    await logout();
    navigate("/");
  }

  return (
    <div className="flex min-h-screen">
      <aside className="flex w-60 shrink-0 flex-col border-r border-cream-200 bg-white">
        <Link to="/" className="flex items-center gap-2 border-b border-cream-200 px-5 py-4">
          <span className="text-2xl">🐾</span>
          <span className="text-lg font-extrabold text-brand-600">PawKind</span>
        </Link>
        <div className="border-b border-cream-200 px-5 py-3">
          <p className="font-extrabold">{user?.name}</p>
          <p className="text-xs font-semibold text-stone-400">{ROLE_TAGLINES[user?.role]}</p>
        </div>
        <nav className="flex-1 space-y-1 p-3">
          {menu.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) =>
                `flex items-center justify-between gap-2 rounded-xl px-3 py-2 text-sm font-bold transition ${
                  isActive ? "bg-brand-500 text-white shadow-sm" : "text-stone-600 hover:bg-cream-100"
                }`
              }
            >
              {({ isActive }) => (
                <>
                  <span className="flex items-center gap-2.5">
                    <span>{item.icon}</span>
                    {item.label}
                  </span>
                  {item.to === "/notifications" && notificationCount > 0 && (
                    <span
                      className={`rounded-full px-2 py-0.5 text-xs font-extrabold ${
                        isActive ? "bg-white/20 text-white" : "bg-brand-100 text-brand-700"
                      }`}
                    >
                      {notificationCount}
                    </span>
                  )}
                </>
              )}
            </NavLink>
          ))}
        </nav>
        <button
          onClick={handleLogout}
          className="m-3 rounded-xl px-3 py-2 text-left text-sm font-bold text-stone-500 hover:bg-rose-50 hover:text-rose-600"
        >
          🚪 Logout
        </button>
      </aside>

      <main className="flex-1 p-6 lg:p-8">
        <Outlet />
      </main>
    </div>
  );
}
