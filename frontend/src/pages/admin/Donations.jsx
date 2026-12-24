import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { Badge, Button, Card, EmptyState, ErrorText, Input, Modal, Select, Spinner } from "../../components/ui";

const EMPTY_FORM = { donorId: "", type: "Money", amount: "", paymentMethod: "Cash", details: [] };

// Admin donation management: history table + make-donation modal where the
// chosen payment method (STRATEGY) drives its own form fields.
export default function AdminDonations() {
  const toast = useToast();
  const [donations, setDonations] = useState(null);
  const [donors, setDonors] = useState([]);
  const [options, setOptions] = useState(null);
  const [modal, setModal] = useState(null);
  const [editModal, setEditModal] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [paymentFields, setPaymentFields] = useState([]);
  const [error, setError] = useState("");
  const [receipt, setReceipt] = useState(null);

  useEffect(() => {
    Promise.all([api.get("/api/donations"), api.get("/api/users?role=Donor"), api.get("/api/options")])
      .then(([donationList, donorList, optionsData]) => {
        setDonations(donationList);
        setDonors(donorList);
        setOptions(optionsData);
      })
      .catch((exception) => toast.error(exception.message));
  }, [toast]);

  if (!donations || !options) return <Spinner />;

  async function openAdd() {
    setError("");
    setModal({ ...EMPTY_FORM, details: [] });
    setPaymentFields([]);
  }

  async function changePaymentMethod(method) {
    setModal((current) => ({ ...current, paymentMethod: method, details: [] }));
    setPaymentFields([]);
    if (method) {
      try {
        // Ask the backend (the chosen PaymentStrategy) which details it needs.
        const data = await api.get(`/api/payment-details?method=${encodeURIComponent(method)}`);
        setPaymentFields(data.details || []);
      } catch {
        setPaymentFields([]);
      }
    }
  }

  function update(field, value) {
    setModal((current) => ({ ...current, [field]: value }));
  }

  function updateDetail(index, value) {
    setModal((current) => {
      const details = [...current.details];
      details[index] = value;
      return { ...current, details };
    });
  }

  async function save(event) {
    event.preventDefault();
    setError("");
    const body = { type: modal.type, amount: Number(modal.amount) };
    if (modal.type === "Money") {
      body.paymentMethod = modal.paymentMethod;
      body.details = paymentFields.map((field, index) => modal.details[index] || "");
    }
    try {
      const result = await api.post("/api/donations", { ...body, donorId: Number(modal.donorId) });
      setDonations((current) => [result.donation, ...current]);
      setModal(null);
      setReceipt(result.receipt);
      toast.success(`Donation #${result.donation.id} received. Donor & admins notified. 💌`);
    } catch (exception) {
      setError(exception.message);
    }
  }

  function openEdit(donation) {
    setError("");
    setEditModal({ id: donation.id, type: donation.type, amount: String(donation.amount) });
  }

  async function saveEdit(event) {
    event.preventDefault();
    setError("");
    try {
      const updated = await api.put(`/api/donations/${editModal.id}`, {
        type: editModal.type,
        amount: Number(editModal.amount),
      });
      setDonations((current) => current.map((row) => (row.id === updated.id ? updated : row)));
      setEditModal(null);
      toast.success(`Donation #${updated.id} updated.`);
    } catch (exception) {
      setError(exception.message);
    }
  }

  async function destroy() {
    try {
      await api.del(`/api/donations/${deleteTarget.id}`);
      setDonations((current) => current.filter((row) => row.id !== deleteTarget.id));
      toast.success(`Donation #${deleteTarget.id} deleted.`);
    } catch (exception) {
      toast.error(exception.message);
    } finally {
      setDeleteTarget(null);
    }
  }

  const moneyTypes = options.lookups["Donation types"];

  return (
    <div>
      <div className="mb-5 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-extrabold">💛 Donations</h1>
          <p className="text-sm text-stone-500">{donations.length} donations recorded</p>
        </div>
        <Button onClick={openAdd}>+ New donation</Button>
      </div>

      {donations.length === 0 ? (
        <Card><EmptyState icon="💛" title="No donations yet" hint="Record the first one!" /></Card>
      ) : (
        <div className="overflow-x-auto rounded-2xl bg-white ring-1 ring-cream-200">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-cream-200 bg-cream-50 text-left text-xs font-extrabold uppercase tracking-wide text-stone-500">
                <th className="px-4 py-3">ID</th>
                <th className="px-4 py-3">Date</th>
                <th className="px-4 py-3">Donor</th>
                <th className="px-4 py-3">Type</th>
                <th className="px-4 py-3">Amount</th>
                <th className="px-4 py-3">Payment</th>
                <th className="px-4 py-3"></th>
              </tr>
            </thead>
            <tbody>
              {donations.map((donation) => (
                <tr key={donation.id} className="border-b border-cream-100 last:border-0 hover:bg-cream-50">
                  <td className="px-4 py-3 font-bold">#{donation.id}</td>
                  <td className="px-4 py-3 text-stone-500">{donation.date}</td>
                  <td className="px-4 py-3 font-bold">{donation.donorName}</td>
                  <td className="px-4 py-3"><Badge value={donation.type === "Money" ? "Approved" : "Pending"} className="!bg-transparent" /> {donation.type}</td>
                  <td className="px-4 py-3 font-extrabold text-brand-600">{donation.amount} EGP</td>
                  <td className="px-4 py-3 text-stone-500">{donation.paymentMethod}</td>
                  <td className="px-4 py-3 text-right">
                    <div className="flex justify-end gap-1.5">
                      <Button size="sm" variant="ghost" onClick={async () => setReceipt((await api.get(`/api/donations/${donation.id}/receipt`)).receipt)}>
                        Receipt
                      </Button>
                      <Button size="sm" variant="ghost" onClick={() => openEdit(donation)}>Edit</Button>
                      <Button size="sm" variant="danger" onClick={() => setDeleteTarget(donation)}>Delete</Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Modal open={!!modal} onClose={() => setModal(null)} title="New donation" wide>
        {modal && (
          <form onSubmit={save} className="space-y-4">
            <Select label="Donor" value={modal.donorId} onChange={(event) => update("donorId", event.target.value)} required>
              <option value="">Choose a donor…</option>
              {donors.map((donor) => (
                <option key={donor.id} value={donor.id}>#{donor.id} {donor.name} ({donor.email})</option>
              ))}
            </Select>
            <div className="grid grid-cols-2 gap-3">
              <Select label="Donation type" value={modal.type} onChange={(event) => update("type", event.target.value)}>
                {moneyTypes.map((type) => <option key={type}>{type}</option>)}
              </Select>
              <Input
                label={modal.type === "Money" ? "Amount (EGP)" : "Estimated value (EGP)"}
                type="number" min="0.01" step="0.01" value={modal.amount}
                onChange={(event) => update("amount", event.target.value)} required
              />
            </div>
            {modal.type === "Money" && (
              <div className="space-y-3 rounded-xl bg-cream-100 p-4 ring-1 ring-cream-200">
                <p className="text-xs font-extrabold uppercase tracking-wide text-stone-500">
                  Payment method (Strategy pattern)
                </p>
                <div className="flex flex-wrap gap-2">
                  {options.paymentMethods.map((method) => (
                    <button
                      key={method}
                      type="button"
                      onClick={() => changePaymentMethod(method)}
                      className={`rounded-full px-3 py-1.5 text-xs font-bold ring-1 transition ${
                        modal.paymentMethod === method
                          ? "bg-brand-500 text-white ring-brand-600"
                          : "bg-white text-stone-500 ring-stone-300 hover:bg-brand-50"
                      }`}
                    >
                      {method}
                    </button>
                  ))}
                </div>
                {paymentFields.map((field, index) => (
                  <Input
                    key={field}
                    label={field}
                    value={modal.details[index] || ""}
                    onChange={(event) => updateDetail(index, event.target.value)}
                  />
                ))}
              </div>
            )}
            <ErrorText>{error}</ErrorText>
            <Button type="submit" className="w-full">Record donation</Button>
          </form>
        )}
      </Modal>

      <Modal open={!!receipt} onClose={() => setReceipt(null)} title="🧾 Donation receipt">
        <pre className="max-h-96 overflow-auto whitespace-pre-wrap rounded-xl bg-cream-100 p-4 text-xs">{receipt}</pre>
        <div className="mt-4 flex justify-end">
          <Button variant="ghost" onClick={() => setReceipt(null)}>Close</Button>
        </div>
      </Modal>

      <Modal open={!!editModal} onClose={() => setEditModal(null)} title={`Edit donation #${editModal?.id}`}>
        {editModal && (
          <form onSubmit={saveEdit} className="space-y-4">
            <Select
              label="Donation type"
              value={editModal.type}
              onChange={(event) => setEditModal({ ...editModal, type: event.target.value })}
            >
              {moneyTypes.map((type) => <option key={type}>{type}</option>)}
            </Select>
            <Input
              label="Amount (EGP)"
              type="number"
              min="0.01"
              step="0.01"
              value={editModal.amount}
              onChange={(event) => setEditModal({ ...editModal, amount: event.target.value })}
              required
            />
            <ErrorText>{error}</ErrorText>
            <Button type="submit" className="w-full">Save changes</Button>
          </form>
        )}
      </Modal>

      <Modal open={!!deleteTarget} onClose={() => setDeleteTarget(null)} title="Delete donation?">
        <p className="text-sm text-stone-600">
          Really delete donation <b>#{deleteTarget?.id}</b> ({deleteTarget?.amount} EGP by {deleteTarget?.donorName})?
          The donor's total will be adjusted automatically.
        </p>
        <div className="mt-5 flex justify-end gap-2">
          <Button variant="ghost" onClick={() => setDeleteTarget(null)}>Cancel</Button>
          <Button variant="danger" onClick={destroy}>Delete</Button>
        </div>
      </Modal>
    </div>
  );
}
