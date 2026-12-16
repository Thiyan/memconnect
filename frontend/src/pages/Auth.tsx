import { useState, type FormEvent, type ReactNode } from "react";
import { Link } from "react-router-dom";
import { Header } from "../layouts/Layouts";
import { DemoNotice, Field, TextArea } from "../components/ui";

function AuthCard({
  title,
  subtitle,
  wide = false,
  children,
}: {
  title: string;
  subtitle: string;
  wide?: boolean;
  children: ReactNode;
}) {
  return (
    <>
      <Header auth />
      <main className="px-5 py-10">
        <section
          className={`card rounded-[28px] mx-auto py-14 px-6 sm:px-14 ${wide ? "max-w-[840px]" : "max-w-[630px] sm:px-[114px] sm:py-24"}`}
        >
          <h1 className="text-[30px] text-center">{title}</h1>
          <p className="text-muted text-center mt-1 mb-9">{subtitle}</p>
          {children}
        </section>
      </main>
    </>
  );
}
export function Login() {
  const [notice, setNotice] = useState(false);
  return (
    <AuthCard
      title="Welcome back"
      subtitle="Sign in to your MemConnect account"
    >
      <h2 className="rounded-lg border border-line bg-[#edf2f4] text-center p-3 mb-7 text-lg">
        Existing User
      </h2>
      <form
        className="space-y-4"
        onSubmit={(e) => {
          e.preventDefault();
          setNotice(true);
        }}
      >
        <Field
          label="Email address"
          type="email"
          name="email"
          placeholder="Enter your email address"
          autoComplete="email"
          required
        />
        <Field
          label="Password"
          type="password"
          name="password"
          placeholder="Enter your password"
          autoComplete="current-password"
          required
        />
        <div className="text-right">
          <Link className="small-link" to="/forgot-password">
            Forgot password?
          </Link>
        </div>
        <button className="btn w-full">Log in</button>
        {notice && (
          <DemoNotice>
            Login is not connected to Spring Boot yet. No credentials were sent.
          </DemoNotice>
        )}
      </form>
      <p className="text-sm text-muted text-center mt-5">
        New to MemConnect?{" "}
        <Link className="small-link" to="/register">
          Create an account
        </Link>
      </p>
    </AuthCard>
  );
}
export function Register() {
  const [role, setRole] = useState("");
  const [notice, setNotice] = useState("");
  function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const d = new FormData(e.currentTarget);
    if (d.get("password") !== d.get("confirmPassword")) {
      setNotice("Passwords do not match.");
      return;
    }
    setNotice(
      "Form validated. Account creation is not connected to the backend yet. No data was sent.",
    );
  }
  return (
    <AuthCard
      title="Create your account"
      subtitle="Join MemConnect and become part of a supportive community."
      wide
    >
      <form onSubmit={submit}>
        <h2 className="rounded-lg border border-line bg-[#edf2f4] text-center p-2 text-xl mb-8">
          Personal Details
        </h2>
        <div className="grid gap-7 md:grid-cols-2">
          <Field
            label="Full name"
            name="name"
            placeholder="Enter your full name"
            required
          />
          <Field
            label="Email address"
            name="email"
            type="email"
            placeholder="Enter your email address"
            required
          />
          <Field
            label="Phone number"
            name="phone"
            type="tel"
            placeholder="Enter your phone number"
            required
          />
          <Field
            label="Address"
            name="address"
            placeholder="Street, house number, apartment"
          />
          <Field
            label="Postal code"
            name="postalCode"
            placeholder="Enter postal code"
            required
          />
          <Field
            label="Preferred language"
            name="language"
            placeholder="English"
          />
          <div className="md:col-span-2">
            <label className="form-label" htmlFor="role">
              Register as <span className="text-danger">*</span>
            </label>
            <select
              id="role"
              className="field"
              name="role"
              value={role}
              onChange={(e) => setRole(e.target.value)}
              required
            >
              <option value="">Select role</option>
              {["Caregiver", "Volunteer", "Specialist", "Patient"].map((r) => (
                <option key={r}>{r}</option>
              ))}
            </select>
          </div>
          <Field
            label="Password"
            type="password"
            name="password"
            required
            autoComplete="new-password"
          />
          <Field
            label="Confirm password"
            type="password"
            name="confirmPassword"
            required
            autoComplete="new-password"
          />
        </div>
        {role === "Volunteer" && (
          <>
            <h2 className="rounded-lg border border-line bg-[#edf2f4] text-center p-2 text-xl mt-9 mb-6">
              Volunteering Preferences
            </h2>
            <div className="grid gap-6 md:grid-cols-2">
              <Field
                label="Availability type"
                name="availability"
                placeholder="Select availability"
              />
              <Field
                label="Weekly hours"
                name="weeklyHours"
                placeholder="e.g. 3–5 hours"
              />
              <div className="md:col-span-2">
                <TextArea
                  label="Preferred days / additional details"
                  name="preferences"
                  placeholder="Add any days or preferences (optional)"
                />
              </div>
            </div>
          </>
        )}
        <div className="space-y-3 mt-8 text-sm">
          <label className="flex gap-2 items-start">
            <input type="checkbox" required /> I agree to the Terms and
            Conditions (policy text pending).
          </label>
          <label className="flex gap-2 items-start">
            <input type="checkbox" required /> I acknowledge the Privacy Policy
            (policy text pending).
          </label>
        </div>
        <div className="mt-10 text-center">
          <button className="btn w-full max-w-[380px]">Create account</button>
          <p className="text-xs text-muted mt-4">
            Already have an account?{" "}
            <Link className="small-link text-xs" to="/login">
              Log in
            </Link>
          </p>
        </div>
        {notice && <DemoNotice>{notice}</DemoNotice>}
      </form>
    </AuthCard>
  );
}
export function ForgotPassword() {
  const [notice, setNotice] = useState(false);
  return (
    <AuthCard title="Forgot password" subtitle="Enter your account email.">
      <form
        className="space-y-5"
        onSubmit={(e) => {
          e.preventDefault();
          setNotice(true);
        }}
      >
        <Field
          label="Email address"
          type="email"
          placeholder="Enter your email address"
          required
        />
        <button className="btn w-full">Request password reset</button>
        {notice && (
          <DemoNotice>
            Password reset is not connected to the backend. No email was sent.
          </DemoNotice>
        )}
      </form>
      <Link className="small-link inline-block mt-5" to="/login">
        Back to login
      </Link>
    </AuthCard>
  );
}
