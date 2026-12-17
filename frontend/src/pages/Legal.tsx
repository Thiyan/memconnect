import type { ReactNode } from "react";
import { Link } from "react-router-dom";
import { Header } from "../layouts/Layouts";

/**
 * Impressum (Austrian ECG §5 / MedienG §25), Privacy Policy (GDPR Art. 13) and Terms of Use.
 * MemConnect is a non-commercial student prototype, so the texts say so plainly.
 */

/** Team contact for legal requests. Leave empty to point to the GitHub repository instead. */
const CONTACT_EMAIL = "contact@memconnect.com";
const REPO_URL = "https://github.com/Thiyan/memconnect";
const TEAM = [
  "Thiyan Arumugam",
  "Michael Baumgartner",
  "Simran Loach",
  "Tauhidur Rahman Rana",
  "Dasuni Apeksha Wickramaarachchi",
];
const LAST_UPDATED = "17 December 2026";

function Contact() {
  return CONTACT_EMAIL ? (
    <a className="small-link" href={`mailto:${CONTACT_EMAIL}`}>
      {CONTACT_EMAIL}
    </a>
  ) : (
    <a className="small-link" href={REPO_URL} target="_blank" rel="noreferrer">
      GitHub repository (open an issue)
    </a>
  );
}

function LegalPage({ title, children }: { title: string; children: ReactNode }) {
  return (
    <>
      <Header />
      <main className="bg-mist py-10">
        <article className="mx-auto max-w-[820px] px-5 sm:px-10">
          <h1 className="section-title">{title}</h1>
          <p className="mt-1 text-sm text-muted">Last updated: {LAST_UPDATED}</p>
          <div className="card mt-6 space-y-6 p-6 sm:p-8 text-sm leading-relaxed text-ink">
            {children}
          </div>
        </article>
      </main>
    </>
  );
}

function Section({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section>
      <h2 className="mb-2 text-lg font-bold text-navy">{title}</h2>
      <div className="space-y-2">{children}</div>
    </section>
  );
}

export function Impressum() {
  return (
    <LegalPage title="Impressum">
      <p>
        Information according to §5 E-Commerce-Gesetz (ECG) and disclosure according to §25
        Mediengesetz (MedienG).
      </p>
      <Section title="Website owner and publisher">
        <p>
          MemConnect project team, a non-commercial student project of the course Web
          Engineering (winter term 2026) at Johannes Kepler University Linz.
        </p>
        <ul className="list-disc pl-5">
          {TEAM.map((name) => (
            <li key={name}>{name}</li>
          ))}
        </ul>
      </Section>
      <Section title="Address">
        <p>
          c/o Johannes Kepler University Linz
          <br />
          Altenberger Straße 69
          <br />
          4040 Linz, Austria
        </p>
      </Section>
      <Section title="Contact">
        <p>
          <Contact />
        </p>
      </Section>
      <Section title="Purpose of this website">
        <p>
          MemConnect is a university prototype of a community platform for people living with
          dementia, their caregivers, volunteers and specialists. It is not a company, has no
          commercial purpose, and is not entered in the commercial register. No VAT number
          applies.
        </p>
      </Section>
      <Section title="Medical disclaimer">
        <p>
          The content on MemConnect is general information and peer support only. It is not
          medical advice and does not replace a doctor, therapist or other professional. In an
          emergency, call 144 (ambulance) or 112 (European emergency number). See also our{" "}
          <Link className="small-link" to="/emergency">
            emergency contacts
          </Link>
          .
        </p>
      </Section>
      <Section title="Liability for content and links">
        <p>
          We prepared the content with care but cannot guarantee that it is complete, correct
          or up to date. Forum posts and other user content reflect the views of their authors.
          Our knowledge base summarises and links to external sources such as the Alzheimer's
          Association; the operators of linked websites are solely responsible for their
          content. We had no knowledge of unlawful content at the time of linking and will
          remove such links once we become aware of them.
        </p>
      </Section>
      <Section title="Copyright">
        <p>
          The design and texts of this website belong to the project team unless stated
          otherwise. Third-party content is marked with its source.
        </p>
      </Section>
      <p>
        How we handle personal data is explained in our{" "}
        <Link className="small-link" to="/privacy">
          Privacy Policy
        </Link>
        .
      </p>
    </LegalPage>
  );
}

export function Privacy() {
  return (
    <LegalPage title="Privacy Policy">
      <p>
        This policy explains which personal data MemConnect processes, why, and what rights you
        have under the General Data Protection Regulation (GDPR) and the Austrian Data
        Protection Act (DSG).
      </p>
      <p className="rounded-lg bg-mist p-4 font-bold">
        MemConnect is a student prototype. Please use test data and do not enter real health
        information about yourself or anyone else.
      </p>
      <Section title="1. Controller">
        <p>
          MemConnect project team, c/o Johannes Kepler University Linz, Altenberger Straße 69,
          4040 Linz, Austria. Contact: <Contact />. Full details are in the{" "}
          <Link className="small-link" to="/impressum">
            Impressum
          </Link>
          .
        </p>
      </Section>
      <Section title="2. Data we process">
        <ul className="list-disc space-y-1 pl-5">
          <li>
            <strong>Account data:</strong> name, email address, role (for example caregiver or
            volunteer) and your password, which is stored only as a secure hash.
          </li>
          <li>
            <strong>Profile data:</strong> details you add to your profile, such as your
            location, availability or preferences.
          </li>
          <li>
            <strong>Content you create:</strong> forum posts and replies, events, MemBuddy
            requests and messages, fundraising requests and logged volunteer hours.
          </li>
          <li>
            <strong>Notifications</strong> that we generate for your account.
          </li>
          <li>
            <strong>Technical data:</strong> when you use the site, our hosting provider
            processes your IP address and request details in server logs to run and secure the
            service.
          </li>
        </ul>
        <p>
          Content about dementia may reveal health information (a special category of data
          under Art. 9 GDPR). Share only what you are comfortable with; we process it only to
          show it to the community as you intend.
        </p>
      </Section>
      <Section title="3. Purposes and legal basis">
        <ul className="list-disc space-y-1 pl-5">
          <li>
            Providing your account and the community features: performance of the user
            agreement (Art. 6(1)(b) GDPR).
          </li>
          <li>
            Health-related information you choose to share: your explicit consent given at
            registration (Art. 6(1)(a) and Art. 9(2)(a) GDPR). You can withdraw it at any
            time; this does not affect processing that happened before.
          </li>
          <li>
            Security and error analysis through server logs: our legitimate interest in a safe
            and working service (Art. 6(1)(f) GDPR).
          </li>
        </ul>
      </Section>
      <Section title="4. Browser storage, cookies and tracking">
        <p>
          When you sign in, a sign-in token is kept in your browser's session storage. It is
          removed when you log out or close the tab. MemConnect uses no cookies, no analytics,
          no advertising and no tracking, so no cookie banner is needed.
        </p>
      </Section>
      <Section title="5. Recipients and hosting">
        <p>
          The backend and the database are hosted by Render Services, Inc. on servers in
          Frankfurt, Germany (EU). Render processes data on our behalf as a processor (Art. 28
          GDPR). As Render is a US company, access from the USA (for example for support) cannot
          be ruled out; such transfers rely on the safeguards of Art. 46 GDPR, such as the EU
          Standard Contractual Clauses in Render's data processing terms. The website files are
          delivered through Render's content delivery network. We do not sell your data or
          share it with anyone else.
        </p>
        <p>
          Your profile name and the content you post are visible to other members; forum posts
          can also be read by visitors who are not signed in.
        </p>
      </Section>
      <Section title="6. How long we keep data">
        <p>
          We keep your data while your account exists. As this is a course prototype, the
          whole database is deleted at the latest when the course ends.
        </p>
      </Section>
      <Section title="7. Your rights">
        <p>
          You have the right to access (Art. 15), rectification (Art. 16), erasure (Art. 17),
          restriction of processing (Art. 18), data portability (Art. 20) and to object (Art.
          21). To use these rights, contact us via <Contact />.
        </p>
        <p>
          You can also lodge a complaint with the Austrian Data Protection Authority
          (Datenschutzbehörde), Barichgasse 40–42, 1030 Vienna,{" "}
          <a className="small-link" href="https://www.dsb.gv.at" target="_blank" rel="noreferrer">
            dsb.gv.at
          </a>
          .
        </p>
      </Section>
      <Section title="8. Changes">
        <p>We update this policy when the platform changes. The date at the top shows the latest version.</p>
      </Section>
    </LegalPage>
  );
}

export function Terms() {
  return (
    <LegalPage title="Terms of Use">
      <p>
        These terms apply to everyone who uses MemConnect. By creating an account you agree to
        them.
      </p>
      <Section title="1. About MemConnect">
        <p>
          MemConnect is a free, non-commercial student prototype (see{" "}
          <Link className="small-link" to="/impressum">
            Impressum
          </Link>
          ). It may change, be unavailable at times, or be shut down, and all data may be
          deleted when the course ends.
        </p>
      </Section>
      <Section title="2. Not medical advice">
        <p>
          Information, forum posts and messages on MemConnect are general information and peer
          support. They do not replace professional medical, legal or financial advice. In an
          emergency, call 144 (ambulance) or 112.
        </p>
      </Section>
      <Section title="3. Your account">
        <ul className="list-disc space-y-1 pl-5">
          <li>Give accurate information and choose the role that fits you.</li>
          <li>Keep your password to yourself; you are responsible for activity on your account.</li>
          <li>You must be at least 16 years old to register.</li>
        </ul>
      </Section>
      <Section title="4. Community rules">
        <ul className="list-disc space-y-1 pl-5">
          <li>Be respectful and kind; no harassment, hate speech or discrimination.</li>
          <li>
            Respect privacy: do not share personal or health details of other people without
            their permission.
          </li>
          <li>No advertising, spam, scams or unlawful content.</li>
          <li>
            Volunteers and specialists help in good faith; never ask for or share bank details,
            passwords or money outside the Fundraising Hub.
          </li>
        </ul>
        <p>
          We may remove content or suspend accounts that break these rules. Report problems to{" "}
          <Contact />.
        </p>
      </Section>
      <Section title="5. Your content">
        <p>
          You keep the rights to what you post. You allow us to show it on MemConnect for as
          long as it is online. You are responsible for what you post.
        </p>
      </Section>
      <Section title="6. Fundraising">
        <p>
          Fundraising requests are reviewed by an administrator before they are published.
          MemConnect does not process payments and is not responsible for agreements between
          members.
        </p>
      </Section>
      <Section title="7. Liability">
        <p>
          MemConnect is provided as it is, without any guarantee. We are liable only for intent
          and gross negligence, as far as the law allows.
        </p>
      </Section>
      <Section title="8. Privacy and law">
        <p>
          How we handle your data is described in our{" "}
          <Link className="small-link" to="/privacy">
            Privacy Policy
          </Link>
          . Austrian law applies.
        </p>
      </Section>
    </LegalPage>
  );
}
