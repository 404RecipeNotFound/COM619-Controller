# Pre-Publication & Compliance Checklist (404RecipeNotFound)

Complete these items before publishing the site or finalising the legal documents.

**Last reviewed against the code:** 12 December 2026 (backend `COM619-Controller`, frontend `404RecipeNotFound` on `development`).

---

## 0. Blockers found in the code review (12 December 2026)
These stop the site working as the policy drafts describe. Fix them, then recheck the items that depend on them. (Guest access was settled on 12 December 2026: guests see the recipe feed and are sent to sign in for anything else. See **Guest Access** and **Full Recipes and Comments Need Sign-In** below.)

- [ ] **Frontend and Backend APIs Don't Match:** Only sign-up, sign-in, `/auth/me`, the CSRF token, profile pictures and the policy pages use the backend's real API (frontend `src/api/handlers`). Recipes, recipe tiles, steps, ingredients, photos, comments and reactions go through an older client (frontend `src/auth/api`) that calls `/recipe/recipes/...` without the `/api/v1` prefix, expects an `AUTH_TOKEN` login cookie, and fetches CSRF from `/recipe/csrf` and sends it as `X-XSRF-TOKEN`. The backend has none of these: it serves `/api/v1/recipe/{uuid}`, `/api/v1/guest/tiles`, `/api/v1/recipe/{uuid}/comments` and `/api/v1/recipe/{uuid}/photos`, uses a bearer token, and expects `X-CSRF-TOKEN`. The backend also has no endpoints for steps, ingredients or reactions, nor for listing your own recipes. Until this is fixed, recipes and comments cannot load on the real deployment. Once fixed, recheck **Content Visibility**, **Frontend Verification** and **Reporting Mechanism** against the live site.
- [x] **Guest Access (backend, 12 December 2026):** `SecurityConfig` now lets signed-out visitors use `GET /api/v1/guest/**`, which is currently only the public recipe tile feed (`/guest/tiles`). Guest routes are read-only, and every other endpoint still needs sign-in apart from sign-up, sign-in, `/auth/csrf`, `/recipe/up` and `GET /policies/**`. `GuestEndpointsTest` runs the real security rules to check all three; `GuestControllerTest` bypasses security. Privacy Policy Section 4 says what the feed shows.
- [x] **Full Recipes and Comments Need Sign-In (decided 12 December 2026):** By design, guests only see the recipe feed. The full recipe (`GET /api/v1/recipe/{uuid}`), its comments and authors' profile pictures are for signed-in users only. The frontend matches this:
  - opening a recipe from the feed, or its comments, sends a signed-out visitor to the sign-in form, then back to the recipe afterwards (`guest.recipe` now has `requiresAuth`);
  - liking a recipe on the feed does the same.

  Privacy Policy Section 4 says this. Unit tests cover the redirect. The end-to-end tests were updated for it but have not been run yet.

## 1. University & Legal Review
- [x] **Data Controller & University Relationship (decided 12 December 2026):** The project team controls the data. The site and database are hosted on a team member's home server, the university has no access to them, and only the project team can reach the stored data. The marking lecturer signs up and uses the site as a standard user with no elevated privileges. Both drafts say this (Privacy Policy Sections 1, 6 and 9; Terms of Use Section 1). To keep this true, never give the marking lecturer (or anyone at the university) an admin or elevated account, database access, backups or server access.
- [ ] **Controller Names and Contacts (required by UK GDPR Art. 13):** Privacy Policy Section 1, "Who is responsible for your information" (draft and master), names the four team members as joint controllers in a table with placeholders. Fill in each member's name and contact email address in **both** files before launch. The site must not go live with the placeholders.
- [x] **What You Have to Provide (UK GDPR Art. 13(2)(e), added 12 December 2026):** Privacy Policy Section 2, "What you have to provide", says an email, a password and the agreement box are needed to create an account and what happens without them, and that everything else is optional.
- [ ] **International Transfers (UK GDPR Art. 13(1)(f), added 12 December 2026):** Privacy Policy Section 6, "Transfers outside the UK", says Cloudflare and Google may process data outside the UK, including in the US, under the UK–US data bridge. Before launch, confirm on dataprivacyframework.gov that Cloudflare, Inc. and Google LLC are both active participants with the UK Extension; if not, change the safeguard named in both files.
- [ ] **Lawful Bases Review:** Have the university's privacy contact review and confirm the UK GDPR lawful bases (Contract Art. 6(1)(b) and Legitimate Interests Art. 6(1)(f) / Art. 6(1)(ea)) in `privacy_policy_draft.md`.
- [ ] **University Name & Endorsement Wording:** The `[Insert University Name]` placeholder was replaced on 12 December 2026 with "the university" in the Terms of Use draft and master. Confirm with your module leader whether the university must be named, or specific non-endorsement wording is required.
- [ ] **Final Policy Review:** Have the final text of both documents reviewed by the project supervisor or university privacy contact. **Master files written (12 December 2026):** `privacy_policy_master.md` and `terms_of_use_master.md` in `docs/policies/public/` now hold the full text of the drafts, without the draft banner, the lawful-bases reviewer note or any internal notes. They are served by the policy endpoints, so they go live with the next deployment. Until the review is done, make every change in the draft and the master together, and archive the old master in `docs/policies/internal/legacy/` before replacing it once the site is live (Project Rules 2.6).
- [x] **Policy Display (frontend and backend, 12 December 2026):** The frontend's Privacy Policy and Terms of Use pages fetch `GET /api/v1/policies/privacy-policy` and `GET /api/v1/policies/terms-of-use`, which serve `docs/policies/public/*_master.md`. They no longer carry their own copy, so publishing means updating the master files. The Markdown is rendered with raw HTML disabled. An empty master file returns `404`, and the page says the policy hasn't been published yet. Both master files now contain the full text (see **Final Policy Review**).

## 2. Online Safety Act 2023 (UK) Compliance
- [x] **Reporting Mechanism (frontend, 12 December 2026):** Reports go by email to `404.recipe.not.found@spudsstuff.uk`. Reports are not logged in the database, and there are no public profile pages to report.
  - **Recipes:** recipe pages have a report flag for anyone but the author. It opens an email with the recipe's uuid in the subject.
  - **Comments:** each comment (except your own) has a report flag whose subject includes the comment's uuid and the recipe's uuid. The general link in the commenting rules banner remains as a fallback.
  - **Without the links:** users can email the recipe ID from the recipe's URL (`/recipes/<recipeId>`) with a description of the problem, quoting the comment's text for comments. Users are not asked for the author ID; the team finds the author from the recipe ID.

  Terms of Use Section 3 ("Reporting content") explains all of this. The flags have unit tests, but recheck them on the live site once the **Frontend and Backend APIs Don't Match** blocker is fixed.
- [ ] **Content Moderation / Takedown (legal requirement):** Illegal content must be removed swiftly once the team knows about it. **Decided (12 December 2026):** this will be built on the backend, as team moderation endpoints to remove any recipe, photo or comment and suspend accounts. Not built yet: today the backend has no admin or moderator features (`SecurityConfig` has a `/auth/admin/**` rule for `ROLE_ADMIN`, but no endpoint uses it), so removing someone else's content means editing the database. The published Illegal Content Risk Assessment commits the team to checking the reports inbox **at least daily** and removing illegal content **within 24 hours** of a report being read. Agree who does this.
- [x] **Illegal Content Risk Assessment (legal requirement, published 12 December 2026):** Drafted in `docs/drafts/internal/illegal_content_risk_assessment.md` and published as `illegal_content_risk_assessment_master.md`. It follows Ofcom's four steps.
  - **Result:** low risk overall; medium for image-based harms (abuse images, intimate image abuse, extreme pornography) and for hate and harassment; nothing high.
  - **Not taken:** hash matching and keyword filtering, as not proportionate.
- [ ] **Accountable Person (Online Safety):** the Illegal Content Risk Assessment names a person responsible for the service's online safety duties, as `[Team member name]`. Fill it in in the draft and the master before launch.
- [ ] **Team Review of the Assessments:** Claude wrote all three assessments from the code and its understanding of Ofcom's approach. They follow the four steps on Ofcom's online safety toolkit task list, but weren't checked line by line against Ofcom's Risk Profiles or guidance. Read all three, and change any risk level, measure or commitment the team disagrees with, in both the draft and the master.
- [x] **Children's Access Assessment (legal requirement, published 12 December 2026):** Drafted in `docs/drafts/internal/childrens_access_assessment.md` and published as `childrens_access_assessment_master.md`.
  - **Conclusion:** likely to be accessed by children. There are no age checks, the feed is public, and the child user condition can't be ruled out.
  - **Age assurance:** considered and not taken.
- [x] **Children's Risk Assessment (legal requirement, published 12 December 2026):** Drafted in `docs/drafts/internal/childrens_risk_assessment.md` and published as `childrens_risk_assessment_master.md`. It covers every kind of content harmful to children in Ofcom's glossary.
  - **Result:** low risk for every kind, so a low-risk service for children.
  - **Terms of Use:** Section 3 now has "Protecting children", in the draft and master.
- [ ] **Assessments on the Website:** All three assessments are public, served like the policies to anyone, signed in or not.
  - **Endpoints:** `GET /api/v1/policies/illegal-content-risk-assessment`, `/childrens-access-assessment` and `/childrens-risk-assessment` (tested in `PolicyEndpointsTest`).
  - **Dates:** set in `policy_dates.json` (Project Rules 2.8).
  - **The frontend has no pages or links for them yet,** so users can't find them on the site.
- [x] **Complaints Procedure and Illegal Content Terms (Terms of Use, 12 December 2026):** Terms of Use Section 3 (draft and master) has two new parts:
  - **"How we deal with illegal content":** reviewed and removed as quickly as possible, accounts may be suspended or deleted, reported to the police or relevant authority where required.
  - **"Complaints and appeals":** users can complain about content, about decisions on their own content or account, and about how safety measures are run. Complaints go by email to the reports address with "Complaint" in the subject, sent from the account's email if it is about their own account. Replies come within 7 days; wrongly removed content is restored where possible, or the user can post it again.

## 3. Technical, Infrastructure & Security
- [ ] **Image Metadata Stripping (backend built 12 December 2026, verification outstanding):** Every uploaded image is decoded and encoded again before it is stored, so no metadata (EXIF, GPS, PNG text or `eXIf` chunks) from the original file is kept (`ImageMetadataStripper`).
  - **Profile pictures** are always stored as a new PNG (`ProfilePicturePolicy`). Ones larger than 4096 pixels on a side are rejected.
  - **Recipe photos** keep their format: a JPEG becomes a new JPEG at quality 0.9, a PNG a new PNG (`RecipePhotoPolicy.stripMetadata`). Ones larger than 4096 pixels on a side are shrunk to fit.
  - **Sideways photos:** JPEGs are turned upright using their EXIF orientation before it is removed.
  - **Tests:** unit tests upload images carrying EXIF/text metadata and check none of it is stored.

  **Still to do:** the database-backed service tests (including `RecipePhotoServiceTest.storedPhotosHaveNoMetadata`) need Docker and have not been run yet. Run them, and check an upload on the live site before launch.
- [ ] **Frontend Verification (frontend source, 12 December 2026):** Reviewed the frontend source; findings are in Section 7 of `privacy_policy_draft.md`.
  - The JWT is kept in `sessionStorage` (not `localStorage` or a cookie).
  - The theme choice is kept in `localStorage`. (The comment section can still save an unsent comment in `sessionStorage` while its author signs in, but guests can no longer reach the comment box, so it never happens; the policy no longer lists it.)
  - The backend's `JSESSIONID` cookie holds the CSRF token.
  - There is no analytics, advertising or tracking.

  Unticked because the older recipe client (see Section 0) still refers to an `AUTH_TOKEN` cookie and an `XSRF-TOKEN` cookie. The backend sets neither, so they will go once the client is replaced. Recheck browser storage against the live deployment after that.
- [x] **Google Fonts (disclosed, 12 December 2026):** The frontend loads its fonts from `fonts.googleapis.com` / `fonts.gstatic.com` (`src/assets/main.css`), so Google receives each visitor's IP address and browser details. We are keeping Google Fonts and disclosing it: `privacy_policy_draft.md` lists Google as a provider (Section 6), gives Legitimate Interests as the lawful basis (Section 3, to be confirmed in the Lawful Bases Review), and notes it under browser storage and tracking (Section 7). If the fonts are ever self-hosted, remove those mentions.
- [x] **No Internal IDs Exposed (backend and frontend, 12 December 2026):** Sign up and `GET /api/v1/auth/me` return `UserDetailDto` (`uuid`, email, names, agreement times, created time), never the `users.id` column, the password hash or the picture bytes (commit `c645ade`). Recipe tiles and comments return the author's uuid only; comments also return a display name built from the author's first name and surname, or a generic name if they gave none. The frontend only reads, stores and sends uuids. A non-uuid recipe link shows "not found" without calling the API.
- [ ] **HTTPS & Redirects:** Verify certificate validity, HTTP-to-HTTPS redirection, and secure token/header handling on the public deployment (traffic goes through Cloudflare).
- [x] **Search Engine Indexing (frontend, 12 December 2026):** The frontend serves `robots.txt` with `Disallow: /`, and `index.html` has `<meta name="robots" content="noindex, nofollow">`. Both are in the frontend build; check they are served on the live site.
- [x] **Application Logs (backend, checked 12 December 2026):** `log4j2.xml` writes to `logs/404-recipe-not-found.log`, rolling at 10 MB and keeping 5 compressed old files. The only messages the application writes are "Application Started", "/login hit" and "/me hit". No emails, IP addresses or content are logged, and no HTTP access log is enabled. Privacy Policy Section 8 says this. Recheck whenever logging is added.
- [ ] **Hosting & Metrics Details:** Confirm the home VM setup, database/backup access, Graphite/metrics provider retention, exact countries, and any international data transfers. **Note (12 December 2026):** metrics are sent to Graphite with `protocol: plaintext` on port 2003, so they cross the network unencrypted. They are counts and timings, not user data, but confirm where the Graphite host is and that this is acceptable. `/actuator/health` and `/actuator/metrics` are exposed but require sign-in.
- [ ] **Synthetic Data:** Populate the live deployment with dummy accounts and sample recipes for grading where possible, rather than real user data. The backend's mock services (`app.test-data.enabled=true`) are in-memory only, for development; they are not seed data for the live database.
- [ ] **Security & Breach Plan:** Restrict database/hosting access, apply security updates, and document a plan for handling suspected data breaches. **In place (12 December 2026):**
  - the database password and Graphite host are Jasypt-encrypted in `application.yml`;
  - the JWT secret and Jasypt password come from environment variables;
  - CSRF protection is on;
  - sessions are stateless JWTs that expire after 1 hour by default (`APP_JWT_EXPIRATION`).
- [ ] **Personal Data Breaches (legal requirement; action we will take):** If personal data is lost, stolen, destroyed, changed, or seen by someone who shouldn't see it:
  - report it to the ICO within **72 hours** of finding out, unless it is unlikely to put anyone at risk (UK GDPR Art. 33);
  - tell the affected users without undue delay if it is likely to put them at **high** risk (Art. 34);
  - keep a written record of **every** breach, including ones not reported, with what happened, its effects and what was done.

  Before launch, agree which team member makes the call on reporting and who keeps the record. All four team members must know these rules. A full written plan is good practice but not required.

## 3a. Registration with the ICO
- [ ] **ICO Data Protection Fee (action we will take):** **Team position (12 December 2026):** no fee is due, because the project is not for profit.

  The ICO's not-for-profit exemption has conditions. The organisation must not be run for profit, and it may only process data to establish or maintain membership or support, or to provide activities for its members or people in regular contact with it.

  Before launch:
  - complete the ICO's online fee self-assessment ("Do I need to pay a data protection fee?");
  - save the result, with the date, in the project notes.

  If the self-assessment says a fee is due, pay it before the site goes live.

## 4. UI & Data Subject Rights
- [x] **Sign-Up Agreement (backend, 11 December 2026):** `POST /api/v1/auth/signup` returns `400 Bad Request` and creates no account unless both `agreedToPrivacyPolicy` and `agreedToTermsOfService` are `true`. The time of agreement is stored in `users.privacy_policy_accepted_at` and `users.terms_of_service_accepted_at` (migration `014-add-policy-consent-to-users`).
- [x] **Sign-Up Agreement UI (frontend, 12 December 2026):** The sign-up form calls `POST /api/v1/auth/signup` and links to the `Privacy Policy` and `Terms of Use` separately (each opens in a new tab). It has an unchecked agreement checkbox, blocks submission until it is ticked, sends `agreedToPrivacyPolicy` and `agreedToTermsOfService`, and shows the server's 400 message. The checkbox is not described as consent to data processing. Sign-up only asks for email and password. Names are optional, aren't collected at sign-up, and there is no endpoint for setting them yet.
- [x] **Agreement Checkbox (decided 12 December 2026):** Sign-up uses **one** combined checkbox ("I agree to the Privacy Policy and Terms of Use") that sends `true` for both `agreedToPrivacyPolicy` and `agreedToTermsOfService`, rather than the two separate checkboxes this checklist originally suggested. Both policy drafts describe a single box. Raise it in the Final Policy Review.
- [x] **Existing Accounts (not applicable, 12 December 2026):** The system is not live and has no user accounts, so every account will be created through the sign-up agreement and have an agreement record. Any development or test accounts must be cleared from the database before launch.
- [ ] **Policy Versions:** Decide whether to record *which version* of each document a user agreed to. At present only the time is stored. The version can be worked out by comparing it with each document's "Last updated" date (`policy_dates.json`) and the archived versions in `docs/policies/internal/legacy/`.
- [x] **Agreeing Again After Changes (decided 12 December 2026):** Significant changes to the Terms of Use or the Privacy Policy require users to agree again at their next sign-in; continued use no longer counts as acceptance. Section 7 of the Terms of Use draft and Section 12 of the Privacy Policy draft now say this (the Privacy Policy asks users to confirm they have read it, not to consent). **Will not be built:** neither document will change once the site is live. The current dates of both master documents are recorded in `docs/policies/public/policy_dates.json` (Project Rules 2.7), which the backend could compare with `users.terms_of_service_accepted_at` and `users.privacy_policy_accepted_at` if this were ever needed.
- [x] **Policy Dates (12 December 2026):** `docs/policies/public/policy_dates.json` has `lastUpdated: "2026-12-12"` for both documents, matching the "Last updated" date in each master file. If the review changes either master before launch, update its date in both places.
- [ ] **Content Visibility Check:** Confirm on the live site exactly what signed-out visitors and other signed-in users can see. **Backend as of 12 December 2026:**
  - **Signed out:** the policy pages, and the public recipe tile feed (title, description, author uuid, one photo, like and favourite counts for public, published recipes).
  - **Signed in, public published recipes:** tiles (title, description, author uuid, first photo, like and favourite counts), the full recipe, and its comments (author uuid, display name, text, pinned state, times).
  - **Signed in, profile pictures:** any user's, by uuid (`GET /api/v1/user/{userUuid}/profile-picture`).
  - **Private recipes and drafts:** their author only.
  - **Never shown:** emails and the agreement times, which only come back for your own account (`/auth/me`).

  Privacy Policy Section 4 describes this.
- [x] **Deletion & Request Process (decided 12 December 2026):** Data access and deletion requests must be emailed to `404.recipe.not.found@spudsstuff.uk` from the email address recorded for the account; that is the identity check, and requests from any other address are not acted on. The team responds within 7 days of receipt, including weekends. Section 9 of the Privacy Policy draft says this. There is no self-service account deletion, so the team deletes accounts in the database.
- [ ] **Decommissioning (14 February 2027):** Confirm the deletion workflow so no data remains accessible after the 14 February 2027 deadline. It must cover:
  - the database, including profile pictures, recipe photos and the sign-up agreement timestamps;
  - backups;
  - application logs (`logs/404-recipe-not-found.log` and the rolled `.log.gz` files);
  - Graphite metrics.
