import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useAuth } from "../../context/AuthContext";
import { useToast } from "../../context/ToastContext";
import { Button, Card, ErrorText, Input, Modal, Spinner } from "../../components/ui";

// Log volunteer hours and generate the certificate.
export default function VolunteerHours() {
  const { user, refreshUser } = useAuth();
  const toast = useToast();
  const [hours, setHours] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [certificate, setCertificate] = useState(null);

  async function logHours(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      await api.post(`/api/users/${user.id}/hours`, { hours: Number(hours) });
      await refreshUser();
      setHours("");
      toast.success("Hours logged. Thank you for your time! ⏱️");
    } catch (exception) {
      setError(exception.message);
    } finally {
      setBusy(false);
    }
  }

  async function generateCertificate() {
    try {
      const data = await api.get(`/api/users/${user.id}/certificate`);
      setCertificate(data.certificate);
    } catch (exception) {
      toast.error(exception.message);
    }
  }

  return (
    <div className="mx-auto max-w-2xl">
      <h1 className="mb-1 text-2xl font-extrabold">⏱️ Hours & certificate</h1>
      <p className="mb-5 text-sm text-stone-500">
        You have volunteered <b className="text-brand-600">{user.hoursWorked ?? 0} hours</b> as a {user.skill} volunteer
      </p>

      <div className="space-y-4">
        <Card>
          <form onSubmit={logHours} className="flex items-end gap-3">
            <div className="flex-1">
              <Input label="Hours worked" type="number" min="0.5" step="0.5" value={hours} onChange={(event) => setHours(event.target.value)} required />
            </div>
            <Button type="submit" disabled={busy}>{busy ? "Saving…" : "Log hours"}</Button>
          </form>
          <ErrorText>{error}</ErrorText>
        </Card>

        <Card className="text-center">
          <p className="mb-3 text-sm text-stone-500">
            Worked at least one hour? Generate your volunteer certificate 🏆
          </p>
          <Button variant="secondary" onClick={generateCertificate}>Generate certificate</Button>
        </Card>
      </div>

      <Modal open={!!certificate} onClose={() => setCertificate(null)} title="🏆 Volunteer certificate">
        <pre className="whitespace-pre-wrap rounded-xl bg-brand-50 p-4 text-xs ring-1 ring-brand-200">{certificate}</pre>
        <div className="mt-4 flex justify-end">
          <Button variant="ghost" onClick={() => setCertificate(null)}>Close</Button>
        </div>
      </Modal>
    </div>
  );
}
