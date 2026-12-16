import {
  useEffect,
  useState,
  useSyncExternalStore,
  type ReactNode,
} from "react";
import { NavLink, useLocation } from "react-router-dom";
import { Menu, X } from "lucide-react";
import { Dialog } from "../components/ui";
import { Header, SidebarLayoutContext } from "./Layouts";
import { config } from "../config/env";
import { hasAccessToken, subscribeToSession } from "../services/api";
import { useApiData } from "../hooks/useApiData";
import { getUnreadCount } from "../services/membuddy";

const live = config.mode === "api";
const sidebar = [
  ["Community Forum", "/forum"],
  ["Resource directory", "/resources"],
  ["Knowledge base", "/knowledge"],
  ["Volunteer Dashboard", "/dashboard"],
  ["Create Events", "/events/create"],
  ["Fundraising Hub", "/fundraising"],
  ["Fundraising Approvals", live ? "/fundraising/approvals" : ""],
  // api mode: helpers answer messages on /membuddy/requests; notifications have their own page
  ["MemBuddy Request", live ? "/membuddy/requests" : "/membuddy"],
  ["MemBuddy Notification", live ? "/notifications" : ""],
];

const previewEntries = ["/dashboard", "/events/create", "/membuddy"];
const accountPages = ["/login", "/register", "/forgot-password", "/reset-password"];

export function MemberLayout({ children }: { children: ReactNode }) {
  const { pathname, key } = useLocation();
  const signedIn = useSyncExternalStore(subscribeToSession, hasAccessToken);
  const [preview, setPreview] = useState(false);
  const accountPage = accountPages.includes(pathname);
  const enterPreview = previewEntries.includes(pathname);
  const leavePreview = pathname === "/" || accountPage;

  // Preview only changes the layout. It never grants access or creates a session.
  useEffect(() => {
    if (leavePreview || signedIn) setPreview(false);
    else if (enterPreview && config.mode === "demo") setPreview(true);
  }, [enterPreview, leavePreview, signedIn]);

  const showSidebar = signedIn
    ? !accountPage
    : config.mode === "demo" && !leavePreview && (preview || enterPreview);
  if (!showSidebar) return <div className="flex-1">{children}</div>;
  // Member layout: one full-width header on top, the sidebar below it on the left.
  return (
    <SidebarLayoutContext.Provider value={true}>
      <div className="flex flex-1 flex-col">
        <Header top />
        <div className="flex flex-1 flex-col lg:flex-row">
          <MemberSidebar key={key} />
          <div className="min-w-0 flex-1">{children}</div>
        </div>
      </div>
    </SidebarLayoutContext.Provider>
  );
}

function MemberSidebar() {
  const [expanded, setExpanded] = useState(false);
  const [unavailable, setUnavailable] = useState("");
  const signedIn = useSyncExternalStore(subscribeToSession, hasAccessToken);
  const { pathname } = useLocation();
  // Unread notifications, refreshed on each page change (api mode, signed in).
  const unread = useApiData(live && signedIn ? getUnreadCount : null, [pathname, signedIn]);
  const item =
    "block w-full rounded-lg px-4 py-3.5 text-center text-sm font-bold focus-visible:outline-white";
  const inactive = item + " bg-[#315d70] text-white hover:bg-[#3e7082]";
  return (
    <aside className="shrink-0 bg-primary px-4 py-3 text-white lg:w-[250px] lg:py-8">
      <div className="flex items-center justify-between lg:hidden">
        <span className="text-base font-bold">Menu</span>
        <button
          type="button"
          className="p-2 lg:hidden focus-visible:outline-white"
          aria-label="Toggle member navigation"
          aria-expanded={expanded}
          aria-controls="member-nav"
          onClick={() => setExpanded(!expanded)}
        >
          {expanded ? <X /> : <Menu />}
        </button>
      </div>
      <nav
        id="member-nav"
        aria-label="Member navigation"
        className={
          (expanded ? "grid" : "hidden") +
          " mt-3 gap-2.5 sm:grid-cols-2 lg:grid lg:grid-cols-1 lg:mt-0"
        }
      >
        {sidebar.map(([label, path]) =>
          path ? (
            <NavLink
              key={label}
              to={path}
              className={({ isActive }) =>
                isActive ? item + " bg-mist text-navy" : inactive
              }
            >
              {label}
              {path === "/notifications" && !!unread.data && ` (${unread.data})`}
            </NavLink>
          ) : (
            <button
              key={label}
              className={inactive}
              type="button"
              onClick={() => setUnavailable(label)}
            >
              {label}
            </button>
          ),
        )}
      </nav>
      {unavailable && (
        <Dialog title={unavailable} onClose={() => setUnavailable("")}>
          <p>This feature is not available yet.</p>
        </Dialog>
      )}
    </aside>
  );
}
