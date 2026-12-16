import { useState } from "react";
import { Link } from "react-router-dom";
import { Plus, ClipboardList, Calendar, Star, ChevronDown } from "lucide-react";
import { Dialog, IconTile } from "../components/ui";
const sidebar = [
  ["Community Forum", "/forum"],
  ["Resource directory", "/resources"],
  ["Knowledge base", "/knowledge"],
  ["Volunteer Dashboard", "/dashboard"],
  ["Create Events", "/events/create"],
  ["Fundraising Hub", "/fundraising"],
  ["Fundraising Approvals", ""],
  ["MemBuddy Request", "/membuddy"],
  ["MemBuddy Notification", ""],
];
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
  const [detail, setDetail] = useState<{
    title: string;
    description: string;
  } | null>(null);
  const [joined, setJoined] = useState<string[]>([]);
  const open = (title: string, description: string) =>
    setDetail({ title, description });
  return (
    <main className="min-h-screen flex flex-col md:flex-row gap-7 md:pl-4 md:pr-10 pb-12">
      <aside className="bg-navy text-white px-4 py-8 md:w-[250px] shrink-0">
        <Link className="block text-center text-xl font-bold mb-12" to="/">
          Navigation Bar
        </Link>
        <nav className="flex flex-wrap md:block gap-3 space-y-0 md:space-y-2.5">
          {sidebar.map(([label, path]) =>
            path ? (
              <Link
                key={label}
                className="block rounded-lg bg-[#2c5364] px-4 py-3.5 text-center text-sm font-bold text-[#d3e2e8] hover:bg-primary"
                to={path}
              >
                {label}
              </Link>
            ) : (
              <button
                key={label}
                className="block w-full rounded-lg bg-[#2c5364] px-4 py-3.5 text-sm font-bold text-[#d3e2e8]"
                onClick={() =>
                  open(label, "No screen or API for this feature was supplied.")
                }
              >
                {label}
              </button>
            ),
          )}
        </nav>
      </aside>
      <div className="min-w-0 flex-1 pt-7 px-5 md:px-0">
        <div className="flex items-center justify-between gap-3 mb-7">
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
        <div className="grid gap-4 grid-cols-2 xl:grid-cols-4">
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
          <section className="card p-7">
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
          <section className="card p-7">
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
          <section className="card p-7">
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
          <section className="card p-7">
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
