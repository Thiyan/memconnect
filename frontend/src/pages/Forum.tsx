import { useState, type FormEvent } from "react";
import { Header } from "../layouts/Layouts";
import {
  DemoNotice,
  Field,
  PageIntro,
  SearchBox,
  TextArea,
} from "../components/ui";
import { discussions, forumCategories, type Discussion } from "../data/demo";
const dots = ["#29988b", "#8674ad", "#6086af", "#af8d48", "#d17b67"];

function DiscussionCard({
  post,
  onReply,
  onDelete,
  onEdit,
}: {
  post: Discussion;
  onReply: (id: number, reply: string) => void;
  onDelete: (id: number) => void;
  onEdit: (id: number, title: string, details: string) => void;
}) {
  const [reply, setReply] = useState("");
  const [editing, setEditing] = useState(false);
  return (
    <article className="rounded-2xl bg-white p-5 md:px-8">
      <div className="flex items-center gap-4">
        <span className="rounded-full size-10 bg-mist text-primary flex items-center justify-center font-bold">
          {post.author[0]}
        </span>
        <div>
          <h3 className="text-sm">{post.author}</h3>
          <p className="text-sm text-muted">
            {post.time} · {post.category}
          </p>
        </div>
        {post.own && (
          <div className="ml-auto flex gap-3">
            <button className="small-link" onClick={() => setEditing(!editing)}>
              Edit
            </button>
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
        <form
          className="space-y-3 mt-4"
          onSubmit={(e) => {
            e.preventDefault();
            const data = new FormData(e.currentTarget);
            onEdit(
              post.id,
              String(data.get("title")),
              String(data.get("details")),
            );
            setEditing(false);
          }}
        >
          <Field
            label="Topic / Headline"
            name="title"
            defaultValue={post.title}
            required
          />
          <textarea
            aria-label="Topic details"
            name="details"
            className="field"
            defaultValue={post.details}
            required
          />
          <button className="btn">Save changes</button>
        </form>
      ) : (
        <>
          <h3 className="text-xl mt-4">{post.title}</h3>
          <p className="mt-2 text-[#59666e]">{post.details}</p>
        </>
      )}
      {post.attachment && (
        <p className="text-xs text-muted mt-2">
          Attachment: {post.attachment} (filename preview only)
        </p>
      )}
      {post.replies.map((r, i) => (
        <p key={i} className="mt-3 bg-page rounded-lg p-3 text-sm">
          <strong>You: </strong>
          {r}
        </p>
      ))}
      <form
        className="flex gap-4 md:gap-8 mt-3"
        onSubmit={(e) => {
          e.preventDefault();
          if (reply.trim()) {
            onReply(post.id, reply.trim());
            setReply("");
          }
        }}
      >
        <input
          className="field flex-1 border-primary py-3"
          aria-label="Reply"
          value={reply}
          onChange={(e) => setReply(e.target.value)}
          required
        />
        <button className="btn bg-navy min-w-24 md:min-w-36">Reply →</button>
      </form>
    </article>
  );
}
export default function Forum() {
  const [posts, setPosts] = useState(discussions);
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState("");
  const [notice, setNotice] = useState(false);
  const visible = posts.filter(
    (p) =>
      (!category || p.category === category) &&
      (p.title + " " + p.details).toLowerCase().includes(query.toLowerCase()),
  );
  function addPost(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const form = e.currentTarget;
    const d = new FormData(form);
    const title = String(d.get("title")).trim(),
      details = String(d.get("details")).trim();
    const attachment = d.get("attachment");
    if (!title || !details) return;
    setPosts((p) => [
      {
        id: Date.now(),
        author: "You",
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
    setNotice(true);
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
          <form
            onSubmit={addPost}
            className="bg-white rounded-2xl p-6 space-y-4"
          >
            <h2 className="text-xl">Start a Discussion or Question</h2>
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
            <div className="flex flex-wrap justify-between items-end gap-3">
              <label className="text-xs text-muted">
                Attachment (optional, local preview only)
                <input
                  type="file"
                  name="attachment"
                  className="block mt-1 text-xs max-w-full"
                  accept="image/*,.pdf"
                />
              </label>
              <button className="btn bg-navy w-full sm:w-64 py-2.5">
                Post Discussion
              </button>
            </div>
            {notice && (
              <DemoNotice>Discussion added to this preview only.</DemoNotice>
            )}
          </form>
          <aside className="bg-white rounded-2xl p-7">
            <h2 className="text-xl">Forum Categories</h2>
            <p className="text-sm text-muted mt-1">
              Explore conversations by topic
            </p>
            <div className="mt-4 space-y-3">
              {forumCategories.map((c, i) => (
                <button
                  key={c}
                  className={`flex gap-3 items-center text-sm text-left ${category === c ? "font-bold text-primary" : "text-[#52636c]"}`}
                  onClick={() => setCategory(category === c ? "" : c)}
                >
                  <span
                    className="size-2.5 rounded-full"
                    style={{ background: dots[i] }}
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
              onReply={(id, r) =>
                setPosts((ps) =>
                  ps.map((v) =>
                    v.id === id ? { ...v, replies: [...v.replies, r] } : v,
                  ),
                )
              }
              onDelete={(id) => setPosts((ps) => ps.filter((v) => v.id !== id))}
              onEdit={(id, title, details) =>
                setPosts((ps) =>
                  ps.map((v) => (v.id === id ? { ...v, title, details } : v)),
                )
              }
            />
          ))}
        </div>
        {!visible.length && (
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
      </main>
    </>
  );
}
