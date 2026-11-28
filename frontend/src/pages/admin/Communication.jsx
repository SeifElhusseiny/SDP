import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { Button, Card, ErrorText, Select, Spinner, Tabs, Textarea } from "../../components/ui";

// Admin communication tools (STRATEGY pattern): direct messages, role and
// channel broadcasts, and social-media posts.
export default function AdminCommunication() {
  const toast = useToast();
  const [options, setOptions] = useState(null);
  const [users, setUsers] = useState([]);
  const [tab, setTab] = useState("Direct message");

  const [direct, setDirect] = useState({ userId: "", channel: "", message: "" });
  const [roleForm, setRoleForm] = useState({ role: "Adopter", message: "" });
  const [channelForm, setChannelForm] = useState({ channel: "", message: "" });
  const [post, setPost] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([api.get("/api/options"), api.get("/api/users")])
      .then(([optionsData, userList]) => {
        setOptions(optionsData);
        setUsers(userList);
        setDirect((current) => ({ ...current, channel: optionsData.channels[0] || "" }));
        setChannelForm((current) => ({ ...current, channel: optionsData.channels[0] || "" }));
      })
      .catch((exception) => toast.error(exception.message));
  }, [toast]);

  if (!options) return <Spinner />;

  async function send(promise, label) {
    setError("");
    try {
      const result = await promise;
      toast.success(`${label} delivered to ${result.delivered} recipient(s). 💌`);
      return true;
    } catch (exception) {
      setError(exception.message);
      return false;
    }
  }

  return (
    <div className="mx-auto max-w-2xl">
      <h1 className="mb-1 text-2xl font-extrabold">💬 Communication</h1>
      <p className="mb-5 text-sm text-stone-500">Send messages through any channel (Strategy pattern)</p>

      <Tabs tabs={["Direct message", "Whole role", "Channel subscribers", "Social media"]} active={tab} onChange={(next) => { setTab(next); setError(""); }} />

      <Card className="mt-4">
        {tab === "Direct message" && (
          <form
            className="space-y-4"
            onSubmit={async (event) => {
              event.preventDefault();
              if (await send(api.post(`/api/communication/users/${direct.userId}`, { channel: direct.channel, message: direct.message }), "Message")) {
                setDirect({ ...direct, message: "" });
              }
            }}
          >
            <Select label="Recipient" value={direct.userId} onChange={(event) => setDirect({ ...direct, userId: event.target.value })} required>
              <option value="">Choose a user…</option>
              {users.map((user) => (
                <option key={user.id} value={user.id}>#{user.id} {user.name} — {user.role}</option>
              ))}
            </Select>
            <Select label="Send by" value={direct.channel} onChange={(event) => setDirect({ ...direct, channel: event.target.value })}>
              {options.channels.map((channel) => <option key={channel}>{channel}</option>)}
            </Select>
            <Textarea label="Message" value={direct.message} onChange={(event) => setDirect({ ...direct, message: event.target.value })} required />
            <ErrorText>{error}</ErrorText>
            <Button type="submit" className="w-full">Send message</Button>
          </form>
        )}

        {tab === "Whole role" && (
          <form
            className="space-y-4"
            onSubmit={async (event) => {
              event.preventDefault();
              if (await send(api.post("/api/communication/roles", roleForm), "Broadcast")) {
                setRoleForm({ ...roleForm, message: "" });
              }
            }}
          >
            <p className="text-sm text-stone-500">Each user receives it on their own preferred channels.</p>
            <Select label="Send to all" value={roleForm.role} onChange={(event) => setRoleForm({ ...roleForm, role: event.target.value })}>
              {options.roles.map((role) => <option key={role}>{role}</option>)}
            </Select>
            <Textarea label="Message" value={roleForm.message} onChange={(event) => setRoleForm({ ...roleForm, message: event.target.value })} required />
            <ErrorText>{error}</ErrorText>
            <Button type="submit" className="w-full">Broadcast to role</Button>
          </form>
        )}

        {tab === "Channel subscribers" && (
          <form
            className="space-y-4"
            onSubmit={async (event) => {
              event.preventDefault();
              if (await send(api.post("/api/communication/channels", channelForm), "Channel message")) {
                setChannelForm({ ...channelForm, message: "" });
              }
            }}
          >
            <p className="text-sm text-stone-500">Everyone who chose this channel in their settings.</p>
            <Select label="Channel" value={channelForm.channel} onChange={(event) => setChannelForm({ ...channelForm, channel: event.target.value })}>
              {options.channels.map((channel) => <option key={channel}>{channel}</option>)}
            </Select>
            <Textarea label="Message" value={channelForm.message} onChange={(event) => setChannelForm({ ...channelForm, message: event.target.value })} required />
            <ErrorText>{error}</ErrorText>
            <Button type="submit" className="w-full">Send to subscribers</Button>
          </form>
        )}

        {tab === "Social media" && (
          <div className="space-y-4">
            <form
              className="space-y-4"
              onSubmit={async (event) => {
                event.preventDefault();
                if (await send(api.post("/api/communication/posts", { message: post }), "Post")) {
                  setPost("");
                }
              }}
            >
              <Textarea
                label="Custom post (published on the shelter page and sent to social-media subscribers)"
                value={post}
                onChange={(event) => setPost(event.target.value)}
                required
              />
              <ErrorText>{error}</ErrorText>
              <Button type="submit" className="w-full">📣 Publish custom post</Button>
            </form>
            <div className="border-t border-cream-200 pt-4">
              <Button
                variant="secondary"
                className="w-full"
                onClick={async () => {
                  setError("");
                  try {
                    const result = await api.post("/api/communication/available-animals");
                    if (result.posted === 0) toast.error("No animals are available right now.");
                    else toast.success(`${result.posted} post(s) published, ${result.delivered} subscriber deliveries.`);
                  } catch (exception) {
                    setError(exception.message);
                  }
                }}
              >
                🐾 Post all available animals
              </Button>
              <p className="mt-2 text-xs text-stone-400">One public post per animal waiting for a home (#AdoptDontShop).</p>
            </div>
          </div>
        )}
      </Card>
    </div>
  );
}
