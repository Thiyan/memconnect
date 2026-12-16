import { useState } from "react";
import { Link } from "react-router-dom";
import { Header } from "../layouts/Layouts";
import {
  DemoNotice,
  Dialog,
  Field,
  SelectField,
  TextArea,
} from "../components/ui";
import { campaigns } from "../data/demo";
const euro = (amount: number) => "€" + amount.toLocaleString("en-US");
export function Fundraising() {
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState("All");
  const [detail, setDetail] = useState<(typeof campaigns)[number] | null>(null);
  const filtered = campaigns.filter(
    (c) =>
      (category === "All" || c.category === category) &&
      c.title.toLowerCase().includes(query.toLowerCase()),
  );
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
            {["All", "Community", "Wellbeing"].map((c) => (
              <option key={c} value={c}>
                Category: {c}
              </option>
            ))}
          </select>
        </div>
        <div className="mt-8 space-y-5">
          {filtered.map((c) => (
            <article
              key={c.title}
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
                    style={{ width: `${(c.raised / c.goal) * 100}%` }}
                  />
                </div>
                <div className="flex gap-2 justify-between items-center mt-1.5">
                  <span className="text-muted text-xs">
                    {euro(c.raised)} raised ·{" "}
                    {Math.round((c.raised / c.goal) * 100)}%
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
        {!filtered.length && <p>No campaigns found.</p>}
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
          <p className="text-sm text-muted mt-2">
            Campaign data from the prototype. Donations are not connected.
          </p>
        </Dialog>
      )}
    </>
  );
}
export function RequestFund() {
  const [notice, setNotice] = useState(false);
  return (
    <>
      <Header auth />
      <main className="px-5 py-10">
        <section className="card rounded-2xl mx-auto max-w-[930px] p-8 md:p-14">
          <h1 className="text-3xl text-center">Request a Fund</h1>
          <p className="text-muted text-sm text-center mt-3 mb-9">
            Tell us about your campaign. Approved campaigns will be displayed in
            the directory.
          </p>
          <form
            className="grid gap-6 sm:grid-cols-2"
            onSubmit={(e) => {
              e.preventDefault();
              setNotice(true);
            }}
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
              options={["Community", "Wellbeing"]}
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
                label="Supporting image / campaign link"
                name="link"
                type="url"
                placeholder="Paste a link or add an image later"
              />
              <label className="block text-xs text-muted mt-3">
                Optional image
                <input
                  className="block mt-2 text-sm"
                  name="image"
                  type="file"
                  accept="image/*"
                />
              </label>
            </div>
            <div className="sm:col-span-2 flex justify-end gap-3 mt-4">
              <Link className="btn-outline px-10" to="/fundraising">
                Cancel
              </Link>
              <button className="btn">Submit request</button>
            </div>
            {notice && (
              <div className="sm:col-span-2">
                <DemoNotice>
                  Request validated. It has not been submitted to the backend or
                  approved.
                </DemoNotice>
              </div>
            )}
          </form>
        </section>
      </main>
    </>
  );
}
