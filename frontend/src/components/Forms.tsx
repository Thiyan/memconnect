import { createContext, useContext, useState, type ReactNode } from "react";
import { config } from "../config/env";
import { apiErrorBody, errorMessage } from "../services/api";

type Errors = Record<string, string>;
const ErrorsContext = createContext<Errors>({});
export function useError(name?: string) {
  return useContext(ErrorsContext)[name ?? ""];
}

const email = /^[^\s@.]+(?:\.[^\s@.]+)*@[^\s@.]+(?:\.[^\s@.]+)+$/;
function phone(value: string) {
  return (
    /^\+?[\d ()-]+$/.test(value) && /^\d{7,15}$/.test(value.replace(/\D/g, ""))
  );
}

function validate(form: HTMLFormElement) {
  const errors: Errors = {};
  const data = new FormData(form);
  for (const field of Array.from(form.elements)) {
    if (
      !(
        field instanceof HTMLInputElement ||
        field instanceof HTMLTextAreaElement ||
        field instanceof HTMLSelectElement
      ) ||
      field.disabled
    )
      continue;
    const { name, type, validity } = field;
    const value = String(data.get(name) ?? "").trim();
    if (field.required && !value) {
      errors[name] =
        type === "checkbox"
          ? "Please confirm your consent."
          : name === "role"
            ? "Select a role."
            : name === "category"
              ? "Select a category."
              : "This field is required.";
    } else if (
      type === "email" &&
      (!email.test(value) || validity.typeMismatch)
    )
      errors[name] = "Enter a valid email address.";
    else if (type === "tel" && !phone(value))
      errors[name] = "Enter a valid phone number.";
    else if (name === "contact" && !email.test(value) && !phone(value))
      errors[name] = "Enter a valid email address or phone number.";
    else if (
      name === "confirmPassword" &&
      data.get(name) !== data.get("password")
    )
      errors[name] = "Passwords must match.";
    else if (name === "goal" && Number(value) <= 0)
      errors[name] = "Enter an amount greater than zero.";
    else if (
      field instanceof HTMLInputElement &&
      field.minLength > 0 &&
      field.value.length < field.minLength
    )
      errors[name] = "Use at least " + field.minLength + " characters.";
    else if (!validity.valid) errors[name] = field.validationMessage;
  }
  // Native date and time inputs represent the organizer's local time.
  if (data.get("date") && data.get("time")) {
    const when = new Date(data.get("date") + "T" + data.get("time"));
    if (!(when.getTime() > Date.now()))
      errors[
        when.toDateString() === new Date().toDateString() ? "time" : "date"
      ] = "Choose a future date and time.";
  }
  return errors;
}

export function ValidatedForm({
  children,
  className,
  onValid,
  onSubmit,
  fieldMap,
  notice,
  confirmation,
}: {
  children: ReactNode;
  className: string;
  onValid?: (form: HTMLFormElement) => void;
  /** Sends the form to the backend. Field errors from the server are shown on the matching inputs. */
  onSubmit?: (form: HTMLFormElement) => Promise<void>;
  /** Backend field name -> form input name, when they differ (e.g. fullName -> name). */
  fieldMap?: Record<string, string>;
  notice?: string;
  confirmation?: string;
}) {
  const [errors, setErrors] = useState<Errors>({});
  const [submitted, setSubmitted] = useState(false);
  const [complete, setComplete] = useState(false);
  const [serverError, setServerError] = useState("");
  return (
    <ErrorsContext.Provider value={errors}>
      <form
        noValidate
        className={"validated " + className}
        onReset={() => {
          setErrors({});
          setSubmitted(false);
          setComplete(false);
          setServerError("");
        }}
        onChange={(e) => {
          setComplete(false);
          if (submitted) setErrors(validate(e.currentTarget));
        }}
        onSubmit={(e) => {
          e.preventDefault();
          const form = e.currentTarget;
          const next = validate(form);
          setErrors(next);
          setSubmitted(true);
          setComplete(false);
          setServerError("");
          const first = Object.keys(next)[0];
          if (first) {
            form.querySelector<HTMLElement>('[name="' + first + '"]')?.focus();
            return;
          }
          onValid?.(form);
          if (!onSubmit) {
            setComplete(true);
            return;
          }
          const buttons = form.querySelectorAll<HTMLButtonElement>(
            'button[type="submit"], button:not([type])',
          );
          buttons.forEach((b) => (b.disabled = true));
          form.setAttribute("aria-busy", "true");
          onSubmit(form)
            .then(() => setComplete(true))
            .catch((error: unknown) => {
              const fields = apiErrorBody(error)?.fieldErrors ?? {};
              const mapped: Errors = {};
              for (const [key, message] of Object.entries(fields)) {
                mapped[fieldMap?.[key] ?? key] = message;
              }
              setErrors(mapped);
              const firstServer = Object.keys(mapped)[0];
              if (firstServer) {
                form.querySelector<HTMLElement>('[name="' + firstServer + '"]')?.focus();
              }
              setServerError(errorMessage(error));
            })
            .finally(() => {
              buttons.forEach((b) => (b.disabled = false));
              form.removeAttribute("aria-busy");
            });
        }}
      >
        {children}
        {serverError && (
          <p
            role="alert"
            className="col-span-full rounded-lg border border-[#f2d9d6] bg-[#fff3f1] p-3 text-sm text-danger"
          >
            {serverError}
          </p>
        )}
        {complete && notice && (
          <p
            role="status"
            className="rounded-lg bg-mist p-3 text-sm text-primary"
          >
            {notice}
          </p>
        )}
        {complete && confirmation && (
          <p
            role="status"
            className="col-span-full rounded-lg border border-green-200 bg-green-50 p-3 text-sm font-bold text-green-800"
          >
            {!onSubmit &&
              (config.mode === "demo" ? "Demo only. " : "Local preview only. ")}
            {confirmation}
          </p>
        )}
      </form>
    </ErrorsContext.Provider>
  );
}
export function FieldError({ id, message }: { id: string; message?: string }) {
  return message ? (
    <p role="alert" id={id} className="text-sm mt-1 text-danger">
      {message}
    </p>
  ) : null;
}
