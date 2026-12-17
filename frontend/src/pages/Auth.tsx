import { ValidatedForm, FieldError, useError } from "../components/Forms";
import { useState, type ReactNode } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { Brand, Header } from "../layouts/Layouts";
import { DemoNotice, Field, SelectField, TextArea } from "../components/ui";
import { useAuth } from "../auth/AuthContext";
import { config } from "../config/env";
import { endpoints } from "../config/endpoints";
import { api } from "../services/api";
import type { AuthResponse, Role, User } from "../types/api";

const roleValues: Record<string, Role> = {
  Caregiver: "CAREGIVER",
  Volunteer: "VOLUNTEER",
  Specialist: "SPECIALIST",
  Patient: "PATIENT",
};
const availabilityValues: Record<string, string> = {
  Weekdays: "WEEKDAYS",
  Weekends: "WEEKENDS",
  Evenings: "EVENINGS",
  Flexible: "FLEXIBLE",
};
const languageCodes: Record<string, string> = { english: "en", german: "de", deutsch: "de" };

/** Backend calls only in api mode; demo mode keeps the original preview behaviour. */
const live = config.mode === "api";

/** Where members land after signing in or registering: volunteers their dashboard, others the forum. */
export function homeFor(user: User) {
  return user.role === "VOLUNTEER" ? "/dashboard" : "/forum";
}
function text(data: FormData, name: string) {
  const value = String(data.get(name) ?? "").trim();
  return value || undefined;
}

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
      <Header />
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
  const { login } = useAuth();
  const navigate = useNavigate();
  return (
    <AuthCard
      title="Welcome back"
      subtitle="Sign in to your MemConnect account"
    >
      <h2 className="rounded-lg border border-line bg-[#edf2f4] text-center p-3 mb-1 text-base">
        Existing User
      </h2>
      <ValidatedForm
        className="space-y-3"
        notice={live ? undefined : "Sign-in is unavailable. No credentials were sent."}
        onSubmit={live ? async (form) => {
          const data = new FormData(form);
          const user = await login(
            String(data.get("email")).trim(),
            String(data.get("password")),
          );
          navigate(homeFor(user));
        } : undefined}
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
  const { startSession } = useAuth();
  const navigate = useNavigate();
  return (
    <AuthCard
      title="Create your account"
      subtitle="Join MemConnect and become part of a supportive community."
      wide
    >
      <ValidatedForm
        className="space-y-4"
        confirmation={live ? undefined : "Registration validated. No account was created or data sent."}
        fieldMap={{
          fullName: "name",
          preferredLanguage: "language",
          availabilityType: "availability",
          preferredDays: "preferences",
          passwordConfirmed: "confirmPassword",
          roleAllowed: "role",
          termsAccepted: "terms",
          privacyAccepted: "privacy",
        }}
        onSubmit={live ? async (form) => {
          const data = new FormData(form);
          const language = text(data, "language");
          const res = await api.post<AuthResponse>(endpoints.auth.register, {
            fullName: text(data, "name"),
            email: text(data, "email"),
            phone: text(data, "phone"),
            address: text(data, "address"),
            postalCode: text(data, "postalCode"),
            preferredLanguage: language
              ? (languageCodes[language.toLowerCase()] ?? language.slice(0, 10))
              : undefined,
            role: roleValues[String(data.get("role"))],
            password: data.get("password"),
            confirmPassword: data.get("confirmPassword"),
            availabilityType: availabilityValues[String(data.get("availability") ?? "")],
            weeklyHours: text(data, "weeklyHours"),
            preferredDays: text(data, "preferences"),
            acceptTerms: data.get("terms") !== null,
            acceptPrivacy: data.get("privacy") !== null,
          });
          navigate(homeFor(startSession(res.data)));
        } : undefined}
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
            <SelectField
              label="Availability type (optional)"
              name="availability"
              options={Object.keys(availabilityValues)}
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
          <Consent name="terms">
            I agree to the{" "}
            <Link className="underline" to="/terms" target="_blank" rel="noreferrer">
              Terms and Conditions
            </Link>
          </Consent>
          <Consent name="privacy">
            I have read the{" "}
            <Link className="underline" to="/privacy" target="_blank" rel="noreferrer">
              Privacy Policy
            </Link>{" "}
            and consent to data processing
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
              <DemoNotice>
                {config.mode === "demo"
                  ? "Demo preview only. No email was sent."
                  : "Prototype: no email is sent yet. An admin can find the reset link in the server log."}
              </DemoNotice>
            </div>
          ) : (
            <>
              <p className="text-muted text-center mt-2 mb-8">
                Enter your email to receive a password reset link.
              </p>
              <ValidatedForm
                className="space-y-5"
                onValid={live ? undefined : () => setComplete(true)}
                onSubmit={live ? async (form) => {
                  await api.post(endpoints.auth.forgotPassword, {
                    email: String(new FormData(form).get("email")).trim(),
                  });
                  setComplete(true);
                } : undefined}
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

/** Opened from the reset link: /reset-password?token=... */
export function ResetPassword() {
  const [params] = useSearchParams();
  const token = params.get("token") ?? "";
  const [complete, setComplete] = useState(false);
  return (
    <main className="min-h-screen bg-mist py-6">
      <div className="mx-auto max-w-[720px] px-5 sm:px-10">
        <Brand />
        <section className="card mt-7 px-6 sm:px-12 pt-10 pb-9 rounded-xl">
          <h1 className="text-center text-[30px]">
            {complete ? "Password changed" : "Choose a new password"}
          </h1>
          {complete ? (
            <p role="status" className="text-center text-muted mt-4 mb-8">
              Your password has been changed. You can now log in.
            </p>
          ) : !token ? (
            <p role="alert" className="text-center text-danger mt-4 mb-8">
              This reset link is incomplete. Please request a new one.
            </p>
          ) : (
            <>
              <p className="text-muted text-center mt-2 mb-8">
                Enter a new password for your MemConnect account.
              </p>
              <ValidatedForm
                className="space-y-5"
                fieldMap={{ newPassword: "password", passwordConfirmed: "confirmPassword" }}
                onSubmit={async (form) => {
                  const data = new FormData(form);
                  await api.post(endpoints.auth.resetPassword, {
                    token,
                    newPassword: data.get("password"),
                    confirmPassword: data.get("confirmPassword"),
                  });
                  setComplete(true);
                }}
              >
                <Field
                  label="New password"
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
                <button className="btn w-full">Change password</button>
              </ValidatedForm>
            </>
          )}
          <Link
            className={(complete || !token ? "btn" : "btn-outline") + " w-full mt-3"}
            to={complete ? "/login" : !token ? "/forgot-password" : "/login"}
          >
            {!complete && !token ? "Request a new link" : "Back to log in"}
          </Link>
        </section>
      </div>
    </main>
  );
}
