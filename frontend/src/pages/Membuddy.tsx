// api-mode MemBuddy screens. They reuse the markup and classes of the demo
// MemBuddy screen in CompactPages.tsx; demo mode keeps using that screen.
import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { Bell, Check, Clock, MessageSquare, Pencil, Send, Trash2 } from "lucide-react";
import { CompactLayout } from "../layouts/Layouts";
import { DemoNotice } from "../components/ui";
import { useAuth } from "../auth/AuthContext";
import { useApiData } from "../hooks/useApiData";
import { errorMessage } from "../services/api";
import {
  deleteMessage,
  editMessage,
  getMyConversations,
  getMyMessages,
  getNotifications,
  getOpenRequests,
  markAllNotificationsRead,
  markNotificationRead,
  replyToMessage,
  sendMessage,
  setMessageDone,
} from "../services/membuddy";
import type { AppNotification, EmergencyContact, MembuddyMessage } from "../types/api";
import { timeAgo } from "../utils/time";

const quickMessages = ["I need help", "I need to talk", "I feel depressed", "I feel overwhelmed"];

/** "15 Dec · 10:30 PM", like the design. */
function stamp(iso: string) {
  const d = new Date(iso);
  return `${d.toLocaleDateString("en-GB", { day: "numeric", month: "short" })} · ${d.toLocaleTimeString("en-US", { hour: "numeric", minute: "2-digit" })}`;
}

/** Signed-in check shared by the screens below. */
function useSignedIn() {
  const { user, loading } = useAuth();
  return { user, loading };
}

function CrisisLine({ contacts }: { contacts: EmergencyContact[] }) {
  if (!contacts.length) return null;
  return (
    <p className="text-xs text-muted mt-3">
      In a crisis, call{" "}
      {contacts
        .filter((c) => c.number === "142" || c.number === "144")
        .map((c, i, list) => (
          <span key={c.number}>
            <a className="small-link text-xs" href={`tel:${c.number}`}>
              {c.number}
            </a>{" "}
            ({c.title.toLowerCase()}){i < list.length - 1 ? " or " : "."}
          </span>
        ))}
    </p>
  );
}

// ---------------------------------------------------------------------
// MemBuddy: share what's on your mind (any signed-in user)
// ---------------------------------------------------------------------

export function LiveMembuddy() {
  const { user, loading } = useSignedIn();
  const [reloadKey, setReloadKey] = useState(0);
  const mine = useApiData(user ? getMyMessages : null, [reloadKey, user?.id]);
  const [text, setText] = useState("");
  const [editId, setEditId] = useState<number | null>(null);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  if (loading) return <main className="p-12 text-muted">Loading…</main>;
  if (!user) return <Navigate to="/login" replace />;

  const messages = mine.data?.messages ?? [];
  const reload = () => setReloadKey((k) => k + 1);

  function run(action: () => Promise<unknown>, done?: string) {
    setBusy(true);
    setError("");
    action()
      .then(() => {
        if (done) setNotice(done);
        reload();
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setBusy(false));
  }

  function submit(e: FormEvent) {
    e.preventDefault();
    const content = text.trim();
    if (!content || busy) return;
    const id = editId;
    run(async () => {
      if (id !== null) await editMessage(id, content);
      else await sendMessage(content);
      setText("");
      setEditId(null);
    }, id !== null ? "Your message was updated." : "Your message was sent. A volunteer will reply here.");
  }

  return (
    <CompactLayout
      title="Membuddy"
      subtitle="Live chat support"
      description="A space to share what's on your mind."
      icon={MessageSquare}
    >
      <form className="card p-6" onSubmit={submit}>
        <h2 className="text-xl">Share your problem with us</h2>
        <p className="text-sm text-muted mt-1">
          Tell us how you’re feeling, or choose a quick message.
        </p>
        <div className="flex gap-3 items-center mt-4">
          <textarea
            className="field field-soft flex-1 min-h-20"
            aria-label="Message"
            placeholder="Type your message here..."
            value={text}
            onChange={(e) => setText(e.target.value)}
            maxLength={2000}
            required
          />
          <button className="btn bg-navy" disabled={busy}>
            <Send size={17} />
            {editId ? "Save" : "Send"}
          </button>
        </div>
        <p className="text-xs font-bold text-muted mt-4 mb-2">Quick messages</p>
        <div className="flex flex-wrap gap-2">
          {quickMessages.map((v) => (
            <button
              type="button"
              className="btn-outline bg-page flex-1 px-2 py-2"
              onClick={() => setText(v)}
              key={v}
            >
              {v}
            </button>
          ))}
        </div>
        <CrisisLine contacts={mine.data?.crisisContacts ?? []} />
        {notice && <DemoNotice>{notice}</DemoNotice>}
        {error && <p className="text-sm text-danger mt-3">{error}</p>}
      </form>
      <div className="flex justify-between items-center mt-5 mb-2">
        <h2 className="text-xl">Your messages</h2>
        <p className="text-sm text-muted">
          {messages.length} message{messages.length !== 1 ? "s" : ""}
        </p>
      </div>
      {mine.loading && !mine.data && <p className="text-muted">Loading messages…</p>}
      {mine.error && <p className="text-danger">{mine.error}</p>}
      <div className="space-y-3">
        {messages.map((m) => {
          const done = m.status === "DONE";
          return (
            <article className="card p-6" key={m.id}>
              <div className="flex items-center justify-between gap-2">
                <span className="flex gap-2 items-center text-sm text-muted">
                  <Clock size={15} />
                  {stamp(m.createdAt)}
                </span>
                <button
                  className="btn-outline bg-page py-1.5"
                  disabled={busy}
                  onClick={() => run(() => setMessageDone(m.id, !done))}
                >
                  <Check size={15} />
                  {done ? "Done" : "Mark done"}
                </button>
              </div>
              <p className={`rounded-lg bg-page p-4 mt-2 text-sm ${done ? "line-through" : ""}`}>
                {m.content}
              </p>
              <Thread message={m} myId={user.id} />
              {m.canReply && (
                <ReplyBox
                  messageId={m.id}
                  label="Reply in this conversation"
                  placeholder={m.replies.length ? "Write a reply..." : "Add more details..."}
                  onReplied={reload}
                />
              )}
              <div className="flex gap-2 justify-end mt-3">
                {m.canEdit && (
                  <button
                    className="btn-outline py-1.5"
                    onClick={() => {
                      setEditId(m.id);
                      setText(m.content);
                      setNotice("");
                    }}
                  >
                    <Pencil size={14} /> Edit
                  </button>
                )}
                <button
                  className="btn-outline text-danger py-1.5"
                  disabled={busy}
                  onClick={() => {
                    if (editId === m.id) {
                      setEditId(null);
                      setText("");
                    }
                    run(() => deleteMessage(m.id));
                  }}
                >
                  <Trash2 size={14} /> Delete
                </button>
              </div>
            </article>
          );
        })}
      </div>
    </CompactLayout>
  );
}

// ---------------------------------------------------------------------
// MemBuddy Requests: open messages for volunteers, specialists and admins
// ---------------------------------------------------------------------

export function MembuddyRequests() {
  const { user, loading } = useSignedIn();
  const { hasRole } = useAuth();
  const [reloadKey, setReloadKey] = useState(0);
  const helper = hasRole("VOLUNTEER", "SPECIALIST", "ADMIN");
  const requests = useApiData(user && helper ? getOpenRequests : null, [reloadKey, user?.id]);
  const conversations = useApiData(user && helper ? getMyConversations : null, [reloadKey, user?.id]);
  const reload = () => setReloadKey((k) => k + 1);

  if (loading) return <main className="p-12 text-muted">Loading…</main>;
  if (!user) return <Navigate to="/login" replace />;

  return (
    <CompactLayout
      title="MemBuddy Notifications"
      subtitle="People who need help or someone to talk to"
      description="Caregivers and patients reach out here. A kind, calm reply makes a difference."
      icon={MessageSquare}
    >
      {!helper ? (
        <div className="card p-6">
          <p>Only volunteers and specialists can answer MemBuddy messages.</p>
          <Link className="small-link inline-block mt-3" to="/membuddy">
            Share your own message →
          </Link>
        </div>
      ) : (
        <>
          <h2 className="text-xl mb-2">Open requests</h2>
          {requests.loading && !requests.data && <p className="text-muted">Loading messages…</p>}
          {requests.error && <p className="text-danger">{requests.error}</p>}
          {requests.data && !requests.data.length && (
            <div className="card p-6 text-muted">No open messages right now.</div>
          )}
          <div className="space-y-3">
            {(requests.data ?? []).map((m) => (
              <RequestCard key={m.id} message={m} myId={user.id} onReplied={reload} />
            ))}
          </div>
          <h2 className="text-xl mt-6 mb-2">Your conversations</h2>
          {conversations.error && <p className="text-danger">{conversations.error}</p>}
          {conversations.data && !conversations.data.length && (
            <div className="card p-6 text-muted">
              Conversations you reply to stay here, also after they are marked done.
            </div>
          )}
          <div className="space-y-3">
            {(conversations.data ?? []).map((m) => (
              <RequestCard key={m.id} message={m} myId={user.id} onReplied={reload} />
            ))}
          </div>
        </>
      )}
    </CompactLayout>
  );
}

function RequestCard({
  message: m,
  myId,
  onReplied,
}: {
  message: MembuddyMessage;
  myId: number;
  onReplied: () => void;
}) {
  const done = m.status === "DONE";
  return (
    <article className="card p-6">
      <div className="flex items-center justify-between gap-2">
        <span className="flex gap-2 items-center text-sm font-bold">
          <span className="rounded-full size-8 bg-mist text-primary flex items-center justify-center">
            {m.author.initial}
          </span>
          {m.author.firstName}
          {done && (
            <span className="rounded-full bg-page px-2 py-0.5 text-xs text-muted">
              <Check size={12} className="inline" /> Done
            </span>
          )}
        </span>
        <span className="flex gap-2 items-center text-sm text-muted">
          <Clock size={15} />
          {stamp(m.createdAt)}
        </span>
      </div>
      <p className="rounded-lg bg-page p-4 mt-3 text-sm">{m.content}</p>
      <Thread message={m} myId={myId} />
      {m.canReply && (
        <ReplyBox
          messageId={m.id}
          label={`Reply to ${m.author.firstName}`}
          placeholder="Write a kind reply..."
          onReplied={onReplied}
        />
      )}
    </article>
  );
}

/** The replies of a conversation; the viewer's own ones are labelled "You". */
function Thread({ message: m, myId }: { message: MembuddyMessage; myId: number }) {
  return (
    <>
      {m.replies.map((r) => {
        const mine = r.responder.id === myId;
        const byAuthor = r.responder.id === m.author.id;
        return (
          <p
            key={r.id}
            className={`rounded-lg p-3 mt-2 text-sm ${byAuthor ? "bg-page" : "bg-mist"}`}
          >
            <strong>{mine ? "You" : r.responder.firstName}: </strong>
            {r.content}
          </p>
        );
      })}
    </>
  );
}

function ReplyBox({
  messageId,
  label,
  placeholder,
  onReplied,
}: {
  messageId: number;
  label: string;
  placeholder: string;
  onReplied: () => void;
}) {
  const [reply, setReply] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  return (
    <>
      <form
        className="flex gap-3 items-center mt-3"
        onSubmit={(e) => {
          e.preventDefault();
          if (!reply.trim() || busy) return;
          setBusy(true);
          setError("");
          replyToMessage(messageId, reply.trim())
            .then(() => {
              setReply("");
              onReplied();
            })
            .catch((err) => setError(errorMessage(err)))
            .finally(() => setBusy(false));
        }}
      >
        <textarea
          className="field field-soft flex-1 min-h-14"
          aria-label={label}
          placeholder={placeholder}
          value={reply}
          onChange={(e) => setReply(e.target.value)}
          maxLength={2000}
          required
        />
        <button className="btn bg-navy" disabled={busy}>
          <Send size={17} /> Reply
        </button>
      </form>
      {error && <p className="text-sm text-danger mt-2">{error}</p>}
    </>
  );
}

// ---------------------------------------------------------------------
// Notifications ("MemBuddy Notification" in the sidebar)
// ---------------------------------------------------------------------

/** Frontend page for a notification's link (backend links can be more specific). */
function pageFor(link: string | null): string | null {
  if (!link) return null;
  if (link.startsWith("/membuddy/requests")) return "/membuddy/requests";
  if (link.startsWith("/membuddy")) return "/membuddy";
  if (/^\/(events|support-requests|volunteer)/.test(link)) return "/dashboard";
  if (link.startsWith("/fundraising")) return "/fundraising";
  if (link.startsWith("/forum")) return "/forum";
  return null;
}

export function Notifications() {
  const { user, loading } = useSignedIn();
  const navigate = useNavigate();
  const [reloadKey, setReloadKey] = useState(0);
  const list = useApiData(user ? () => getNotifications() : null, [reloadKey, user?.id]);
  const [error, setError] = useState("");

  if (loading) return <main className="p-12 text-muted">Loading…</main>;
  if (!user) return <Navigate to="/login" replace />;

  const items = list.data?.content ?? [];
  const unread = items.filter((n) => !n.read).length;

  function open(n: AppNotification) {
    const target = pageFor(n.link);
    const go = () => target && navigate(target);
    if (n.read) return go();
    markNotificationRead(n.id)
      .then(() => {
        setReloadKey((k) => k + 1);
        go();
      })
      .catch((e) => setError(errorMessage(e)));
  }

  return (
    <CompactLayout
      title="Notifications"
      subtitle="What's new for you"
      description="Replies, requests, events and updates."
      icon={Bell}
    >
      <div className="flex justify-between items-center mb-3">
        <p className="text-sm text-muted">
          {unread} unread notification{unread !== 1 ? "s" : ""}
        </p>
        {unread > 0 && (
          <button
            className="btn-outline bg-page py-1.5"
            onClick={() =>
              markAllNotificationsRead()
                .then(() => setReloadKey((k) => k + 1))
                .catch((e) => setError(errorMessage(e)))
            }
          >
            <Check size={15} /> Mark all as read
          </button>
        )}
      </div>
      {error && <p className="text-sm text-danger mb-3">{error}</p>}
      {list.loading && !list.data && <p className="text-muted">Loading notifications…</p>}
      {list.error && <p className="text-danger">{list.error}</p>}
      {list.data && !items.length && <div className="card p-6 text-muted">No notifications yet.</div>}
      <div className="space-y-3">
        {items.map((n) => (
          <button
            key={n.id}
            className={`card w-full text-left p-5 flex items-start gap-3 ${n.read ? "" : "border-primary"}`}
            onClick={() => open(n)}
          >
            <span
              className={`mt-1.5 size-2.5 shrink-0 rounded-full ${n.read ? "bg-line" : "bg-primary"}`}
              aria-label={n.read ? "Read" : "Unread"}
            />
            <span className="flex-1">
              <span className={`block text-sm ${n.read ? "" : "font-bold"}`}>{n.title}</span>
              <span className="block text-xs text-muted mt-1">{timeAgo(n.createdAt)}</span>
            </span>
          </button>
        ))}
      </div>
    </CompactLayout>
  );
}
