import { FieldError, useError } from "./Forms";
import {
  useId,
  useState,
  type FormEvent,
  type InputHTMLAttributes,
  type ReactNode,
} from "react";
import { Search, X, type LucideIcon } from "lucide-react";

export function Field({
  icon: Icon,
  helper,
  label,
  required,
  className = "",
  ...props
}: InputHTMLAttributes<HTMLInputElement> & {
  label: string;
  helper?: string;
  icon?: LucideIcon;
}) {
  const id = useId();
  const error = useError(props.name);
  return (
    <div>
      <label className="form-label" htmlFor={id}>
        {label}
        {required && <span className="text-danger"> *</span>}
      </label>
      <div className="relative">
        {Icon && (
          <Icon
            aria-hidden="true"
            size={17}
            className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-primary"
          />
        )}
        <input
          id={id}
          aria-invalid={error ? true : undefined}
          required={required}
          className={`field ${className}`}
          {...props}
          aria-describedby={
            error ? id + "-error" : helper ? id + "-help" : undefined
          }
        />
      </div>{" "}
      {helper && !error && (
        <p id={id + "-help"} className="text-sm mt-1 text-muted">
          {helper}
        </p>
      )}
      <FieldError id={id + "-error"} message={error} />
    </div>
  );
}
export function TextArea({
  defaultValue,
  label,
  name,
  placeholder,
  required,
  className = "",
}: {
  label: string;
  name: string;
  defaultValue?: string;
  placeholder: string;
  required?: boolean;
  className?: string;
}) {
  const id = useId();
  const error = useError(name);
  return (
    <div>
      <label htmlFor={id} className="form-label">
        {label}
        {required && <span className="text-danger"> *</span>}
      </label>
      <textarea
        defaultValue={defaultValue}
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={error ? id + "-error" : undefined}
        className={`field min-h-24 resize-y ${className}`}
        name={name}
        placeholder={placeholder}
        required={required}
      />
      <FieldError id={id + "-error"} message={error} />
    </div>
  );
}
export function SelectField({
  label,
  name,
  options,
  required,
}: {
  label: string;
  name: string;
  options: string[];
  required?: boolean;
}) {
  const id = useId();
  const error = useError(name);
  return (
    <div>
      <label htmlFor={id} className="form-label">
        {label}
        {required && <span className="text-danger"> *</span>}
      </label>
      <select
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={error ? id + "-error" : undefined}
        name={name}
        className="field"
        required={required}
        defaultValue=""
      >
        <option value="" disabled>
          Select {label.toLowerCase()}
        </option>
        {options.map((option) => (
          <option key={option}>{option}</option>
        ))}
      </select>
      <FieldError id={id + "-error"} message={error} />
    </div>
  );
}
export function IconTile({
  icon: Icon,
  tone = "teal",
  large = false,
}: {
  icon: LucideIcon;
  tone?: string;
  large?: boolean;
}) {
  const tones: Record<string, string> = {
    teal: "bg-[#e2f0ed] text-[#25877e]",
    purple: "bg-[#eee9f4] text-[#8569a5]",
    gold: "bg-[#f8f0df] text-[#ac8343]",
    blue: "bg-[#e6eef7] text-[#5b80a9]",
    red: "bg-[#fceeea] text-[#ba6556]",
    slate: "bg-[#e9edf0] text-[#68788b]",
    dark: "bg-primary text-white",
  };
  return (
    <span
      className={`inline-flex shrink-0 items-center justify-center rounded-xl ${large ? "size-16" : "size-12"} ${tones[tone] ?? tones.teal}`}
    >
      <Icon size={large ? 30 : 27} strokeWidth={1.8} />
    </span>
  );
}
export function PageIntro({
  title,
  children,
  tag,
}: {
  title: string;
  children: ReactNode;
  tag?: string;
}) {
  return (
    <section className="bg-mist py-12 md:pt-20 md:pb-9">
      <div className="container-main">
        {tag && (
          <span className="rounded-full bg-[#dcefed] px-2 py-1 text-xs font-bold text-primary">
            {tag}
          </span>
        )}
        <h1 className="mt-2 text-4xl md:text-[44px] leading-tight text-navy">
          {title}
        </h1>
        <p className="mt-2 text-lg leading-relaxed text-[#526671]">
          {children}
        </p>
      </div>
    </section>
  );
}
export function SearchBox({
  placeholder,
  button = "Search",
  onSearch,
  label,
  initial = "",
}: {
  placeholder: string;
  button?: string;
  onSearch: (value: string) => void;
  label?: string;
  initial?: string;
}) {
  const [query, setQuery] = useState(initial);
  const submit = (event: FormEvent) => {
    event.preventDefault();
    onSearch(query.trim());
  };
  return (
    <form onSubmit={submit}>
      {label && <label className="form-label">{label}</label>}
      <div className="flex flex-col gap-4 sm:flex-row">
        <div className="relative flex-1">
          <Search
            className="absolute left-4 top-1/2 -translate-y-1/2 text-muted"
            size={23}
          />
          <input
            aria-label={label ?? placeholder}
            className="field pl-13"
            placeholder={placeholder}
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        </div>
        <button className="btn sm:min-w-[212px]">{button}</button>
      </div>
    </form>
  );
}
export function Dialog({
  title,
  children,
  onClose,
}: {
  title: string;
  children: ReactNode;
  onClose: () => void;
}) {
  // Native dialog supplies modal focus containment and Escape behavior.
  const ref = (node: HTMLDialogElement | null) => {
    if (node && !node.open) node.showModal();
  };
  return (
    <dialog
      ref={ref}
      aria-label={title}
      onCancel={onClose}
      className="m-auto w-[min(92vw,640px)] rounded-2xl border border-line bg-white p-7 text-ink shadow-xl backdrop:bg-navy/35"
    >
      <div className="mb-5 flex items-center justify-between gap-4">
        <h2 className="text-2xl">{title}</h2>
        <button aria-label="Close" onClick={onClose}>
          <X />
        </button>
      </div>
      {children}
    </dialog>
  );
}
export function DemoNotice({ children }: { children: ReactNode }) {
  return (
    <p
      role="status"
      className="mt-4 rounded-lg bg-mist p-3 text-sm text-primary"
    >
      {children}
    </p>
  );
}
