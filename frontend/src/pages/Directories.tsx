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
import { config } from "../config/env";
import { useApiData } from "../hooks/useApiData";
import {
  getArticle,
  getArticles,
  getResourceCategories,
  getResources,
} from "../services/content";
import type { Resource } from "../types/api";
const topicIcons = [BookOpen, Clock, ShieldCheck, FileText, Clock];
const tones = ["teal", "blue", "purple", "gold", "red"];
const resourceIcons = [Plus, Heart, Users, TriangleAlert, House, ShieldCheck];

/** api mode loads from the backend; demo mode keeps the sample data. */
const live = config.mode === "api";
const TOPICS_PER_PAGE = 5;
/** Icon and colour per resource category (same pairs as the design). */
const categoryStyle: Record<string, { icon: (typeof resourceIcons)[number]; tone: string }> = {
  healthcare: { icon: Plus, tone: "teal" },
  counselling: { icon: Heart, tone: "purple" },
  community: { icon: Users, tone: "blue" },
  emergency: { icon: TriangleAlert, tone: "red" },
  essentials: { icon: House, tone: "gold" },
  guidance: { icon: ShieldCheck, tone: "slate" },
};
type Topic = { id: number; title: string; description: string };

export function Knowledge() {
  const [query, setQuery] = useState("");
  const [page, setPage] = useState(0);
  const [detail, setDetail] = useState<Topic | null>(null);
  const remote = useApiData(
    live ? () => getArticles({ q: query, page, size: TOPICS_PER_PAGE }) : null,
    [query, page],
  );
  const article = useApiData(
    live && detail ? () => getArticle(detail.id) : null,
    [detail?.id],
  );
  const demoMatches = topics.filter((t) =>
    (t.title + " " + t.description).toLowerCase().includes(query.toLowerCase()),
  );
  const filtered: Topic[] = live
    ? (remote.data?.content ?? []).map((a) => ({
        id: a.id,
        title: a.title,
        description: a.summary ?? "",
      }))
    : demoMatches;
  const total = live ? (remote.data?.totalElements ?? 0) : filtered.length;
  const offset = live ? page * TOPICS_PER_PAGE : 0;
  const pages = live
    ? Array.from({ length: Math.max(remote.data?.totalPages ?? 1, 1) }, (_, i) => i)
    : [0, 1, 2];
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
            onSearch={(q) => {
              setQuery(q);
              setPage(0);
            }}
          />
        </div>
        <div className="my-7 flex items-end justify-between">
          <div>
            <h2 className="text-2xl">Knowledge Topics</h2>
            <p className="text-sm text-muted mt-2">
              Explore our guides and information resources.
            </p>
          </div>
          <span className="text-sm text-muted">{total} topics</span>
        </div>
        <div className="space-y-4">
          {filtered.map((t, i) => (
            <article
              key={t.id}
              className="card border-0 flex flex-wrap items-center gap-6 py-5 px-7"
            >
              <IconTile
                icon={topicIcons[(offset + i) % topicIcons.length]}
                tone={tones[(offset + i) % tones.length]}
              />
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
        {remote.loading && <p className="text-muted">Loading topics…</p>}
        {remote.error && <p className="text-danger">{remote.error}</p>}
        {!remote.loading && !remote.error && !filtered.length && <p>No topics found.</p>}
        <div className="flex justify-between items-center mt-5 text-sm text-muted">
          <span>
            Showing {filtered.length ? offset + 1 : 0}–{offset + filtered.length} of{" "}
            {total} topics
          </span>
          <div className="flex gap-2">
            {pages.map((p) => (
              <button
                key={p}
                className={(p === page ? "btn" : "btn-outline") + " px-4 py-2"}
                disabled={!live && p > 0}
                aria-current={p === page ? "page" : undefined}
                onClick={() => setPage(p)}
              >
                {p + 1}
              </button>
            ))}
          </div>
        </div>
      </main>
      {detail && (
        <Dialog title={detail.title} onClose={() => setDetail(null)}>
          <p>{detail.description}</p>
          {!live ? (
            <p className="text-muted mt-4 text-sm">
              Full article content has not been supplied yet.
            </p>
          ) : article.loading ? (
            <p className="text-muted mt-4 text-sm">Loading article…</p>
          ) : article.error ? (
            <p className="text-danger mt-4 text-sm">{article.error}</p>
          ) : (
            article.data && (
              <>
                <div className="mt-4 max-h-[55vh] overflow-y-auto whitespace-pre-line leading-relaxed">
                  {article.data.body}
                </div>
                {article.data.source && (
                  <a
                    className="small-link inline-block mt-4"
                    href={article.data.source}
                    target="_blank"
                    rel="noreferrer"
                  >
                    Read the full article at {new URL(article.data.source).hostname} →
                  </a>
                )}
              </>
            )
          )}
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
  const [liveDetail, setLiveDetail] = useState<Resource | null>(null);
  const chipData = useApiData(live ? getResourceCategories : null, []);
  const categoryId = chipData.data?.categories.find((c) => c.name === category)?.id;
  const remote = useApiData(
    live && (category === "All Resources" || chipData.data)
      ? () =>
          getResources({
            q: query,
            categoryId,
            sort: sort === "Name" ? "name" : "relevance",
          })
      : null,
    [query, categoryId, sort, category, chipData.data],
  );
  const demoMatches = resources.filter(
    (r) =>
      (category === "All Resources" || r.category === category) &&
      r.title.toLowerCase().includes(query.toLowerCase()),
  );
  if (sort === "Name") demoMatches.sort((a, b) => a.title.localeCompare(b.title));
  const filtered = live
    ? (remote.data?.content ?? []).map((r) => {
        const style = categoryStyle[r.category?.slug ?? ""] ?? categoryStyle.guidance;
        return { key: r.id, title: r.name, category: r.category?.name ?? "", ...style, resource: r };
      })
    : demoMatches.map((r) => ({
        key: r.title,
        title: r.title,
        category: r.category,
        tone: r.tone,
        icon: resourceIcons[resources.indexOf(r)],
        resource: null,
        demo: r,
      }));
  const chips = live
    ? ["All Resources", ...(chipData.data?.categories.map((c) => c.name) ?? [])]
    : ["All Resources", "Healthcare", "Counselling", "Community", "Emergency"];
  const available = live ? (remote.data?.totalElements ?? 0) : filtered.length;
  function update(key: string, value: string) {
    const next = new URLSearchParams(params);
    next.set(key, value);
    setParams(next);
  }
  return (
    <>
      <Header />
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
            {available} resources available
          </p>
        </div>
        <div className="flex flex-wrap gap-3 mb-8">
          {chips.map((c) => (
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
              key={r.key}
              className="card border-0 min-h-[220px] p-6 flex flex-col"
            >
              <div className="flex justify-between items-center">
                <IconTile icon={r.icon} tone={r.tone} />
                <span className="rounded-full bg-mist text-primary text-[11px] font-bold uppercase px-5 py-1">
                  {r.category}
                </span>
              </div>
              <h3 className="text-xl mt-4">{r.title}</h3>
              <button
                className="small-link text-left border-t border-line mt-auto pt-3"
                onClick={() =>
                  r.resource ? setLiveDetail(r.resource) : "demo" in r && setDetail(r.demo)
                }
              >
                View Details →
              </button>
            </article>
          ))}
        </div>
        {(remote.loading || chipData.loading) && (
          <p className="text-muted">Loading resources…</p>
        )}
        {(remote.error || chipData.error) && (
          <p className="text-danger">{remote.error || chipData.error}</p>
        )}
        {!remote.loading && !remote.error && !filtered.length && <p>No matching resources.</p>}
      </main>
      {liveDetail && (
        <Dialog title={liveDetail.name} onClose={() => setLiveDetail(null)}>
          <ResourceDetails resource={liveDetail} />
        </Dialog>
      )}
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

/** Contact details of a resource (api mode). */
function ResourceDetails({ resource: r }: { resource: Resource }) {
  const place = [r.address, [r.postalCode, r.city].filter(Boolean).join(" ")]
    .filter(Boolean)
    .join(", ");
  return (
    <div className="space-y-3">
      {r.category && (
        <span className="rounded-full bg-mist text-primary text-[11px] font-bold uppercase px-5 py-1">
          {r.category.name}
        </span>
      )}
      {r.description && <p>{r.description}</p>}
      <dl className="grid grid-cols-[auto_1fr] gap-x-4 gap-y-2 text-sm">
        {place && (
          <>
            <dt className="font-bold">Address</dt>
            <dd>{place}</dd>
          </>
        )}
        {r.phone && (
          <>
            <dt className="font-bold">Phone</dt>
            <dd>
              <a className="small-link" href={`tel:${r.phone.replace(/[^+\d]/g, "")}`}>
                {r.phone}
              </a>
            </dd>
          </>
        )}
        {r.email && (
          <>
            <dt className="font-bold">Email</dt>
            <dd>
              <a className="small-link" href={`mailto:${r.email}`}>
                {r.email}
              </a>
            </dd>
          </>
        )}
        {r.website && (
          <>
            <dt className="font-bold">Website</dt>
            <dd>
              <a className="small-link" href={r.website} target="_blank" rel="noreferrer">
                {new URL(r.website).hostname}
              </a>
            </dd>
          </>
        )}
        {r.openingHours && (
          <>
            <dt className="font-bold">Opening hours</dt>
            <dd>{r.openingHours}</dd>
          </>
        )}
      </dl>
      {(r.emergencyNumber || r.category?.slug === "emergency") && (
        <Link className="btn" to="/emergency">
          Emergency Contacts
        </Link>
      )}
    </div>
  );
}
