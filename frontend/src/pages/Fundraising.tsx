import { ValidatedForm } from "../components/Forms";
import { useEffect, useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { Header } from "../layouts/Layouts";
import { Dialog, Field, SelectField, TextArea } from "../components/ui";
import { campaigns } from "../data/demo";
import { useAuth } from "../auth/AuthContext";
import { config } from "../config/env";
import { useApiData } from "../hooks/useApiData";
import { errorMessage } from "../services/api";
import {
  getCampaigns,
  getCampaignsForReview,
  getFundraisingCategories,
  requestFund,
  reviewCampaign,
  updateRaisedAmount,
} from "../services/fundraising";
import type { Campaign, CampaignStatus } from "../types/api";
const euro = (amount: number) =>
  "€" + amount.toLocaleString("en-US", { maximumFractionDigits: 2 });
/** api mode talks to the backend; demo mode keeps the sample campaigns. */
const live = config.mode === "api";

/** One campaign card, from the demo data or the backend. */
interface CampaignCard {
  key: string | number;
  title: string;
  category: string;
  description: string;
  goal: number;
  raised: number;
  percent: number;
  linkUrl?: string | null;
}
function fromApi(c: Campaign): CampaignCard {
  return {
    key: c.id,
    title: c.title,
    category: c.category?.name ?? "",
    description: c.description,
    goal: Number(c.goalAmount),
    raised: Number(c.raisedAmount),
    percent: c.progressPercent,
    linkUrl: c.linkUrl,
  };
}

export function Fundraising() {
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState("All");
  const [detail, setDetail] = useState<CampaignCard | null>(null);
  // api mode: search after a short pause in typing
  const [search, setSearch] = useState("");
  useEffect(() => {
    if (!live) return;
    const timer = setTimeout(() => setSearch(query.trim()), 300);
    return () => clearTimeout(timer);
  }, [query]);
  const categories = useApiData(live ? getFundraisingCategories : null, []);
  const categoryId = categories.data?.find((c) => c.name === category)?.id;
  const remote = useApiData(
    live && (category === "All" || categories.data)
      ? () => getCampaigns({ q: search, categoryId })
      : null,
    [search, categoryId, category],
  );
  const filtered: CampaignCard[] = live
    ? (remote.data?.content ?? []).map(fromApi)
    : campaigns
        .filter(
          (c) =>
            (category === "All" || c.category === category) &&
            c.title.toLowerCase().includes(query.toLowerCase()),
        )
        .map((c) => ({
          key: c.title,
          title: c.title,
          category: c.category,
          description: c.description,
          goal: c.goal,
          raised: c.raised,
          percent: Math.round((c.raised / c.goal) * 100),
        }));
  const categoryOptions = live
    ? ["All", ...(categories.data ?? []).map((c) => c.name)]
    : ["All", "Community", "Wellbeing"];
  return (
    <>
      <Header />
      <main className="container-main min-h-[800px] py-10">
        <div className="flex flex-wrap justify-between gap-5 items-start">
          <div>
            <h1 className="text-[30px]">
              Community Fundraising &amp; Support Directory
            </h1>
            <p className="text-muted mt-2">
              Discover community campaigns and support the causes that matter.
            </p>
          </div>
          <Link className="btn" to="/fundraising/request">
            + Request a Fund
          </Link>
        </div>
        <h2 className="text-2xl mt-10">Fundraising List</h2>
        <p className="text-sm text-muted mt-1 mb-6">
          Browse active campaigns and see how your support makes a difference.
        </p>
        <div className="card bg-page p-5 flex flex-wrap gap-6">
          <input
            className="field flex-[2] min-w-[220px]"
            aria-label="Search campaigns"
            placeholder="Search campaigns..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
          <select
            className="field flex-1 min-w-[160px]"
            aria-label="Category"
            value={category}
            onChange={(e) => setCategory(e.target.value)}
          >
            {categoryOptions.map((c) => (
              <option key={c} value={c}>
                Category: {c}
              </option>
            ))}
          </select>
        </div>
        <div className="mt-8 space-y-5">
          {filtered.map((c) => (
            <article
              key={c.key}
              className="card p-7 flex flex-col gap-6 md:flex-row"
            >
              <div className="flex-1">
                <span className="rounded-full bg-mist text-primary text-xs font-bold px-6 py-1">
                  {c.category}
                </span>
                <h3 className="mt-3">{c.title}</h3>
                <p className="mt-2 text-sm text-muted">{c.description}</p>
                <button
                  className="small-link text-xs mt-2"
                  onClick={() => setDetail(c)}
                >
                  Learn more →
                </button>
              </div>
              <div className="md:border-l md:border-line md:pl-8 md:w-[31%]">
                <p className="text-muted text-sm">Funding target</p>
                <h2 className="text-2xl text-navy">{euro(c.goal)}</h2>
                <div
                  className="h-2.5 rounded-full bg-line mt-3"
                  role="progressbar"
                  aria-label="Funding progress"
                  aria-valuenow={c.raised}
                  aria-valuemax={c.goal}
                >
                  <div
                    className="h-full rounded-full bg-[#8fabba]"
                    style={{ width: `${Math.min(100, c.percent)}%` }}
                  />
                </div>
                <div className="flex gap-2 justify-between items-center mt-1.5">
                  <span className="text-muted text-xs">
                    {euro(c.raised)} raised · {c.percent}%
                  </span>
                  <button
                    className="btn-outline bg-page px-3 py-1.5 text-xs"
                    onClick={() => setDetail(c)}
                  >
                    View details
                  </button>
                </div>
              </div>
            </article>
          ))}
        </div>
        {live && remote.loading && !remote.data && (
          <p className="text-muted">Loading campaigns…</p>
        )}
        {live && (remote.error || categories.error) && (
          <p className="text-danger">{remote.error || categories.error}</p>
        )}
        {!filtered.length && !(live && (remote.loading || remote.error)) && (
          <p>No campaigns found.</p>
        )}
        <Link className="small-link block text-right mt-24" to="/">
          Back to homepage
        </Link>
      </main>
      {detail && (
        <Dialog title={detail.title} onClose={() => setDetail(null)}>
          <p>{detail.description}</p>
          <p className="mt-4 font-bold">
            {euro(detail.raised)} raised of {euro(detail.goal)}
          </p>
          {live ? (
            <>
              {detail.linkUrl && (
                <a
                  className="btn mt-4"
                  href={detail.linkUrl}
                  target="_blank"
                  rel="noreferrer"
                >
                  Support this campaign →
                </a>
              )}
              <p className="text-sm text-muted mt-3">
                Donations are made on the campaign's own page. MemConnect does not handle money.
              </p>
            </>
          ) : (
            <p className="text-sm text-muted mt-2">
              Campaign data from the prototype. Donations are not connected.
            </p>
          )}
        </Dialog>
      )}
    </>
  );
}
export function RequestFund() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const categories = useApiData(live ? getFundraisingCategories : null, []);
  const categoryNames = live
    ? (categories.data ?? []).map((c) => c.name)
    : ["Community", "Wellbeing"];
  return (
    <>
      <Header auth />
      <main className="px-5 py-10">
        <section className="card rounded-2xl mx-auto max-w-[930px] p-5 md:px-15 md:py-6">
          <h1 className="text-3xl text-center">Request a Fund</h1>
          <p className="text-muted text-sm text-center mt-3 mb-2">
            Tell us about your campaign. Approved campaigns will be displayed in
            the directory.
          </p>
          <p className="text-sm text-muted mb-3">* Required fields</p>
          <ValidatedForm
            className="grid gap-y-5 gap-x-10 sm:grid-cols-2 [&_.field]:py-3"
            confirmation={
              live
                ? "Your request was submitted for review. Approved campaigns appear in the directory."
                : "Request validated locally. Nothing was submitted for review or uploaded."
            }
            fieldMap={{
              requesterName: "name",
              categoryId: "category",
              goalAmount: "goal",
              linkUrl: "link",
            }}
            onSubmit={
              live
                ? async (form) => {
                    if (!user) {
                      navigate("/login");
                      return;
                    }
                    const d = new FormData(form);
                    const value = (name: string) => String(d.get(name) ?? "").trim();
                    await requestFund({
                      title: value("title"),
                      requesterName: value("name"),
                      email: value("email"),
                      categoryId: categories.data?.find((c) => c.name === value("category"))?.id,
                      goalAmount: value("goal"),
                      description: value("description"),
                      linkUrl: value("link") || undefined,
                    });
                    form.reset();
                  }
                : undefined
            }
          >
            <div className="sm:col-span-2">
              <Field
                label="Campaign title"
                name="title"
                required
                placeholder="Enter a short campaign title"
              />
            </div>
            <Field
              label="Your name"
              name="name"
              required
              placeholder="Enter your full name"
            />
            <Field
              label="Email address"
              name="email"
              type="email"
              required
              placeholder="Enter your email address"
            />
            <SelectField
              label="Category"
              name="category"
              options={categoryNames}
              required
            />
            <Field
              label="Funding goal (€)"
              name="goal"
              type="number"
              min="0.01"
              step="0.01"
              placeholder="Enter target amount"
              required
            />
            <div className="sm:col-span-2">
              <TextArea
                label="Campaign description"
                name="description"
                placeholder="Describe the purpose of your campaign and how funds will be used..."
                required
              />
            </div>
            <div className="sm:col-span-2">
              <Field
                label="Supporting image / campaign link (optional)"
                name="link"
                type="url"
                placeholder="Paste a link or add an image later"
              />
              {!live && (
                <label className="block text-xs text-muted mt-3">
                  Optional image
                  <input
                    className="block mt-2 text-sm max-w-full"
                    name="image"
                    type="file"
                    accept="image/*"
                  />
                </label>
              )}
            </div>
            <div className="sm:col-span-2 flex flex-wrap justify-end gap-3 mt-4">
              <Link className="btn-outline px-10" to="/fundraising">
                Cancel
              </Link>
              <button className="btn">Submit request</button>
            </div>
          </ValidatedForm>
        </section>
      </main>
    </>
  );
}

const statusLabels: Record<CampaignStatus, string> = {
  PENDING: "Pending",
  APPROVED: "Approved",
  REJECTED: "Rejected",
};

/** "Fundraising Approvals" for admins: review requests and update amounts raised. */
export function FundraisingApprovals() {
  const { user, loading, hasRole } = useAuth();
  const [status, setStatus] = useState<CampaignStatus>("PENDING");
  const [reloadKey, setReloadKey] = useState(0);
  const admin = hasRole("ADMIN");
  const list = useApiData(admin ? () => getCampaignsForReview(status) : null, [status, reloadKey, admin]);

  if (loading) return <main className="p-12 text-muted">Loading…</main>;
  if (!user) return <Navigate to="/login" replace />;
  return (
    <>
      <Header />
      <main className="container-main min-h-[800px] py-10">
        <h1 className="text-[30px]">Fundraising Approvals</h1>
        <p className="text-muted mt-2">
          Review fund requests. Approved campaigns appear in the Fundraising Hub.
        </p>
        {!admin ? (
          <p className="card p-6 mt-8">Only admins can review fundraising requests.</p>
        ) : (
          <>
            <div className="card bg-page p-5 flex flex-wrap gap-6 mt-8">
              <select
                className="field flex-1 min-w-[160px] max-w-xs"
                aria-label="Status"
                value={status}
                onChange={(e) => setStatus(e.target.value as CampaignStatus)}
              >
                {(Object.keys(statusLabels) as CampaignStatus[]).map((s) => (
                  <option key={s} value={s}>
                    Status: {statusLabels[s]}
                  </option>
                ))}
              </select>
            </div>
            {list.loading && !list.data && <p className="text-muted mt-6">Loading requests…</p>}
            {list.error && <p className="text-danger mt-6">{list.error}</p>}
            {list.data && !list.data.content.length && (
              <p className="mt-6">No {statusLabels[status].toLowerCase()} requests.</p>
            )}
            <div className="mt-8 space-y-5">
              {(list.data?.content ?? []).map((c) => (
                <ApprovalCard key={c.id} campaign={c} onChanged={() => setReloadKey((k) => k + 1)} />
              ))}
            </div>
          </>
        )}
      </main>
    </>
  );
}

function ApprovalCard({ campaign: c, onChanged }: { campaign: Campaign; onChanged: () => void }) {
  const [note, setNote] = useState("");
  const [raised, setRaised] = useState(String(c.raisedAmount));
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  function run(action: () => Promise<unknown>) {
    setBusy(true);
    setError("");
    action()
      .then(onChanged)
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setBusy(false));
  }
  return (
    <article className="card p-7 flex flex-col gap-6 md:flex-row">
      <div className="flex-1">
        <span className="rounded-full bg-mist text-primary text-xs font-bold px-6 py-1">
          {c.category?.name}
        </span>
        <h3 className="mt-3">{c.title}</h3>
        <p className="mt-2 text-sm text-muted whitespace-pre-line">{c.description}</p>
        <p className="mt-3 text-xs text-muted">
          Requested by {c.requesterName}
          {c.email && (
            <>
              {" "}
              ·{" "}
              <a className="small-link text-xs" href={`mailto:${c.email}`}>
                {c.email}
              </a>
            </>
          )}
          {" · "}
          {new Date(c.createdAt).toLocaleDateString()}
        </p>
        {c.linkUrl && (
          <a className="small-link text-xs mt-1 inline-block" href={c.linkUrl} target="_blank" rel="noreferrer">
            Campaign link →
          </a>
        )}
      </div>
      <div className="md:border-l md:border-line md:pl-8 md:w-[34%] space-y-3">
        <p className="text-muted text-sm">Funding target</p>
        <h2 className="text-2xl text-navy">{euro(Number(c.goalAmount))}</h2>
        {c.status === "PENDING" && (
          <>
            <input
              className="field text-sm"
              aria-label="Note for the requester (optional)"
              placeholder="Note for the requester (optional)"
              maxLength={150}
              value={note}
              onChange={(e) => setNote(e.target.value)}
            />
            <div className="flex gap-2">
              <button className="btn flex-1 py-2" disabled={busy} onClick={() => run(() => reviewCampaign(c.id, "approve", note.trim()))}>
                Approve
              </button>
              <button
                className="btn-outline text-danger flex-1 py-2"
                disabled={busy}
                onClick={() => run(() => reviewCampaign(c.id, "reject", note.trim()))}
              >
                Reject
              </button>
            </div>
          </>
        )}
        {c.status === "APPROVED" && (
          <form
            className="space-y-2"
            onSubmit={(e) => {
              e.preventDefault();
              const amount = Number(raised);
              if (!(amount >= 0)) return setError("Enter 0 or more.");
              run(() => updateRaisedAmount(c.id, amount));
            }}
          >
            <p className="text-xs text-muted">
              {euro(Number(c.raisedAmount))} raised · {c.progressPercent}%
            </p>
            <label className="form-label text-xs" htmlFor={`raised-${c.id}`}>
              Amount raised (€)
            </label>
            <div className="flex gap-2">
              <input
                id={`raised-${c.id}`}
                className="field text-sm"
                type="number"
                min="0"
                step="0.01"
                value={raised}
                onChange={(e) => setRaised(e.target.value)}
              />
              <button className="btn-outline py-2" disabled={busy}>
                Update
              </button>
            </div>
          </form>
        )}
        {c.status === "REJECTED" && <p className="text-sm text-muted">Rejected</p>}
        {error && <p className="text-sm text-danger">{error}</p>}
      </div>
    </article>
  );
}
