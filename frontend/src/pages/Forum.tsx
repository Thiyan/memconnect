import { ValidatedForm } from "../components/Forms";
import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Header } from "../layouts/Layouts";
import {
  Dialog,
  Field,
  PageIntro,
  SearchBox,
  TextArea,
} from "../components/ui";
import {
  demoAuthor,
  discussions,
  forumCategories,
  type Discussion,
} from "../data/demo";
import { useAuth } from "../auth/AuthContext";
import { config } from "../config/env";
import { useApiData } from "../hooks/useApiData";
import { errorMessage } from "../services/api";
import {
  addComment,
  createPost,
  deletePost,
  getForumCategories,
  getPost,
  getPosts,
  updatePost,
} from "../services/forum";
import type { PostSummary } from "../types/api";
import { timeAgo } from "../utils/time";
const dots = ["#29988b", "#8674ad", "#6086af", "#af8d48", "#d17b67"];
/** Category colour names from the backend -> the design's dot colours. */
const dotByColor: Record<string, string> = {
  teal: dots[0],
  purple: dots[1],
  blue: dots[2],
  amber: dots[3],
  red: dots[4],
};
/** api mode talks to the backend; demo mode keeps the local preview. */
const live = config.mode === "api";

interface Reply {
  id?: number;
  author: string;
  body: string;
}
/** A discussion card: the demo shape plus what the backend adds. */
type Post = Discussion & {
  canDelete?: boolean;
  replyCount?: number;
  /** Replies from the backend, loaded when "Show replies" is clicked. */
  replyList?: Reply[];
};

function fromApi(p: PostSummary): Post {
  return {
    id: p.id,
    author: p.author.name,
    time: timeAgo(p.createdAt),
    category: p.category?.name ?? "General Discussion",
    title: p.title,
    details: p.body,
    replies: [],
    own: p.canEdit,
    canDelete: p.canDelete,
    attachment: p.attachmentUrl ?? undefined,
    replyCount: p.replyCount,
  };
}

function DiscussionCard({
  post,
  onReply,
  onDelete,
  onEdit,
  onShowReplies,
}: {
  post: Post;
  onReply: (id: number, reply: string) => void | Promise<void>;
  onDelete: (id: number) => void;
  onEdit: (id: number, title: string, details: string) => void | Promise<void>;
  onShowReplies?: (id: number) => Promise<void>;
}) {
  const [reply, setReply] = useState("");
  const [editing, setEditing] = useState(false);
  const [replyError, setReplyError] = useState("");
  const [sending, setSending] = useState(false);
  return (
    <article className="rounded-2xl bg-white p-5 md:px-8 [overflow-wrap:anywhere]">
      <div className="flex flex-wrap items-center gap-4">
        <span className="rounded-full size-10 bg-mist text-primary flex items-center justify-center font-bold">
          {post.author[0]}
        </span>
        <div>
          <h3 className="text-sm">
            {post.author}
            {post.own && " (You)"}
          </h3>
          <p className="text-sm text-muted">
            {post.time} · {post.category}
          </p>
        </div>
        {(post.own || post.canDelete) && (
          <div className="ml-auto flex gap-3">
            {post.own && (
              <button className="small-link" onClick={() => setEditing(!editing)}>
                Edit
              </button>
            )}
            <button
              className="text-danger text-sm font-bold"
              onClick={() => onDelete(post.id)}
            >
              Delete
            </button>
          </div>
        )}
      </div>
      {editing ? (
        <ValidatedForm
          className="space-y-3 mt-4"
          fieldMap={{ body: "details" }}
          onValid={
            live
              ? undefined
              : (form) => {
                  const data = new FormData(form);
                  onEdit(
                    post.id,
                    String(data.get("title")),
                    String(data.get("details")),
                  );
                  setEditing(false);
                }
          }
          onSubmit={
            live
              ? async (form) => {
                  const data = new FormData(form);
                  await onEdit(
                    post.id,
                    String(data.get("title")),
                    String(data.get("details")),
                  );
                  setEditing(false);
                }
              : undefined
          }
        >
          <Field
            label="Topic / Headline"
            name="title"
            defaultValue={post.title}
            required
          />
          <TextArea
            label="Topic Details"
            name="details"
            placeholder="Write your question or share your experience..."
            defaultValue={post.details}
            required
          />
          <button className="btn">Save changes</button>
        </ValidatedForm>
      ) : (
        <>
          <h3 className="text-xl mt-4">{post.title}</h3>
          <p className="mt-2 text-[#59666e]">{post.details}</p>
        </>
      )}
      {post.attachment &&
        (live ? (
          <a
            className="small-link text-xs inline-block mt-2"
            href={post.attachment}
            target="_blank"
            rel="noreferrer"
          >
            Attachment →
          </a>
        ) : (
          <p className="text-xs text-muted mt-2">
            Attachment: {post.attachment} (filename preview only)
          </p>
        ))}
      {post.replies.map((r, i) => (
        <p key={i} className="mt-3 bg-page rounded-lg p-3 text-sm">
          <strong>You: </strong>
          {r}
        </p>
      ))}
      {post.replyList?.map((r, i) => (
        <p key={r.id ?? i} className="mt-3 bg-page rounded-lg p-3 text-sm">
          <strong>{r.author}: </strong>
          {r.body}
        </p>
      ))}
      {live && !post.replyList && !!post.replyCount && onShowReplies && (
        <button
          className="small-link text-sm mt-3"
          onClick={() => onShowReplies(post.id).catch((e) => setReplyError(errorMessage(e)))}
        >
          Show replies ({post.replyCount})
        </button>
      )}
      <form
        className="flex flex-col sm:flex-row gap-4 md:gap-8 mt-3"
        onSubmit={(e) => {
          e.preventDefault();
          if (!reply.trim() || sending) return;
          const result = onReply(post.id, reply.trim());
          if (!result) {
            setReply("");
            return;
          }
          setSending(true);
          setReplyError("");
          result
            .then(() => setReply(""))
            .catch((err) => setReplyError(errorMessage(err)))
            .finally(() => setSending(false));
        }}
      >
        <input
          className="field flex-1 border-primary py-3"
          aria-label="Reply"
          placeholder="Write a reply..."
          value={reply}
          onChange={(e) => setReply(e.target.value)}
          required
        />
        <button className="btn bg-navy min-w-24 md:min-w-36" disabled={sending}>
          Reply →
        </button>
      </form>
      {replyError && <p className="text-sm text-danger mt-2">{replyError}</p>}
    </article>
  );
}
export default function Forum() {
  const [posts, setPosts] = useState<Post[]>(live ? [] : discussions);
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState("");
  const [pending, setPending] = useState<number | null>(null);
  const [reloadKey, setReloadKey] = useState(0);
  const [actionError, setActionError] = useState("");
  const { user } = useAuth();
  const navigate = useNavigate();

  // ---- api mode: categories and posts from the backend ----
  const categories = useApiData(live ? getForumCategories : null, [reloadKey]);
  const categoryId = categories.data?.find((c) => c.name === category)?.id;
  const remote = useApiData(
    live && (!category || categories.data)
      ? () => getPosts({ q: query, categoryId })
      : null,
    // categories reload with reloadKey too, so post counts stay in step
    [query, categoryId, category, reloadKey],
  );
  useEffect(() => {
    if (live && remote.data) setPosts(remote.data.content.map(fromApi));
  }, [remote.data]);
  const categoryNames = live
    ? (categories.data ?? []).map((c) => c.name)
    : forumCategories;
  const dotFor = (name: string, i: number) =>
    dotByColor[categories.data?.find((c) => c.name === name)?.color ?? ""] ?? dots[i % dots.length];

  // The server already filtered by category and search; the demo filters here.
  const visible = live
    ? posts
    : posts.filter(
        (p) =>
          (!category || p.category === category) &&
          (p.title + " " + p.details).toLowerCase().includes(query.toLowerCase()),
      );

  async function addLivePost(form: HTMLFormElement) {
    if (!user) {
      navigate("/login");
      return;
    }
    const d = new FormData(form);
    const generalId = categories.data?.find((c) => c.name === "General Discussion")?.id;
    await createPost({
      title: String(d.get("title")).trim(),
      body: String(d.get("details")).trim(),
      categoryId: categoryId ?? generalId,
      attachmentUrl: String(d.get("attachmentUrl") ?? "").trim() || undefined,
    });
    form.reset();
    setReloadKey((k) => k + 1);
  }
  function addPost(form: HTMLFormElement) {
    const d = new FormData(form);
    const title = String(d.get("title")).trim(),
      details = String(d.get("details")).trim();
    const attachment = d.get("attachment");
    if (!title || !details) return;
    setPosts((p) => [
      {
        id: Date.now(),
        author: demoAuthor,
        time: "Just now",
        category: category || "General Discussion",
        title,
        details,
        replies: [],
        own: true,
        attachment:
          attachment instanceof File && attachment.size
            ? attachment.name
            : undefined,
      },
      ...p,
    ]);
    form.reset();

    setQuery("");
  }
  return (
    <>
      <Header />
      <PageIntro title="Community Forum">
        A welcoming space to ask questions, share experiences and support one
        another.
        <br />
        Connect with people who understand your journey.
      </PageIntro>
      <main className="container-main py-8">
        <SearchBox
          placeholder="Search by service, keyword or location..."
          button="Search Discussion"
          onSearch={setQuery}
        />
        <div className="mt-4 grid md:grid-cols-[3fr_1fr] gap-7">
          {live && !user ? (
            // Signed out: posting needs an account, so show a sign-in prompt instead of the form.
            <div className="bg-white rounded-2xl p-5 space-y-3 min-w-0">
              <h2 className="text-xl">Start a Discussion or Question</h2>
              <p className="text-sm text-muted">
                Sign in to start a discussion or reply to others.
              </p>
              <div className="flex flex-wrap gap-3 pt-2">
                <Link className="btn bg-navy sm:w-64 py-2" to="/login">
                  Sign in
                </Link>
                <Link className="btn-outline sm:w-48 py-2" to="/register">
                  Create an account
                </Link>
              </div>
            </div>
          ) : (
          <ValidatedForm
            onValid={live ? undefined : addPost}
            onSubmit={live ? addLivePost : undefined}
            fieldMap={{ body: "details" }}
            confirmation={
              live
                ? "Your discussion has been posted."
                : "Discussion posted in this preview only. No file was uploaded."
            }
            className="bg-white rounded-2xl p-5 space-y-3 min-w-0"
          >
            <div className="flex flex-wrap justify-between">
              <h2 className="text-xl">Start a Discussion or Question</h2>
              <p className="text-sm text-muted">* Required fields</p>
            </div>
            <Field
              label="Topic / Headline"
              name="title"
              placeholder="Give your discussion a clear title..."
              required
              className="border-primary py-3"
            />
            <TextArea
              label="Topic Details"
              name="details"
              placeholder="Write your question or share your experience..."
              required
              className="border-primary"
            />
            {live ? (
              <Field
                type="url"
                name="attachmentUrl"
                label="Attachment link (optional)"
                placeholder="https://..."
                className="border-primary"
              />
            ) : (
              <Field
                type="file"
                name="attachment"
                label="Attachment or image (optional)"
                accept="image/*,.pdf"
                className="border-primary"
              />
            )}
            <div className="flex flex-wrap justify-end gap-3">
              <button className="btn-outline sm:w-32 py-2" type="reset">
                Cancel
              </button>
              <button className="btn bg-navy sm:w-64 py-2">
                Post Discussion
              </button>
            </div>
          </ValidatedForm>
          )}
          <aside className="bg-white rounded-2xl p-7">
            <h2 className="text-xl">Forum Categories</h2>
            <p className="text-sm text-muted mt-1">
              Explore conversations by topic
            </p>
            <div className="mt-4 space-y-3">
              {categoryNames.map((c, i) => (
                <button
                  key={c}
                  className={`flex gap-3 items-center text-sm text-left ${category === c ? "font-bold text-primary" : "text-[#52636c]"}`}
                  onClick={() => setCategory(category === c ? "" : c)}
                >
                  <span
                    className="size-2.5 rounded-full"
                    style={{ background: live ? dotFor(c, i) : dots[i] }}
                  />
                  {c}
                </button>
              ))}
            </div>
            <div className="border-t border-line mt-5 pt-4">
              <h3>Popular Topics</h3>
              <div className="flex gap-2 mt-3">
                <button
                  className="pill bg-mist text-xs px-3"
                  onClick={() => setQuery("care")}
                >
                  Care Tips
                </button>
                <button
                  className="pill bg-[#e6eef7] text-xs px-3"
                  onClick={() => setQuery("activities")}
                >
                  Activities
                </button>
              </div>
            </div>
          </aside>
        </div>
        <h2 className="text-2xl mt-7 mb-6">Recent Discussions</h2>
        <div className="space-y-4">
          {visible.map((p) => (
            <DiscussionCard
              key={p.id}
              post={p}
              onReply={
                live
                  ? async (id, r) => {
                      if (!user) {
                        navigate("/login");
                        return;
                      }
                      const c = await addComment(id, r);
                      setPosts((ps) =>
                        ps.map((v) =>
                          v.id === id
                            ? {
                                ...v,
                                replyCount: (v.replyCount ?? 0) + 1,
                                replyList: [
                                  ...(v.replyList ?? []),
                                  { id: c.id, author: c.author.name, body: c.body },
                                ],
                              }
                            : v,
                        ),
                      );
                    }
                  : (id, r) =>
                      setPosts((ps) =>
                        ps.map((v) =>
                          v.id === id ? { ...v, replies: [...v.replies, r] } : v,
                        ),
                      )
              }
              onDelete={setPending}
              onEdit={
                live
                  ? async (id, title, details) => {
                      const updated = await updatePost(id, {
                        title,
                        body: details,
                        categoryId: categories.data?.find((c) => c.name === p.category)?.id,
                        attachmentUrl: p.attachment,
                      });
                      setPosts((ps) =>
                        ps.map((v) =>
                          v.id === id ? { ...v, title: updated.title, details: updated.body } : v,
                        ),
                      );
                    }
                  : (id, title, details) =>
                      setPosts((ps) =>
                        ps.map((v) => (v.id === id ? { ...v, title, details } : v)),
                      )
              }
              onShowReplies={
                live
                  ? async (id) => {
                      const detail = await getPost(id);
                      setPosts((ps) =>
                        ps.map((v) =>
                          v.id === id
                            ? {
                                ...v,
                                replyList: detail.comments.map((c) => ({
                                  id: c.id,
                                  author: c.author.name,
                                  body: c.body,
                                })),
                              }
                            : v,
                        ),
                      );
                    }
                  : undefined
              }
            />
          ))}
        </div>
        {live && remote.loading && <p className="text-muted">Loading discussions…</p>}
        {live && (remote.error || categories.error) && (
          <p className="text-danger">{remote.error || categories.error}</p>
        )}
        {!visible.length && !(live && (remote.loading || remote.error)) && (
          <p>
            No discussions found.{" "}
            <button
              className="small-link"
              onClick={() => {
                setCategory("");
                setQuery("");
              }}
            >
              Clear filters
            </button>
          </p>
        )}
        {pending !== null && (
          <Dialog title="Delete this post?" onClose={() => setPending(null)}>
            <p>
              This will remove your discussion. This action cannot be undone.
            </p>
            <div className="grid sm:grid-cols-2 gap-4 mt-8">
              <button className="btn-outline" onClick={() => setPending(null)}>
                Cancel
              </button>
              <button
                className="btn bg-danger hover:bg-red-900"
                onClick={() => {
                  if (!live) {
                    setPosts((ps) =>
                      ps.filter((p) => p.id !== pending || !p.own),
                    );
                    setPending(null);
                    return;
                  }
                  const id = pending;
                  setActionError("");
                  deletePost(id)
                    .then(() => {
                      setPosts((ps) => ps.filter((p) => p.id !== id));
                      setPending(null);
                      setReloadKey((k) => k + 1);
                    })
                    .catch((e) => setActionError(errorMessage(e)));
                }}
              >
                Delete post
              </button>
            </div>
            {actionError && <p className="text-sm text-danger mt-3">{actionError}</p>}
          </Dialog>
        )}
      </main>
    </>
  );
}
