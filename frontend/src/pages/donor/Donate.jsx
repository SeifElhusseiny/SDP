import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { Button, Card, ErrorText, Input, Modal, Select, Spinner } from "../../components/ui";

// The donor's donation page (STRATEGY pattern): the chosen payment method
// decides which fields the form shows and how they are validated.
export default function DonorHome() {
  const toast = useToast();
  const [options, setOptions] = useState(null);
  const [form, setForm] = useState({ type: "Money", amount: "", paymentMethod: "Cash" });
  const [fields, setFields] = useState([]);
  const [details, setDetails] = useState([]);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [receipt, setReceipt] = useState(null);

  useEffect(() => {
    api.get("/api/options").then(setOptions);
  }, []);

  if (!options) return <Spinner />;

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function changePayment(method) {
    update("paymentMethod", method);
    setFields([]);
    setDetails([]);
    if (method) {
      try {
        const data = await api.get(`/api/payment-details?method=${encodeURIComponent(method)}`);
        setFields(data.details || []);
      } catch {
        setFields([]);
      }
    }
  }

  async function submit(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    const body = { type: form.type, amount: Number(form.amount) };
    if (form.type === "Money") {
      body.paymentMethod = form.paymentMethod;
      body.details = fields.map((field, index) => details[index] || "");
    }
    try {
      const result = await api.post("/api/donations", body);
      setForm({ type: "Money", amount: "", paymentMethod: "Cash" });
      setFields([]);
      setDetails([]);
      setReceipt(result.receipt);
      toast.success("Thank you! You and the admins were notified. 💌");
    } catch (exception) {
      setError(exception.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="mx-auto max-w-xl">
      <h1 className="mb-1 text-2xl font-extrabold">💛 Make a donation</h1>
      <p className="mb-5 text-sm text-stone-500">Every contribution feeds, heals and houses our friends</p>

      <Card>
        <form onSubmit={submit} className="space-y-4">
          <Select label="Donation type" value={form.type} onChange={(event) => update("type", event.target.value)}>
            {options.lookups["Donation types"].map((type) => <option key={type}>{type}</option>)}
          </Select>
          <Input
            label={form.type === "Money" ? "Amount (EGP)" : "Estimated value of the items (EGP)"}
            type="number" min="0.01" step="0.01"
            value={form.amount}
            onChange={(event) => update("amount", event.target.value)}
            required
          />
          {form.type === "Money" && (
            <div className="space-y-3 rounded-xl bg-cream-100 p-4 ring-1 ring-cream-200">
              <p className="text-xs font-extrabold uppercase tracking-wide text-stone-500">
                How would you like to pay?
              </p>
              <div className="flex flex-wrap gap-2">
                {options.paymentMethods.map((method) => (
                  <button
                    key={method}
                    type="button"
                    onClick={() => changePayment(method)}
                    className={`rounded-full px-3 py-1.5 text-xs font-bold ring-1 transition ${
                      form.paymentMethod === method
                        ? "bg-brand-500 text-white ring-brand-600"
                        : "bg-white text-stone-500 ring-stone-300 hover:bg-brand-50"
                    }`}
                  >
                    {method}
                  </button>
                ))}
              </div>
              {fields.map((field, index) => (
                <Input
                  key={field}
                  label={field}
                  value={details[index] || ""}
                  onChange={(event) => {
                    const next = [...details];
                    next[index] = event.target.value;
                    setDetails(next);
                  }}
                />
              ))}
            </div>
          )}
          <ErrorText>{error}</ErrorText>
          <Button type="submit" size="lg" className="w-full" disabled={busy}>
            {busy ? "Sending…" : "💛 Donate"}
          </Button>
        </form>
      </Card>

      <Modal open={!!receipt} onClose={() => setReceipt(null)} title="🧾 Thank you for your donation!">
        <pre className="max-h-96 overflow-auto whitespace-pre-wrap rounded-xl bg-cream-100 p-4 text-xs">{receipt}</pre>
        <div className="mt-4 flex justify-end gap-2">
          <Button variant="ghost" onClick={() => setReceipt(null)}>Close</Button>
        </div>
      </Modal>
    </div>
  );
}
