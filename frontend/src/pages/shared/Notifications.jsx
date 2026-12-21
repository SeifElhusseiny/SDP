import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { Badge, Card, EmptyState, Spinner, Tabs } from "../../components/ui";

// The logged-in user's notifications: Observer in-app alerts separated from
// Strategy channel messages (Email, SMS, Social media).
export default function Notifications() {
  const [inbox, setInbox] = useState(null);
  const [inApp, setInApp] = useState([]);
  const [tab, setTab] = useState("All");
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([api.get("/api/me/notifications"), api.get("/api/auth/me")])
      .then(([channelInbox, me]) => {
        setInbox(channelInbox);
        setInApp(me?.inAppNotifications || channelInbox?.inAppNotifications || channelInbox?.inApp || []);
      })
      .catch((exception) => setError(exception.message));
  }, []);

  if (error) return <p className="font-semibold text-rose-600">{error}</p>;
  if (!inbox) return <Spinner />;

  const channelGroups = [
    { key: "email", icon: "📧", title: "Email notifications", items: inbox.email || [] },
    { key: "sms", icon: "📱", title: "SMS notifications", items: inbox.sms || [] },
    { key: "social", icon: "📣", title: "Social media notifications", items: inbox.social || [] },
  ];
  const hasChannelMessages = channelGroups.some((group) => group.items.length > 0);
  const hasInApp = inApp.length > 0;
  const emptyAll = !hasInApp && !hasChannelMessages;

  return (
    <div className="mx-auto max-w-3xl">
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="mb-1 text-2xl font-extrabold">🔔 My notifications</h1>
          <p className="text-sm text-stone-500">
            In-app alerts (Observer) and channel messages (Email, SMS, Social media)
          </p>
        </div>
        <Tabs tabs={["All", "In-app", "Channels"]} active={tab} onChange={setTab} />
      </div>

      {tab === "All" && emptyAll ? (
        <Card>
          <EmptyState icon="📭" title="No notifications yet" hint="They will appear here when something happens." />
        </Card>
      ) : (
        <div className="space-y-4">
          {(tab === "All" || tab === "In-app") && (
            hasInApp ? (
              <Card>
                <div className="mb-3 flex items-center justify-between">
                  <h2 className="font-extrabold">🔔 In-app notifications</h2>
                  <Badge value={`${inApp.length} alert${inApp.length === 1 ? "" : "s"}`} className="!bg-brand-100 !text-brand-700" />
                </div>
                <p className="mb-3 text-xs text-stone-400">
                  Real-time in-app alerts delivered via Observer (e.g. donation alerts and event updates)
                </p>
                <ul className="space-y-2">
                  {[...inApp].reverse().map((message, index) => (
                    <li
                      key={index}
                      className="rounded-xl bg-brand-50 px-4 py-2.5 text-sm ring-1 ring-brand-200"
                    >
                      {message}
                    </li>
                  ))}
                </ul>
              </Card>
            ) : tab === "In-app" ? (
              <Card>
                <EmptyState
                  icon="🔔"
                  title="No in-app alerts yet"
                  hint="Observer alerts such as donation alerts and event updates will appear here."
                />
              </Card>
            ) : null
          )}

          {(tab === "All" || tab === "Channels") && (
            hasChannelMessages ? (
              channelGroups
                .filter((group) => group.items.length > 0)
                .map((group) => (
                  <Card key={group.key}>
                    <div className="mb-3 flex items-center justify-between">
                      <h2 className="font-extrabold">
                        {group.icon} {group.title}
                      </h2>
                      <Badge value={`${group.items.length}`} />
                    </div>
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
                ))
            ) : tab === "Channels" ? (
              <Card>
                <EmptyState
                  icon="📭"
                  title="No channel messages yet"
                  hint="Messages sent via Email, SMS, or Social media will appear here."
                />
              </Card>
            ) : null
          )}
        </div>
      )}
    </div>
  );
}
