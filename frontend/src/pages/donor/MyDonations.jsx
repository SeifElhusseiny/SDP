import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { useToast } from "../../context/ToastContext";
import { Button, Card, EmptyState, Modal, Spinner, Tabs } from "../../components/ui";

// The donor's history: donations table, receipts and the yearly tax statement.
export default function MyDonations() {
  const toast = useToast();
  const [history, setHistory] = useState(null);
  const [tax, setTax] = useState(null);
  const [tab, setTab] = useState("History");
  const [receipt, setReceipt] = useState(null);

  useEffect(() => {
    api.get("/api/donations/mine").then(setHistory).catch((exception) => toast.error(exception.message));
  }, [toast]);

  // The tax statement endpoint needs the donor's own id: ask the session.
  useEffect(() => {
    api.get("/api/auth/me").then((user) =>
      api.get(`/api/donors/${user.id}/tax-statement`).then(setTax).catch(() => setTax(null))
    );
  }, []);

  if (!history) return <Spinner />;

  return (
    <div className="mx-auto max-w-3xl">
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-extrabold">🧾 My donations</h1>
          <p className="text-sm text-stone-500">Total donated: <b className="text-brand-600">{history.totalDonated} EGP</b></p>
        </div>
        <Tabs tabs={["History", "Tax statement"]} active={tab} onChange={setTab} />
      </div>

      {tab === "History" ? (
        history.donations.length === 0 ? (
          <Card><EmptyState icon="💛" title="No donations yet" hint="Your generosity starts here!" /></Card>
        ) : (
          <div className="overflow-x-auto rounded-2xl bg-white ring-1 ring-cream-200">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-cream-200 bg-cream-50 text-left text-xs font-extrabold uppercase tracking-wide text-stone-500">
                  <th className="px-4 py-3">ID</th>
                  <th className="px-4 py-3">Date</th>
                  <th className="px-4 py-3">Type</th>
                  <th className="px-4 py-3">Amount</th>
                  <th className="px-4 py-3">Payment</th>
                  <th className="px-4 py-3"></th>
                </tr>
              </thead>
              <tbody>
                {history.donations.map((donation) => (
                  <tr key={donation.id} className="border-b border-cream-100 last:border-0 hover:bg-cream-50">
                    <td className="px-4 py-3 font-bold">#{donation.id}</td>
                    <td className="px-4 py-3 text-stone-500">{donation.date}</td>
                    <td className="px-4 py-3">{donation.type}</td>
                    <td className="px-4 py-3 font-extrabold text-brand-600">{donation.amount} EGP</td>
                    <td className="px-4 py-3 text-stone-500">{donation.paymentMethod}</td>
                    <td className="px-4 py-3 text-right">
                      <Button size="sm" variant="ghost" onClick={async () => setReceipt((await api.get(`/api/donations/${donation.id}/receipt`)).receipt)}>
                        Receipt
                      </Button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      ) : (
        <Card>
          {tax ? (
            <div>
              <h2 className="font-extrabold">Yearly donation tax statement {tax.year}</h2>
              <p className="mt-1 text-sm text-stone-500">{tax.organization}</p>
              <p className="text-sm text-stone-500">Donor: {tax.donorName} · {tax.donorEmail} · {tax.donorPhone}</p>
              <table className="mt-4 w-full text-sm">
                <thead>
                  <tr className="border-b border-cream-200 text-left text-xs font-extrabold uppercase text-stone-500">
                    <th className="py-2">Receipt</th><th className="py-2">Date</th><th className="py-2">Type</th><th className="py-2">Amount</th><th className="py-2">Payment</th>
                  </tr>
                </thead>
                <tbody>
                  {tax.items.map((item) => (
                    <tr key={item.receiptNo} className="border-b border-cream-100">
                      <td className="py-2 font-mono text-xs">{item.receiptNo}</td>
                      <td className="py-2">{item.date}</td>
                      <td className="py-2">{item.type}</td>
                      <td className="py-2 font-bold">{item.amount} EGP</td>
                      <td className="py-2 text-stone-500">{item.paymentMethod}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
              <div className="mt-4 space-y-1 text-sm">
                <p>Money donations: <b className="text-brand-600">{tax.moneyTotal} EGP</b></p>
                <p>In-kind donations (estimated value): <b>{tax.inKindTotal} EGP</b></p>
                <p className="text-xs text-stone-400">No goods or services were given in return for these donations.</p>
              </div>
            </div>
          ) : (
            <EmptyState icon="🧾" title="No donations this year" />
          )}
        </Card>
      )}

      <Modal open={!!receipt} onClose={() => setReceipt(null)} title="🧾 Donation receipt">
        <pre className="max-h-96 overflow-auto whitespace-pre-wrap rounded-xl bg-cream-100 p-4 text-xs">{receipt}</pre>
        <div className="mt-4 flex justify-end">
          <Button variant="ghost" onClick={() => setReceipt(null)}>Close</Button>
        </div>
      </Modal>
    </div>
  );
}
