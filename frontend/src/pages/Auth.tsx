import { ValidatedForm, FieldError, useError } from "../components/Forms";
import { useState, type ReactNode } from "react";
import { Link } from "react-router-dom";
import { Brand, Header } from "../layouts/Layouts";
import { DemoNotice, Field, TextArea } from "../components/ui";

function AuthCard({
  title,
  subtitle,
  wide = false,
  showNavigation = false,
  children,
}: {
  title: string;
  subtitle: string;
  wide?: boolean;
  showNavigation?: boolean;
  children: ReactNode;
}) {
  return (
    <>
      <Header auth={!showNavigation} />
      <main className="px-5 py-10">
        <section
          className={`card rounded-[28px] mx-auto pt-14 pb-8 px-6 ${wide ? "max-w-[840px] sm:px-20" : "max-w-[630px] sm:px-[114px] sm:pt-24"}`}
        >
          <h1 className="text-[30px] text-center">{title}</h1>
          <p className="text-muted text-center mt-1 mb-6">{subtitle}</p>
          {children}
        </section>
      </main>
    </>
  );
}
export function Login() {
  return (
    <AuthCard
      showNavigation
      title="Welcome back"
      subtitle="Sign in to your MemConnect account"
    >
      <h2 className="rounded-lg border border-line bg-[#edf2f4] text-center p-3 mb-1 text-base">
        Existing User
      </h2>
      <ValidatedForm
        className="space-y-3"
        notice="Sign-in is unavailable. No credentials were sent."
      >
        <p className="text-sm text-muted">* Required fields</p>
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
      </ValidatedForm>
      <p className="text-sm text-muted text-center mt-5">
        New to MemConnect?{" "}
        <Link className="small-link" to="/register">
          Create an account
        </Link>
      </p>
    </AuthCard>
  );
}

function Roles({ select }: { select: (value: string) => void }) {
  const error = useError("role");
  return (
    <fieldset
      className="md:col-span-2"
      aria-invalid={!!error}
      aria-describedby={error ? "role-error" : undefined}
    >
      <legend className="form-label">
        Register as <span className="text-danger">*</span>
      </legend>
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
        {["Caregiver", "Volunteer", "Specialist", "Patient"].map((role) => (
          <label key={role}>
            <input
              required
              className="peer sr-only"
              type="radio"
              name="role"
              value={role}
              onChange={() => select(role)}
            />
            <span className="role-option peer-checked:bg-primary peer-checked:text-white peer-focus-visible:outline-2 peer-focus-visible:outline-offset-2 peer-focus-visible:outline-primary">
              {role}
            </span>
          </label>
        ))}
      </div>
      <FieldError id="role-error" message={error} />
    </fieldset>
  );
}
function Consent({ name, children }: { name: string; children: ReactNode }) {
  const error = useError(name);
  return (
    <div>
      <label className="flex items-start gap-3 font-bold">
        <input
          type="checkbox"
          required
          name={name}
          aria-invalid={error ? true : undefined}
          aria-describedby={error ? name + "-error" : undefined}
        />
        <span>{children} *</span>
      </label>
      <FieldError id={name + "-error"} message={error} />
    </div>
  );
}
export function Register() {
  const [role, setRole] = useState("");
  return (
    <AuthCard
      title="Create your account"
      subtitle="Join MemConnect and become part of a supportive community."
      wide
    >
      <ValidatedForm
        className="space-y-4"
        confirmation="Registration validated. No account was created or data sent."
      >
        <h2 className="rounded-lg border border-line bg-[#edf2f4] text-center p-2 text-xl mb-5 sm:-mx-5">
          Personal Details
        </h2>
        <p className="text-sm text-muted">* Required fields</p>
        <div className="grid gap-y-6 gap-x-10 md:grid-cols-2">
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
            label="Address (optional)"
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
            label="Preferred language (optional)"
            name="language"
            placeholder="English"
          />
          <Roles select={setRole} />
          <Field
            label="Password"
            type="password"
            name="password"
            minLength={8}
            placeholder="Create a password"
            helper="Use at least 8 characters."
            required
            autoComplete="new-password"
          />
          <Field
            label="Confirm password"
            type="password"
            name="confirmPassword"
            placeholder="Repeat your password"
            helper="Both passwords must match."
            required
            autoComplete="new-password"
          />
        </div>
        <fieldset disabled={role !== "Volunteer"}>
          <h2 className="rounded-lg border border-line bg-[#edf2f4] text-center p-2 text-xl sm:-mx-5 mb-1">
            Volunteering Preferences (optional)
          </h2>
          <p className="text-sm text-muted mb-1">
            Complete this section only if registering as a Volunteer.
          </p>
          <div className="grid gap-6 md:grid-cols-2">
            <Field
              label="Availability type (optional)"
              name="availability"
              placeholder="Select availability"
            />
            <Field
              label="Weekly hours (optional)"
              name="weeklyHours"
              placeholder="e.g. 3–5 hours"
            />
            <div className="md:col-span-2">
              <TextArea
                label="Preferred days / additional details (optional)"
                name="preferences"
                className="min-h-16"
                placeholder="Add any days or preferences (optional)"
              />
            </div>
          </div>
        </fieldset>
        <div className="space-y-3 pt-2 text-sm">
          <Consent name="terms">I agree to the Terms and Conditions</Consent>
          <Consent name="privacy">
            I have read the Privacy Policy and consent to data processing
          </Consent>
        </div>
        <div className="pt-8 text-center">
          <div className="grid sm:grid-cols-[1fr_1.3fr] gap-5">
            <Link className="btn-outline" to="/">
              Cancel
            </Link>
            <button className="btn">Create account</button>
          </div>
          <p className="text-xs text-muted mt-4">
            Already have an account?{" "}
            <Link className="small-link text-xs" to="/login">
              Log in
            </Link>
          </p>
        </div>
      </ValidatedForm>
    </AuthCard>
  );
}
export function ForgotPassword() {
  const [complete, setComplete] = useState(false);
  return (
    <main className="min-h-screen bg-mist py-6">
      <div className="mx-auto max-w-[720px] px-5 sm:px-10">
        <Brand />
        <section className="card mt-7 px-6 sm:px-12 pt-10 pb-9 rounded-xl">
          <h1 className="text-center text-[30px]">
            {complete ? "Check your email" : "Reset your password"}
          </h1>
          {complete ? (
            <div
              role="status"
              className="text-center text-muted space-y-5 mt-4 mb-8"
            >
              <p>
                If an account exists for this address, a reset link will be
                sent.
              </p>
              <p className="text-sm">
                Check your inbox and spam folder for the instructions.
              </p>
              <DemoNotice>Demo preview only. No email was sent.</DemoNotice>
            </div>
          ) : (
            <>
              <p className="text-muted text-center mt-2 mb-8">
                Enter your email to receive a password reset link.
              </p>
              <ValidatedForm
                className="space-y-5"
                onValid={() => setComplete(true)}
              >
                <Field
                  label="Email address"
                  type="email"
                  name="email"
                  autoComplete="email"
                  placeholder="Enter your email address"
                  required
                  helper="* Required field"
                />
                <button className="btn w-full">Send reset link</button>
              </ValidatedForm>
            </>
          )}
          <Link
            className={(complete ? "btn" : "btn-outline") + " w-full mt-3"}
            to="/login"
          >
            Back to log in
          </Link>
        </section>
      </div>
    </main>
  );
}
