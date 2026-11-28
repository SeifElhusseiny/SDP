import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { Card, EmptyState, Spinner } from "../../components/ui";

// The logged-in user's notification history, grouped by channel.
export default function Notifications() {
  const [inbox, setInbox] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    api
      .get("/api/me/notifications")
      .then(setInbox)
      .catch((exception) => setError(exception.message));
  }, []);

  if (error) return <p className="font-semibold text-rose-600">{error}</p>;
  if (!inbox) return <Spinner />;

  const groups = [
    { key: "email", icon: "📧", title: "Email notifications", items: inbox.email },
    { key: "sms", icon: "📱", title: "SMS notifications", items: inbox.sms },
    { key: "social", icon: "📣", title: "Social media notifications", items: inbox.social },
  ];
  const empty = groups.every((group) => !group.items || group.items.length === 0);

  return (
    <div className="mx-auto max-w-3xl">
      <h1 className="mb-1 text-2xl font-extrabold">🔔 My notifications</h1>
      <p className="mb-5 text-sm text-stone-500">Everything the shelter has sent you, by channel</p>
      {empty ? (
        <Card>
          <EmptyState icon="📭" title="No notifications yet" hint="They will appear here when something happens." />
        </Card>
      ) : (
        <div className="space-y-4">
          {groups
            .filter((group) => group.items?.length)
            .map((group) => (
              <Card key={group.key}>
                <h2 className="mb-3 font-extrabold">
                  {group.icon} {group.title}
                </h2>
                <ul className="space-y-2">
                  {[...group.items].reverse().map((message, index) => (
                    <li
                      key={index}
                      className="rounded-xl bg-cream-100 px-4 py-2.5 text-sm ring-1 ring-cream-200"
                    >
                      {message}
                    </li>
                  ))}
                </ul>
              </Card>
            ))}
        </div>
      )}
    </div>
  );
}
