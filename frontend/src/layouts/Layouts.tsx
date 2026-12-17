import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { ChevronDown, type LucideIcon } from "lucide-react";
import { createContext, useContext, type ReactNode } from "react";

/**
 * True inside the member layout (sidebar). There the layout renders one full-width header
 * above the sidebar, so the headers that pages render themselves are skipped.
 */
export const SidebarLayoutContext = createContext(false);
import { IconTile } from "../components/ui";

export const navLinks = [
  ["Knowledge Base", "/knowledge"],
  ["Resource Directory", "/resources"],
  ["Community Forum", "/forum"],
  ["Fundraising Hub", "/fundraising"],
];
export function Brand({ small = false }: { small?: boolean }) {
  return (
    <Link to="/" className="inline-block">
      <div
        className={`font-bold text-navy ${small ? "text-xl" : "text-[26px]"}`}
      >
        MemConnect
      </div>
      <div className="text-[11px] text-muted">
        {small
          ? "Support, care and connection"
          : "SUPPORT • COMMUNITY • CONNECTION"}
      </div>
    </Link>
  );
}
export function Header({ auth = false, top = false }: { auth?: boolean; top?: boolean }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const inSidebarLayout = useContext(SidebarLayoutContext);
  // In the member layout only the layout's own full-width header (top) is shown.
  if (inSidebarLayout && !top) return null;
  return (
    <header className="bg-page border-b border-line">
      <div
        className={`${top ? "w-full px-6 lg:px-8" : "container-wide"} flex flex-wrap items-center justify-between gap-5 py-6 ${auth ? "md:min-h-[90px]" : "md:min-h-28"}`}
      >
        <Brand />
        {user && !auth ? (
          // Signed in: members navigate with the sidebar, so the header shows only name and Log out.
          <div className="flex items-center gap-2">
            <span className="text-sm font-bold text-navy px-2">
              {user.fullName.split(" ")[0]}
            </span>
            <button
              type="button"
              className="btn py-2.5 px-7"
              onClick={() => {
                logout();
                navigate("/");
              }}
            >
              Log out
            </button>
          </div>
        ) : auth ? (
          <Link className="small-link" to="/">
            Back to home
          </Link>
        ) : (
          <>
            <nav
              aria-label="Main navigation"
              className="flex flex-wrap gap-5 lg:gap-8 items-center text-sm font-bold"
            >
              {navLinks.map(([label, path]) => (
                <NavLink
                  key={path}
                  to={path}
                  className={({ isActive }) =>
                    isActive
                      ? "text-primary underline underline-offset-8"
                      : "hover:text-primary"
                  }
                >
                  {label}
                </NavLink>
              ))}
            </nav>
            <div className="flex items-center gap-2">
              <button
                aria-label="English (only language in the supplied design)"
                className="btn-outline px-3 py-2"
                disabled
              >
                EN <ChevronDown size={12} />
              </button>
              <Link
                className="btn-outline border-[#f2d9d6] bg-[#fff3f1] text-danger px-3 py-2"
                to="/emergency"
              >
                Emergency
              </Link>
              <Link className="btn py-2.5 px-7" to="/login">
                Sign in
              </Link>
            </div>
          </>
        )}
      </div>
    </header>
  );
}
export function Footer() {
  return (
    <footer className="bg-navy text-white py-10">
      <div className="container-main grid gap-8 md:grid-cols-[1.8fr_1fr_1fr]">
        <div>
          <h2 className="text-xl">MemConnect</h2>
          <p className="text-xs text-[#b9d1db] mt-2">
            Connection, care and community.
          </p>
        </div>
        <div>
          <h3 className="text-sm mb-3">Explore</h3>
          {navLinks.slice(0, 3).map(([label, path]) => (
            <Link
              className="block text-xs text-[#c4d9e0] my-2"
              key={path}
              to={path}
            >
              {label}
            </Link>
          ))}
        </div>
        <div>
          <h3 className="text-sm mb-3">Get involved</h3>
          <Link className="block text-xs text-[#c4d9e0] my-2" to="/dashboard">
            Volunteering
          </Link>
          <Link className="block text-xs text-[#c4d9e0]" to="/fundraising">
            Fundraising Hub
          </Link>
          <Link className="block text-xs text-[#c4d9e0] my-2" to="/emergency">
            Contact support
          </Link>
        </div>
      </div>
      <div className="container-main mt-8 flex flex-wrap items-center justify-between gap-3 border-t border-white/15 pt-5 text-xs text-[#b9d1db]">
        <p>© 2026 MemConnect · Student project, JKU Linz · Not medical advice</p>
        <nav aria-label="Legal" className="flex gap-5">
          <Link className="text-[#c4d9e0] hover:text-white" to="/impressum">
            Impressum
          </Link>
          <Link className="text-[#c4d9e0] hover:text-white" to="/privacy">
            Privacy Policy
          </Link>
          <Link className="text-[#c4d9e0] hover:text-white" to="/terms">
            Terms of Use
          </Link>
        </nav>
      </div>
    </footer>
  );
}
export function CompactLayout({
  title,
  subtitle,
  description,
  icon,
  light = false,
  showNavigation = false,
  children,
}: {
  title: string;
  subtitle: string;
  description: string;
  icon: LucideIcon;
  light?: boolean;
  showNavigation?: boolean;
  children: ReactNode;
}) {
  const inSidebarLayout = useContext(SidebarLayoutContext);
  return (
    <>
      {showNavigation && <Header />}
      <main className="min-h-screen bg-mist py-6">
        <div className="mx-auto max-w-[720px] px-5 sm:px-10">
          {!showNavigation && !inSidebarLayout && (
            <div className="border-b border-line pb-2 mb-4">
              <Brand small />
            </div>
          )}
          <section
            className={`rounded-2xl flex items-center gap-5 p-6 mb-5 ${light ? "bg-white" : "bg-navy text-white"}`}
          >
            <IconTile icon={icon} tone="dark" large />
            <div>
              <h1 className="text-[30px] leading-tight">{title}</h1>
              <p className={light ? "text-ink" : "text-[#c7dce3]"}>
                {subtitle}
              </p>
              <p
                className={`mt-1 text-sm ${light ? "text-ink" : "text-[#c7dce3]"}`}
              >
                {description}
              </p>
            </div>
          </section>
          {children}
        </div>
      </main>
    </>
  );
}
