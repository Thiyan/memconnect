import { Link, Navigate, useNavigate } from "react-router-dom";
import {
  BookOpen,
  ClipboardList,
  MessageSquare,
  UserRound,
  Scale,
} from "lucide-react";
import { Header } from "../layouts/Layouts";
import { useAuth } from "../auth/AuthContext";
import { homeFor } from "./Auth";
import { IconTile, SearchBox } from "../components/ui";
import hero from "../assets/home-hero.webp";

const features = [
  {
    title: "Knowledge Board",
    description: "Read useful information, updates and tips.",
    link: "Explore knowledge",
    path: "/knowledge",
    icon: BookOpen,
    tone: "teal",
  },
  {
    title: "Resource Directory",
    description: "Search for services and helpful resources.",
    link: "Find resources",
    path: "/resources",
    icon: ClipboardList,
    tone: "purple",
  },
  {
    title: "Community Forum",
    description: "Share experiences and connect with others.",
    link: "Join the conversation",
    path: "/forum",
    icon: MessageSquare,
    tone: "gold",
  },
];
const roles = [
  {
    title: "For Volunteers",
    description: "Find meaningful ways to help in your local community.",
    icon: UserRound,
    tone: "teal",
  },
  {
    title: "For Caregivers",
    description: "Access guidance, resources and a supportive community.",
    icon: UserRound,
    tone: "purple",
  },
  {
    title: "For Specialists",
    description: "Share expertise and connect people with relevant support.",
    icon: Scale,
    tone: "gold",
  },
];
export default function Home() {
  const navigate = useNavigate();
  const { user } = useAuth();
  // The homepage is the public landing page; signed-in members go to their landing page.
  if (user) return <Navigate to={homeFor(user)} replace />;
  return (
    <>
      <Header />
      <main>
        <section className="bg-mist">
          <div className="container-wide grid items-start gap-10 py-12 md:grid-cols-[1.15fr_1fr] md:min-h-[470px] md:pt-11">
            <div className="pt-8">
              <p className="text-xs font-bold text-primary">
                WELCOME TO MEMCONNECT
              </p>
              <h1 className="mt-5 text-4xl md:text-[44px] leading-[1.16]">
                A place to connect,
                <br />
                share and find support.
              </h1>
              <p className="mt-5 leading-relaxed text-muted">
                Discover helpful resources, connect with your community,
                <br className="hidden lg:block" /> and find the support that
                makes everyday life easier.
              </p>
            </div>
            <img
              className="w-full rounded-t-3xl"
              src={hero}
              alt="MemConnect illustration of a caregiver with an older woman"
            />
          </div>
        </section>
        <section className="bg-white py-8">
          <div className="container-wide">
            <div className="rounded-2xl bg-navy text-white flex flex-col gap-5 sm:flex-row sm:items-center sm:justify-between px-9 py-5">
              <div>
                <h2 className="section-title">Become a MemConnect member</h2>
                <p className="text-sm text-[#bed7e0] mt-2">
                  Unlock member resources, connect with others and access
                  tailored support.
                </p>
              </div>
              <Link className="btn-outline px-16 sm:min-w-[270px]" to="/login">
                Sign In
              </Link>
            </div>
          </div>
        </section>
        <section className="bg-page py-8">
          <div className="container-wide">
            <h2 className="section-title text-center">
              Explore what MemConnect offers
            </h2>
            <p className="text-muted text-center mt-2 mb-7">
              Find the right place to learn, connect and get involved.
            </p>
            <div className="grid gap-8 md:grid-cols-3">
              {features.map((f) => (
                <article
                  key={f.title}
                  className="card flex items-start gap-4 p-5"
                >
                  <IconTile icon={f.icon} tone={f.tone} />
                  <div>
                    <h3 className="text-lg">{f.title}</h3>
                    <p className="text-sm text-muted mt-1 mb-4">
                      {f.description}
                    </p>
                    <Link className="small-link text-xs" to={f.path}>
                      {f.link} →
                    </Link>
                  </div>
                </article>
              ))}
            </div>
          </div>
        </section>
        <section className="bg-white py-9">
          <div className="container-wide">
            <h2 className="section-title text-center">How MemConnect helps</h2>
            <p className="text-muted text-center mt-2 mb-7">
              Different ways to take part, get support and make a difference.
            </p>
            <div className="grid gap-8 md:grid-cols-3">
              {roles.map((r) => (
                <article
                  className="card bg-page flex gap-4 p-6 min-h-32"
                  key={r.title}
                >
                  <IconTile icon={r.icon} tone={r.tone} />
                  <div>
                    <h3 className="text-lg">{r.title}</h3>
                    <p className="text-sm text-muted mt-1">{r.description}</p>
                  </div>
                </article>
              ))}
            </div>
          </div>
        </section>
        <section className="bg-mist py-8">
          <div className="container-main text-center">
            <h2 className="section-title">Explore the Resource Directory</h2>
            <p className="text-muted mt-2 mb-6">
              Search for information, services and support in one place.
            </p>
            <div className="mx-auto max-w-[760px]">
              <SearchBox
                placeholder="Search resources..."
                onSearch={(q) =>
                  navigate("/resources?q=" + encodeURIComponent(q))
                }
              />
            </div>
            <div className="mt-6 flex justify-center flex-wrap gap-3">
              <Link
                className="pill text-xs"
                to="/resources?category=Healthcare"
              >
                Health Support
              </Link>
              <Link className="pill text-xs" to="/resources?category=Emergency">
                Emergency Support
              </Link>
            </div>
            <Link className="small-link inline-block mt-6" to="/resources">
              Browse all resources →
            </Link>
          </div>
        </section>
        <section className="bg-white py-6">
          <div className="container-wide">
            <div className="card bg-page flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 px-8 py-5">
              <div>
                <h2 className="section-title">Fundraising Hub</h2>
                <p className="text-sm text-muted mt-2">
                  Discover community campaigns and support causes that matter.
                </p>
              </div>
              <Link className="btn min-w-[240px]" to="/fundraising/request">
                Request a Fund
              </Link>
            </div>
          </div>
        </section>
      </main>
    </>
  );
}
