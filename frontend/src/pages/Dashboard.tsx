import { useState, type FormEvent, type ReactNode } from "react";
import { Link, Navigate } from "react-router-dom";
import { Plus, ClipboardList, Calendar, Star, ChevronDown } from "lucide-react";
import { Dialog, IconTile } from "../components/ui";
import { Header } from "../layouts/Layouts";
import { useAuth } from "../auth/AuthContext";
import { config } from "../config/env";
import { useApiData } from "../hooks/useApiData";
import { errorMessage } from "../services/api";
import {
  acceptEvent,
  acceptRequest,
  completeRequest,
  getDashboard,
  getMyTasks,
  getOpenRequests,
  getUpcomingEvents,
  logHours,
  releaseRequest,
  withdrawFromEvent,
} from "../services/volunteer";
import type { EventItem, SupportRequest, TaskStatus } from "../types/api";
const stats = [
  {
    label: "VERIFIED HOURS",
    value: "80 hrs",
    note: "You’re making a difference!",
    icon: Plus,
    tone: "teal",
  },
  {
    label: "ACTIVE TASKS",
    value: "3",
    note: "Tasks assigned to you",
    icon: ClipboardList,
    tone: "purple",
  },
  {
    label: "UPCOMING EVENTS",
    value: "2",
    note: "Events you can join",
    icon: Calendar,
    tone: "gold",
  },
  {
    label: "BADGES EARNED",
    value: "3",
    note: "Keep up the great work",
    icon: Star,
    tone: "red",
  },
];
const requests = [
  {
    title: "Grocery shopping support",
    description: "Help with weekly groceries",
    when: "Today",
  },
  {
    title: "Friendly visit with Colin",
    description: "Conversation and companionship",
    when: "Tomorrow",
  },
];
const tasks = [
  {
    title: "Pharmacy + grocery delivery",
    status: "Completed",
    tone: "bg-[#e6f3eb] text-[#377b64]",
  },
  {
    title: "Friendly visit with Colin",
    status: "Upcoming",
    tone: "bg-[#fcf2e3] text-[#9c763b]",
  },
  {
    title: "Community activity support",
    status: "Pending",
    tone: "bg-[#eceef6] text-[#62749b]",
  },
];
const events = [
  {
    day: 15,
    title: "Community Walk",
    info: "10:00 AM · Linz",
    need: "2 volunteers needed",
  },
  {
    day: 21,
    title: "Community Lunch",
    info: "12:00 PM · Linz",
    need: "3 volunteers needed",
  },
];

export default function Dashboard() {
  return (
    <>
      <Header />
      {config.mode === "api" ? <LiveOverview /> : <VolunteerOverview />}
    </>
  );
}

function VolunteerOverview() {
  const [detail, setDetail] = useState<{
    title: string;
    description: string;
  } | null>(null);
  const [joined, setJoined] = useState<string[]>([]);
  const open = (title: string, description: string) =>
    setDetail({ title, description });
  return (
    <main className="min-h-screen pb-12 lg:pl-7 lg:pr-10">
      <div className="min-w-0 pt-7 px-5 lg:px-0">
        <div className="flex flex-wrap items-center justify-between gap-3 mb-7">
          <div>
            <h1 className="text-[30px]">Welcome back, Name</h1>
            <p className="text-muted mt-1">
              Here’s your volunteering overview for today.
            </p>
          </div>
          <Link className="btn-outline text-xs" to="/login">
            {" "}
            <span className="rounded-full bg-mist p-1.5">N</span> Volunteer{" "}
            <ChevronDown size={16} />
          </Link>
        </div>
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {stats.map((s) => (
            <article className="card p-5" key={s.label}>
              <div className="flex gap-3 items-center">
                <IconTile icon={s.icon} tone={s.tone} />
                <div>
                  <p className="text-xs text-muted">{s.label}</p>
                  <h2 className="text-[28px]">{s.value}</h2>
                </div>
              </div>
              <p className="text-xs text-muted mt-2">{s.note}</p>
            </article>
          ))}
        </div>
        <div className="grid gap-5 mt-6 xl:grid-cols-[1.75fr_1fr]">
          <section className="card min-w-0 p-4 sm:p-7">
            <div className="flex justify-between">
              <div>
                <h2 className="text-xl">Shared Support Requests</h2>
                <p className="text-xs text-muted mt-2">
                  Requests waiting for volunteer support
                </p>
              </div>
              <span className="rounded-full bg-[#e6f3eb] text-[#377b64] text-xs font-bold px-4 py-2 h-fit">
                ● Online
              </span>
            </div>
            <div className="overflow-x-auto mt-4">
              <table className="w-full text-left text-sm">
                <thead className="text-xs text-muted border-y border-line">
                  <tr>
                    <th className="py-3">REQUEST</th>
                    <th>WHEN</th>
                    <th>ACTION</th>
                  </tr>
                </thead>
                <tbody>
                  {requests.map((r, i) => (
                    <tr className="border-b border-line" key={r.title}>
                      <td className="py-4 pr-3">
                        <strong>{r.title}</strong>
                        <p className="text-xs text-muted mt-1">
                          {r.description}
                        </p>
                      </td>
                      <td>{r.when}</td>
                      <td>
                        <button
                          className={i ? "btn-outline py-2" : "btn py-2"}
                          onClick={() => open(r.title, r.description)}
                        >
                          View request
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <button
              className="small-link mt-5"
              onClick={() =>
                open(
                  "Support requests",
                  "All supplied prototype requests are shown here.",
                )
              }
            >
              View all requests →
            </button>
          </section>
          <section className="card min-w-0 p-4 sm:p-7">
            <h2 className="text-xl">Rewards &amp; Badges</h2>
            <p className="text-xs text-muted mt-2">
              Your verified volunteering progress
            </p>
            <p className="mt-4">
              <strong className="text-[28px]">80</strong>{" "}
              <span className="text-muted font-bold text-sm">/ 250 hours</span>
            </p>
            <div className="h-3 rounded-full bg-line mt-2">
              <div className="w-[32%] bg-[#75a3a6] h-full rounded-full" />
            </div>
            <p className="text-xs text-muted mt-2">
              32% towards your next milestone
            </p>
            <div className="border-t border-line mt-5 pt-4">
              <h3 className="text-sm">Your badges</h3>
              <div className="grid grid-cols-3 gap-3 mt-3">
                {["Good Listener", "Helping Hand", "10+ Hours"].map((v, i) => (
                  <div
                    className="rounded-lg bg-page border border-line p-3 text-center"
                    key={v}
                  >
                    <div className="text-primary">{["★", "♥", "✦"][i]}</div>
                    <p className="text-[10px] text-muted mt-1">{v}</p>
                  </div>
                ))}
              </div>
            </div>
          </section>
          <section className="card min-w-0 p-4 sm:p-7">
            <h2 className="text-xl">Local Volunteer Tasks</h2>
            <p className="text-xs text-muted mt-2">
              Your assigned tasks and their progress
            </p>
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left mt-4">
                <thead className="text-xs text-muted border-b border-line">
                  <tr>
                    <th className="py-2">TASK</th>
                    <th>STATUS</th>
                    <th>DETAILS</th>
                  </tr>
                </thead>
                <tbody>
                  {tasks.map((t) => (
                    <tr key={t.title} className="border-b border-line">
                      <td className="font-bold py-4 pr-2">{t.title}</td>
                      <td>
                        <span
                          className={`rounded-full px-3 py-1 text-xs font-bold ${t.tone}`}
                        >
                          {t.status}
                        </span>
                      </td>
                      <td>
                        <button
                          className="small-link"
                          onClick={() => open(t.title, t.status)}
                        >
                          View →
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <button
              className="small-link mt-4"
              onClick={() =>
                open(
                  "Local Volunteer Tasks",
                  "All supplied tasks are shown here.",
                )
              }
            >
              View all tasks →
            </button>
          </section>
          <section className="card min-w-0 p-4 sm:p-7">
            <h2 className="text-xl">Accept Events</h2>
            <p className="text-xs text-muted mt-2 mb-5">
              Find an event to volunteer at
            </p>
            {events.map((e) => (
              <button
                className="flex w-full text-left items-center gap-3 bg-page rounded-lg p-4 border border-line mb-3"
                key={e.title}
                onClick={() => open(e.title, e.info + " · " + e.need)}
              >
                <div className="rounded-lg bg-mist px-3 py-2 text-center font-bold text-primary">
                  <p className="text-xs">JUN</p>
                  <p className="text-xl">{e.day}</p>
                </div>
                <div>
                  <h3 className="text-sm">{e.title}</h3>
                  <p className="text-xs text-muted mt-1">{e.info}</p>
                  <p className="text-xs text-muted">
                    {joined.includes(e.title) ? "Selected in preview" : e.need}
                  </p>
                </div>
              </button>
            ))}
            <button
              className="small-link"
              onClick={() =>
                open("Events", "Both events from the design appear above.")
              }
            >
              Browse all events →
            </button>
          </section>
        </div>
      </div>
      {detail && (
        <Dialog title={detail.title} onClose={() => setDetail(null)}>
          <p>{detail.description}</p>
          {events.some((e) => e.title === detail.title) && (
            <button
              className="btn mt-4"
              onClick={() => {
                setJoined((v) => [...v, detail.title]);
                setDetail(null);
              }}
            >
              Select event (preview)
            </button>
          )}
          <p className="text-xs text-muted mt-4">
            Prototype data only. No request is sent.
          </p>
        </Dialog>
      )}
    </main>
  );
}

// =====================================================================
// api mode: the same dashboard, filled from the backend
// =====================================================================

const taskTones: Record<TaskStatus, string> = {
  COMPLETED: "bg-[#e6f3eb] text-[#377b64]",
  UPCOMING: "bg-[#fcf2e3] text-[#9c763b]",
  PENDING: "bg-[#eceef6] text-[#62749b]",
};
const taskLabels: Record<TaskStatus, string> = {
  COMPLETED: "Completed",
  UPCOMING: "Upcoming",
  PENDING: "Pending",
};
/** Hour milestones for the progress bar (same thresholds as the hour badges). */
const milestones = [10, 50, 250];

/** "Today", "Tomorrow", "Fri 18 Dec" or "Flexible". */
function whenLabel(iso: string | null) {
  if (!iso) return "Flexible";
  const d = new Date(iso);
  const today = new Date();
  const tomorrow = new Date();
  tomorrow.setDate(today.getDate() + 1);
  if (d.toDateString() === today.toDateString()) return "Today";
  if (d.toDateString() === tomorrow.toDateString()) return "Tomorrow";
  return d.toLocaleDateString(undefined, { weekday: "short", day: "numeric", month: "short" });
}
function timeLabel(iso: string) {
  return new Date(iso).toLocaleTimeString(undefined, { hour: "numeric", minute: "2-digit" });
}
function needLabel(e: EventItem) {
  if (e.acceptedByMe) return "You're volunteering";
  if (e.spotsLeft === null) return "No volunteers needed";
  if (e.spotsLeft === 0) return "All spots taken";
  return `${e.spotsLeft} volunteer${e.spotsLeft === 1 ? "" : "s"} needed`;
}

type Detail =
  | { kind: "request"; item: SupportRequest }
  | { kind: "task"; item: SupportRequest }
  | { kind: "event"; item: EventItem }
  | null;

function LiveOverview() {
  const { user, loading, hasRole } = useAuth();
  if (loading) return <main className="p-12 text-muted">Loading…</main>;
  if (!user) return <Navigate to="/login" replace />;
  if (!hasRole("VOLUNTEER")) {
    return (
      <main className="p-12">
        <h1 className="text-[30px]">Volunteer Dashboard</h1>
        <p className="text-muted mt-2">
          This dashboard is for volunteers. You are signed in as{" "}
          {user.role.toLowerCase()}.
        </p>
        <Link className="small-link inline-block mt-4" to="/">
          Back to home
        </Link>
      </main>
    );
  }
  return <LiveVolunteerOverview firstName={user.fullName.split(" ")[0]} />;
}

function LiveVolunteerOverview({ firstName }: { firstName: string }) {
  const [reloadKey, setReloadKey] = useState(0);
  const [all, setAll] = useState({ requests: false, tasks: false, events: false });
  const [detail, setDetail] = useState<Detail>(null);
  const stats = useApiData(getDashboard, [reloadKey]);
  const requests = useApiData(() => getOpenRequests(all.requests ? 20 : 3), [reloadKey, all.requests]);
  const tasks = useApiData(() => getMyTasks(all.tasks ? 20 : 3), [reloadKey, all.tasks]);
  const events = useApiData(() => getUpcomingEvents(all.events ? 20 : 2), [reloadKey, all.events]);
  const reload = () => setReloadKey((k) => k + 1);

  const hours = Number(stats.data?.verifiedHours ?? 0);
  const target = milestones.find((m) => m > hours) ?? milestones[milestones.length - 1];
  const percent = Math.min(100, Math.round((hours / target) * 100));
  const statCards = [
    { label: "VERIFIED HOURS", value: `${hours} hrs`, note: "You’re making a difference!", icon: Plus, tone: "teal" },
    { label: "ACTIVE TASKS", value: String(stats.data?.activeTasks ?? "–"), note: "Tasks assigned to you", icon: ClipboardList, tone: "purple" },
    { label: "UPCOMING EVENTS", value: String(stats.data?.upcomingEvents ?? "–"), note: "Events you can join", icon: Calendar, tone: "gold" },
    { label: "BADGES EARNED", value: String(stats.data?.badgesEarned ?? "–"), note: "Keep up the great work", icon: Star, tone: "red" },
  ];
  const loadError = stats.error || requests.error || tasks.error || events.error;

  return (
    <main className="min-h-screen pb-12 lg:pl-7 lg:pr-10">
      <div className="min-w-0 pt-7 px-5 lg:px-0">
        <div className="flex flex-wrap items-center justify-between gap-3 mb-7">
          <div>
            <h1 className="text-[30px]">Welcome back, {firstName}</h1>
            <p className="text-muted mt-1">
              Here’s your volunteering overview for today.
            </p>
          </div>
          <span className="btn-outline text-xs">
            <span className="rounded-full bg-mist p-1.5">{firstName[0]}</span> Volunteer{" "}
            <ChevronDown size={16} />
          </span>
        </div>
        {loadError && <p className="text-danger mb-4">{loadError}</p>}
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {statCards.map((s) => (
            <article className="card p-5" key={s.label}>
              <div className="flex gap-3 items-center">
                <IconTile icon={s.icon} tone={s.tone} />
                <div>
                  <p className="text-xs text-muted">{s.label}</p>
                  <h2 className="text-[28px]">{s.value}</h2>
                </div>
              </div>
              <p className="text-xs text-muted mt-2">{s.note}</p>
            </article>
          ))}
        </div>
        <div className="grid gap-5 mt-6 xl:grid-cols-[1.75fr_1fr]">
          <section className="card min-w-0 p-4 sm:p-7">
            <div className="flex justify-between">
              <div>
                <h2 className="text-xl">Shared Support Requests</h2>
                <p className="text-xs text-muted mt-2">
                  Requests waiting for volunteer support
                </p>
              </div>
              <span className="rounded-full bg-[#e6f3eb] text-[#377b64] text-xs font-bold px-4 py-2 h-fit">
                ● Online
              </span>
            </div>
            <div className="overflow-x-auto mt-4">
              <table className="w-full text-left text-sm">
                <thead className="text-xs text-muted border-y border-line">
                  <tr>
                    <th className="py-3">REQUEST</th>
                    <th>WHEN</th>
                    <th>ACTION</th>
                  </tr>
                </thead>
                <tbody>
                  {(requests.data?.content ?? []).map((r, i) => (
                    <tr className="border-b border-line" key={r.id}>
                      <td className="py-4 pr-3">
                        <strong>{r.title}</strong>
                        <p className="text-xs text-muted mt-1">{r.description}</p>
                      </td>
                      <td>{whenLabel(r.neededAt)}</td>
                      <td>
                        <button
                          className={i ? "btn-outline py-2" : "btn py-2"}
                          onClick={() => setDetail({ kind: "request", item: r })}
                        >
                          View request
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {requests.data && !requests.data.content.length && (
                <p className="text-sm text-muted mt-4">No open requests right now.</p>
              )}
            </div>
            {(requests.data?.totalElements ?? 0) > 3 && (
              <button
                className="small-link mt-5"
                onClick={() => setAll((a) => ({ ...a, requests: !a.requests }))}
              >
                {all.requests ? "Show fewer requests ↑" : "View all requests →"}
              </button>
            )}
          </section>
          <section className="card min-w-0 p-4 sm:p-7">
            <h2 className="text-xl">Rewards &amp; Badges</h2>
            <p className="text-xs text-muted mt-2">
              Your verified volunteering progress
            </p>
            <p className="mt-4">
              <strong className="text-[28px]">{hours}</strong>{" "}
              <span className="text-muted font-bold text-sm">/ {target} hours</span>
            </p>
            <div className="h-3 rounded-full bg-line mt-2">
              <div className="bg-[#75a3a6] h-full rounded-full" style={{ width: `${percent}%` }} />
            </div>
            <p className="text-xs text-muted mt-2">
              {percent}% towards your next milestone
            </p>
            {!!stats.data?.pendingHours && (
              <p className="text-xs text-muted mt-1">
                {stats.data.pendingHours} hours waiting for verification
              </p>
            )}
            <div className="border-t border-line mt-5 pt-4">
              <h3 className="text-sm">Your badges</h3>
              <p className="text-xs text-muted mt-3">
                No badges yet. Badges for verified hours and completed tasks are coming soon.
              </p>
            </div>
          </section>
          <section className="card min-w-0 p-4 sm:p-7">
            <h2 className="text-xl">Local Volunteer Tasks</h2>
            <p className="text-xs text-muted mt-2">
              Your assigned tasks and their progress
            </p>
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left mt-4">
                <thead className="text-xs text-muted border-b border-line">
                  <tr>
                    <th className="py-2">TASK</th>
                    <th>STATUS</th>
                    <th>DETAILS</th>
                  </tr>
                </thead>
                <tbody>
                  {(tasks.data?.content ?? []).map((t) => {
                    const status = t.taskStatus ?? "PENDING";
                    return (
                      <tr key={t.id} className="border-b border-line">
                        <td className="font-bold py-4 pr-2">{t.title}</td>
                        <td>
                          <span className={`rounded-full px-3 py-1 text-xs font-bold ${taskTones[status]}`}>
                            {taskLabels[status]}
                          </span>
                        </td>
                        <td>
                          <button
                            className="small-link"
                            onClick={() => setDetail({ kind: "task", item: t })}
                          >
                            View →
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
              {tasks.data && !tasks.data.content.length && (
                <p className="text-sm text-muted mt-4">
                  No tasks yet. Accept a support request to get started.
                </p>
              )}
            </div>
            {(tasks.data?.totalElements ?? 0) > 3 && (
              <button
                className="small-link mt-4"
                onClick={() => setAll((a) => ({ ...a, tasks: !a.tasks }))}
              >
                {all.tasks ? "Show fewer tasks ↑" : "View all tasks →"}
              </button>
            )}
          </section>
          <section className="card min-w-0 p-4 sm:p-7">
            <h2 className="text-xl">Accept Events</h2>
            <p className="text-xs text-muted mt-2 mb-5">
              Find an event to volunteer at
            </p>
            {(events.data?.content ?? []).map((e) => {
              const d = new Date(e.startsAt);
              return (
                <button
                  className="flex w-full text-left items-center gap-3 bg-page rounded-lg p-4 border border-line mb-3"
                  key={e.id}
                  onClick={() => setDetail({ kind: "event", item: e })}
                >
                  <div className="rounded-lg bg-mist px-3 py-2 text-center font-bold text-primary">
                    <p className="text-xs">
                      {d.toLocaleDateString("en", { month: "short" }).toUpperCase()}
                    </p>
                    <p className="text-xl">{d.getDate()}</p>
                  </div>
                  <div>
                    <h3 className="text-sm">{e.title}</h3>
                    <p className="text-xs text-muted mt-1">
                      {timeLabel(e.startsAt)} · {e.location}
                    </p>
                    <p className="text-xs text-muted">{needLabel(e)}</p>
                  </div>
                </button>
              );
            })}
            {events.data && !events.data.content.length && (
              <p className="text-sm text-muted mb-3">No upcoming events yet.</p>
            )}
            <div className="flex flex-wrap gap-4">
              {(events.data?.totalElements ?? 0) > 2 && (
                <button
                  className="small-link"
                  onClick={() => setAll((a) => ({ ...a, events: !a.events }))}
                >
                  {all.events ? "Show fewer events ↑" : "Browse all events →"}
                </button>
              )}
              <Link className="small-link" to="/events/create">
                Create an event →
              </Link>
            </div>
          </section>
        </div>
      </div>
      {detail && (
        <LiveDetailDialog
          detail={detail}
          onClose={() => setDetail(null)}
          onChanged={() => {
            setDetail(null);
            reload();
          }}
        />
      )}
    </main>
  );
}

/** Dialog for a request, task or event, with the actions the backend allows. */
function LiveDetailDialog({
  detail,
  onClose,
  onChanged,
}: {
  detail: NonNullable<Detail>;
  onClose: () => void;
  onChanged: () => void;
}) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [hoursValue, setHoursValue] = useState("");

  function run(action: () => Promise<unknown>, done?: string) {
    setBusy(true);
    setError("");
    action()
      .then(() => (done ? setNotice(done) : onChanged()))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setBusy(false));
  }

  let body: ReactNode;
  let actions: ReactNode = null;
  if (detail.kind === "event") {
    const e = detail.item;
    body = (
      <>
        <p className="whitespace-pre-line">{e.details}</p>
        <p className="text-sm text-muted mt-3">
          {new Date(e.startsAt).toLocaleString(undefined, {
            weekday: "short",
            day: "numeric",
            month: "short",
            hour: "numeric",
            minute: "2-digit",
          })}{" "}
          · {e.location}
        </p>
        <p className="text-sm text-muted">Contact: {e.contactInfo}</p>
        <p className="text-sm text-muted">{needLabel(e)}</p>
      </>
    );
    if (e.acceptedByMe) {
      actions = (
        <button className="btn-outline" disabled={busy} onClick={() => run(() => withdrawFromEvent(e.id))}>
          Withdraw
        </button>
      );
    } else if (e.spotsLeft) {
      actions = (
        <button className="btn" disabled={busy} onClick={() => run(() => acceptEvent(e.id))}>
          Accept event
        </button>
      );
    }
  } else {
    const r = detail.item;
    body = (
      <>
        {r.description && <p>{r.description}</p>}
        <p className="text-sm text-muted mt-3">
          When: {whenLabel(r.neededAt)}
          {r.location ? ` · ${r.location}` : ""}
        </p>
        <p className="text-sm text-muted">Requested by {r.requester.name.split(" ")[0]}</p>
      </>
    );
    if (detail.kind === "request" && r.canAccept) {
      actions = (
        <button className="btn" disabled={busy} onClick={() => run(() => acceptRequest(r.id))}>
          Accept request
        </button>
      );
    } else if (detail.kind === "task" && r.status === "ASSIGNED") {
      actions = (
        <div className="flex flex-wrap gap-3">
          <button className="btn" disabled={busy} onClick={() => run(() => completeRequest(r.id))}>
            Mark completed
          </button>
          <button className="btn-outline" disabled={busy} onClick={() => run(() => releaseRequest(r.id))}>
            Hand back
          </button>
        </div>
      );
    } else if (detail.kind === "task" && r.status === "COMPLETED" && !notice) {
      actions = (
        <form
          className="flex flex-wrap items-end gap-3"
          onSubmit={(ev: FormEvent) => {
            ev.preventDefault();
            const hours = Number(hoursValue);
            if (!(hours > 0)) return setError("Enter the number of hours.");
            run(
              () => logHours({ supportRequestId: r.id, hours }),
              "Thank you! Your hours were sent to the requester for verification.",
            );
          }}
        >
          <label className="text-sm">
            <span className="form-label">Hours spent</span>
            <input
              className="field w-32"
              type="number"
              min="0.25"
              max="24"
              step="0.25"
              value={hoursValue}
              onChange={(ev) => setHoursValue(ev.target.value)}
              required
            />
          </label>
          <button className="btn" disabled={busy}>
            Log hours
          </button>
        </form>
      );
    }
  }

  return (
    <Dialog title={detail.item.title} onClose={notice ? onChanged : onClose}>
      {body}
      {actions && <div className="mt-5">{actions}</div>}
      {notice && <p className="mt-4 rounded-lg bg-mist p-3 text-sm text-primary">{notice}</p>}
      {error && <p className="mt-4 text-sm text-danger">{error}</p>}
    </Dialog>
  );
}
