import { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import {
  BookOpen,
  Clock,
  ShieldCheck,
  Plus,
  Heart,
  Users,
  TriangleAlert,
  House,
  FileText,
} from "lucide-react";
import { Header } from "../layouts/Layouts";
import { Dialog, IconTile, PageIntro, SearchBox } from "../components/ui";
import { topics, resources } from "../data/demo";
const topicIcons = [BookOpen, Clock, ShieldCheck, FileText, Clock];
const tones = ["teal", "blue", "purple", "gold", "red"];
const resourceIcons = [Plus, Heart, Users, TriangleAlert, House, ShieldCheck];

export function Knowledge() {
  const [query, setQuery] = useState("");
  const [detail, setDetail] = useState<(typeof topics)[number] | null>(null);
  const filtered = topics.filter((t) =>
    (t.title + " " + t.description).toLowerCase().includes(query.toLowerCase()),
  );
  return (
    <>
      <Header />
      <PageIntro title="Explore Knowledge Base">
        Helpful information, practical guidance and answers in one place.
        <br />
        Browse topics and discover information that supports your journey.
      </PageIntro>
      <main className="container-main py-8 pb-12">
        <div className="card border-0 p-8">
          <SearchBox
            label="Search Topics"
            placeholder="Search for a topic, question or keyword..."
            onSearch={setQuery}
          />
        </div>
        <div className="my-7 flex items-end justify-between">
          <div>
            <h2 className="text-2xl">Knowledge Topics</h2>
            <p className="text-sm text-muted mt-2">
              Explore our guides and information resources.
            </p>
          </div>
          <span className="text-sm text-muted">{filtered.length} topics</span>
        </div>
        <div className="space-y-4">
          {filtered.map((t) => (
            <article
              key={t.id}
              className="card border-0 flex flex-wrap items-center gap-6 py-5 px-7"
            >
              <IconTile icon={topicIcons[t.id - 1]} tone={tones[t.id - 1]} />
              <div className="flex-1">
                <h3 className="text-xl">{t.title}</h3>
                <p className="mt-1 text-sm text-muted">{t.description}</p>
              </div>
              <button
                className="btn text-xs bg-navy"
                onClick={() => setDetail(t)}
              >
                See Full Details →
              </button>
            </article>
          ))}
        </div>
        {!filtered.length && <p>No topics found.</p>}
        <div className="flex justify-between items-center mt-5 text-sm text-muted">
          <span>
            Showing {filtered.length ? 1 : 0}–{filtered.length} of{" "}
            {filtered.length} topics
          </span>
          <div className="flex gap-2">
            <button className="btn px-4 py-2">1</button>
            <button className="btn-outline px-4 py-2" disabled>
              2
            </button>
            <button className="btn-outline px-4 py-2" disabled>
              3
            </button>
          </div>
        </div>
      </main>
      {detail && (
        <Dialog title={detail.title} onClose={() => setDetail(null)}>
          <p>{detail.description}</p>
          <p className="text-muted mt-4 text-sm">
            Full article content has not been supplied yet.
          </p>
        </Dialog>
      )}
    </>
  );
}
export function Resources() {
  const [params, setParams] = useSearchParams();
  const query = params.get("q") ?? "";
  const category = params.get("category") ?? "All Resources";
  const [sort, setSort] = useState("Relevance");
  const [detail, setDetail] = useState<(typeof resources)[number] | null>(null);
  const filtered = resources.filter(
    (r) =>
      (category === "All Resources" || r.category === category) &&
      r.title.toLowerCase().includes(query.toLowerCase()),
  );
  if (sort === "Name") filtered.sort((a, b) => a.title.localeCompare(b.title));
  function update(key: string, value: string) {
    const next = new URLSearchParams(params);
    next.set(key, value);
    setParams(next);
  }
  return (
    <>
      <Header resource />
      <PageIntro title="Resource Directory" tag="MEMCONNECT RESOURCES">
        Find trusted support, helpful services and community resources.
        <br />
        Explore the options available and connect with the support you need.
      </PageIntro>
      <main className="container-main pb-24">
        <div className="card border-0 p-8 -mt-0 md:-mt-3">
          <SearchBox
            label="Search resources"
            placeholder="Search by service, keyword or location..."
            button="Search Resources"
            initial={query}
            onSearch={(q) => update("q", q)}
          />
        </div>
        <div className="mt-8 mb-4 flex justify-between">
          <h2>Browse by category</h2>
          <p className="text-muted text-sm">
            {filtered.length} resources available
          </p>
        </div>
        <div className="flex flex-wrap gap-3 mb-8">
          {[
            "All Resources",
            "Healthcare",
            "Counselling",
            "Community",
            "Emergency",
          ].map((c) => (
            <button
              key={c}
              className={`pill flex-1 min-w-[120px] ${category === c ? "bg-primary text-white border-primary" : ""}`}
              onClick={() => update("category", c)}
            >
              {c}
            </button>
          ))}
          <select
            aria-label="Sort resources"
            className="field w-auto py-2"
            value={sort}
            onChange={(e) => setSort(e.target.value)}
          >
            <option value="Relevance">Sort by: Relevance</option>
            <option value="Name">Sort by: Name</option>
          </select>
        </div>
        <div className="grid gap-8 md:grid-cols-3">
          {filtered.map((r) => (
            <article
              key={r.title}
              className="card border-0 min-h-[220px] p-6 flex flex-col"
            >
              <div className="flex justify-between items-center">
                <IconTile
                  icon={resourceIcons[resources.indexOf(r)]}
                  tone={r.tone}
                />
                <span className="rounded-full bg-mist text-primary text-[11px] font-bold uppercase px-5 py-1">
                  {r.category}
                </span>
              </div>
              <h3 className="text-xl mt-4">{r.title}</h3>
              <button
                className="small-link text-left border-t border-line mt-auto pt-3"
                onClick={() => setDetail(r)}
              >
                View Details →
              </button>
            </article>
          ))}
        </div>
        {!filtered.length && <p>No matching resources.</p>}
      </main>
      {detail && (
        <Dialog title={detail.title} onClose={() => setDetail(null)}>
          {detail.category === "Emergency" ? (
            <Link className="btn" to="/emergency">
              Emergency Contacts
            </Link>
          ) : (
            <p className="text-muted">
              Service details will be available when the resource API is
              connected.
            </p>
          )}
        </Dialog>
      )}
    </>
  );
}
