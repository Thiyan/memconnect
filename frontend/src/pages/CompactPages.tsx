import { ValidatedForm } from "../components/Forms";
import { useState, type FormEvent } from "react";
import {
  Calendar,
  MapPin,
  Phone,
  Cross,
  ShieldCheck,
  Heart,
  MessageSquare,
  Send,
  Clock,
  Pencil,
  Trash2,
  Check,
} from "lucide-react";
import { CompactLayout } from "../layouts/Layouts";
import { DemoNotice, Field, IconTile, TextArea } from "../components/ui";
import { config } from "../config/env";
import { useApiData } from "../hooks/useApiData";
import { getEmergencyContacts } from "../services/content";
import { createEvent } from "../services/volunteer";
import { useAuth } from "../auth/AuthContext";
import { useNavigate } from "react-router-dom";
import { LiveMembuddy } from "./Membuddy";

export function CreateEvent() {
  const live = config.mode === "api";
  const { user } = useAuth();
  const navigate = useNavigate();
  return (
    <CompactLayout
      title="Create Event"
      subtitle="Bring your community together"
      description="Share an upcoming event with MemConnect members."
      icon={Calendar}
    >
      <ValidatedForm
        className="card p-5 sm:px-6 space-y-3 [&_input:not([type=file])]:h-12"
        confirmation={
          live
            ? "Your event has been posted."
            : "Event validated locally. Nothing was posted or uploaded."
        }
        fieldMap={{ startsAt: "date", contactInfo: "contact" }}
        onSubmit={
          live
            ? async (form) => {
                if (!user) {
                  navigate("/login");
                  return;
                }
                const d = new FormData(form);
                const value = (name: string) => String(d.get(name) ?? "").trim();
                // Date and time are the organizer's local time.
                const startsAt = new Date(`${value("date")}T${value("time")}`).toISOString();
                await createEvent({
                  title: value("title"),
                  details: value("details"),
                  startsAt,
                  location: value("location"),
                  contactInfo: value("contact"),
                  attachmentUrl: value("attachmentUrl") || undefined,
                  volunteersNeeded: Number(value("volunteersNeeded") || 0),
                });
                form.reset();
              }
            : undefined
        }
      >
        <p className="text-right text-xs text-muted">* Required fields</p>
        <Field
          label="Event title"
          name="title"
          placeholder="Enter your event title"
          className="field-soft"
          required
        />
        <TextArea
          label="Event details"
          name="details"
          placeholder="Describe your event, activities and who can join..."
          className="field-soft min-h-28"
          required
        />
        <div className="grid gap-3 min-[700px]:grid-cols-[minmax(0,1fr)_minmax(0,.8fr)_minmax(0,1.2fr)]">
          <Field
            label="Date"
            type="date"
            name="date"
            icon={Calendar}
            className="field-soft pl-9 pr-2"
            required
          />
          <Field
            label="Time"
            type="time"
            name="time"
            icon={Clock}
            className="field-soft pl-9 pr-1"
            required
          />
          <Field
            label="Location"
            name="location"
            placeholder="Enter location"
            icon={MapPin}
            className="field-soft pl-9"
            required
          />
        </div>
        <Field
          label="Contact information"
          name="contact"
          required
          placeholder="Organizer email or phone number"
          className="field-soft"
        />
        {live ? (
          <div className="grid gap-3 min-[700px]:grid-cols-[minmax(0,1fr)_minmax(0,2fr)]">
            <Field
              label="Volunteers needed"
              type="number"
              name="volunteersNeeded"
              min={0}
              max={500}
              defaultValue={0}
              className="field-soft"
            />
            <Field
              label="Attachment link (optional)"
              type="url"
              name="attachmentUrl"
              placeholder="https://..."
              className="field-soft"
            />
          </div>
        ) : (
          <Field
            label="Attachment or image (optional)"
            type="file"
            name="attachment"
            className="field-soft"
            accept="image/*,.pdf"
          />
        )}
        <div className="border-t border-line mt-5 pt-4 flex flex-wrap justify-end gap-3">
          <button className="btn-outline bg-page sm:w-33" type="reset">
            Cancel
          </button>
          <button className="btn sm:w-33">
            <Send size={17} /> Post
          </button>
        </div>
      </ValidatedForm>
    </CompactLayout>
  );
}
const contacts = [
  {
    number: "144",
    title: "Medical emergency / ambulance",
    description: "Urgent medical assistance and ambulance.",
    icon: Cross,
    urgent: true,
  },
  {
    number: "133",
    title: "Police",
    description: "Immediate danger or a missing person.",
    icon: ShieldCheck,
    urgent: true,
  },
  {
    number: "142",
    title: "Crisis & emotional support",
    description: "Confidential support, including for caregivers.",
    icon: Heart,
    urgent: false,
  },
];
const contactIcons: Record<string, typeof Phone> = { "144": Cross, "133": ShieldCheck, "142": Heart };

export function Emergency() {
  // The built-in numbers show immediately and stay if the backend can't be reached;
  // in api mode they are replaced by the emergency numbers from the Resource Directory.
  const remote = useApiData(config.mode === "api" ? getEmergencyContacts : null, []);
  const list = remote.data?.length
    ? remote.data.map((c) => ({
        number: c.number,
        title: c.title,
        description: c.description ?? "",
        icon: contactIcons[c.number] ?? Phone,
        urgent: c.level === "URGENT",
      }))
    : contacts;
  return (
    <CompactLayout
      title="Emergency Contacts"
      showNavigation
      subtitle="Get the right help when you need it"
      description="Austria · National emergency and support numbers"
      icon={Phone}
      light
    >
      <div className="space-y-4">
        {list.map((c) => (
          <article
            className="card flex flex-wrap sm:flex-nowrap items-center gap-5 p-6"
            key={c.number}
          >
            <IconTile icon={c.icon} tone={c.urgent ? "red" : "teal"} large />
            <div className="flex-1">
              <h2
                className={`text-[32px] leading-none ${c.urgent ? "text-danger" : "text-primary"}`}
              >
                {c.number}
              </h2>
              <h3 className="mt-1 text-lg">{c.title}</h3>
              <p className="text-sm text-muted">{c.description}</p>
            </div>
            <a
              className={`btn px-4 ${c.urgent ? "bg-danger hover:bg-danger/90" : "bg-navy"}`}
              href={`tel:${c.number}`}
            >
              <Phone size={17} /> Call {c.number}
            </a>
          </article>
        ))}
      </div>
    </CompactLayout>
  );
}
interface Message {
  id: number;
  text: string;
  time: string;
  done: boolean;
}
export function Membuddy() {
  return config.mode === "api" ? <LiveMembuddy /> : <DemoMembuddy />;
}
function DemoMembuddy() {
  const [messages, setMessages] = useState<Message[]>([
    {
      id: 1,
      text: "I’ve been feeling overwhelmed lately.",
      time: "15 Dec · 10:30 PM",
      done: false,
    },
  ]);
  const [text, setText] = useState("");
  const [editId, setEditId] = useState<number | null>(null);
  const [notice, setNotice] = useState(false);
  function submit(e: FormEvent) {
    e.preventDefault();
    if (!text.trim()) return;
    if (editId !== null) {
      setMessages((ms) =>
        ms.map((m) => (m.id === editId ? { ...m, text: text.trim() } : m)),
      );
      setEditId(null);
    } else
      setMessages((ms) => [
        { id: Date.now(), text: text.trim(), time: "Just now", done: false },
        ...ms,
      ]);
    setText("");
    setNotice(true);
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
        <p className="text-xs text-muted mt-1">
          Preview only — this chat is not monitored or connected.
        </p>
        <div className="flex gap-3 items-center mt-4">
          <textarea
            className="field field-soft flex-1 min-h-20"
            aria-label="Message"
            placeholder="Type your message here..."
            value={text}
            onChange={(e) => setText(e.target.value)}
            required
          />
          <button className="btn bg-navy">
            <Send size={17} />
            {editId ? "Save" : "Send"}
          </button>
        </div>
        <p className="text-xs font-bold text-muted mt-4 mb-2">Quick messages</p>
        <div className="flex flex-wrap gap-2">
          {[
            "I need help",
            "I need to talk",
            "I feel depressed",
            "I feel overwhelmed",
          ].map((v) => (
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
        {notice && (
          <DemoNotice>
            Saved in this preview only. This is not a monitored chat; no one has
            received your message.
          </DemoNotice>
        )}
      </form>
      <div className="flex justify-between items-center mt-5 mb-2">
        <h2 className="text-xl">Your messages</h2>
        <p className="text-sm text-muted">
          {messages.length} message{messages.length !== 1 ? "s" : ""}
        </p>
      </div>
      <div className="space-y-3">
        {messages.map((m) => (
          <article className="card p-6" key={m.id}>
            <div className="flex items-center justify-between gap-2">
              <span className="flex gap-2 items-center text-sm text-muted">
                <Clock size={15} />
                {m.time}
              </span>
              <button
                className="btn-outline bg-page py-1.5"
                onClick={() =>
                  setMessages((ms) =>
                    ms.map((v) =>
                      v.id === m.id ? { ...v, done: !v.done } : v,
                    ),
                  )
                }
              >
                <Check size={15} />
                {m.done ? "Done" : "Mark done"}
              </button>
            </div>
            <p
              className={`rounded-lg bg-page p-4 mt-2 text-sm ${m.done ? "line-through" : ""}`}
            >
              {m.text}
            </p>
            <div className="flex gap-2 justify-end mt-3">
              <button
                className="btn-outline py-1.5"
                onClick={() => {
                  setEditId(m.id);
                  setText(m.text);
                }}
              >
                <Pencil size={14} /> Edit
              </button>
              <button
                className="btn-outline text-danger py-1.5"
                onClick={() => {
                  setMessages((ms) => ms.filter((v) => v.id !== m.id));
                  if (editId === m.id) {
                    setEditId(null);
                    setText("");
                  }
                }}
              >
                <Trash2 size={14} /> Delete
              </button>
            </div>
          </article>
        ))}
      </div>
    </CompactLayout>
  );
}
