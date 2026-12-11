# Pre-Publication & Compliance Checklist (404RecipeNotFound)

Complete these items before publishing the site or finalising the legal documents.

---

## 1. University & Legal Review
- [ ] **Data Controller & University Relationship:** Confirm the precise data-controller arrangement with the university's privacy adviser.
- [ ] **Lawful Bases Review:** Have the university's privacy contact review and confirm the UK GDPR lawful bases (Contract Art. 6(1)(b) and Legitimate Interests Art. 6(1)(f) / Art. 6(1)(ea)) in `privacy_policy_draft.md`.
- [ ] **University Name & Endorsement Wording:** Replace `[Insert University Name]` in `terms_of_use_draft.md` and confirm with your module leader whether specific non-endorsement wording is required.
- [ ] **Final Policy Review:** Have the final text of both documents reviewed by the project supervisor or university privacy contact before publication.

## 2. Online Safety Act 2023 (UK) Compliance
- [ ] **Reporting Mechanism:** Add a simple **"Report" button** on recipes/profiles (e.g., sending an email to `404.recipe.not.found@spudsstuff.uk` or logging a flag in the database).
- [ ] **Content Moderation / Takedown:** Decide which team member(s) will review flagged content and how quickly it will be removed.
- [ ] **Illegal Content Risk Assessment:** Briefly document in your project notes what risks exist (e.g., explicit photos uploaded instead of food photos) and how they are mitigated (e.g., file type/size limits, reporting button, admin delete capability).

## 3. Technical, Infrastructure & Security
- [ ] **Image Metadata Stripping:** Complete the image metadata-stripping story and verify that EXIF/location metadata is removed from **all** uploaded images (not just profile pictures) before they are stored or published.
- [ ] **Frontend Verification:** Review the deployed frontend for JWT/token storage, browser storage, cookies, analytics, advertising, and other tracking. Update Section 7 of `privacy_policy_draft.md` with the findings.
- [ ] **HTTPS & Redirects:** Verify certificate validity, HTTP-to-HTTPS redirection, and secure token/header handling on the public deployment.
- [ ] **Search Engine Indexing:** Confirm the site is configured (e.g., `robots.txt` / `noindex` meta tags) to discourage search engine indexing.
- [ ] **Hosting & Metrics Details:** Confirm the home VM setup, database/backup access, Graphite/metrics provider retention, exact countries, and any international data transfers.
- [ ] **Synthetic Data:** Populate the live deployment with dummy accounts and sample recipes for grading where possible, rather than real user data.
- [ ] **Security & Breach Plan:** Restrict database/hosting access, keep credentials out of source control, apply security updates, and document a plan for handling suspected data breaches.

## 4. UI & Data Subject Rights
- [x] **Sign-Up Agreement (backend, 11 December 2026):** `POST /api/v1/auth/signup` returns `400 Bad Request` and creates no account unless both `agreedToPrivacyPolicy` and `agreedToTermsOfService` are `true`. The time of agreement is stored in `users.privacy_policy_accepted_at` and `users.terms_of_service_accepted_at` (migration `014-add-policy-consent-to-users`).
- [ ] **Sign-Up Agreement UI:** The registration form must link to the `Privacy Policy` and `Terms of Use` separately, with **two separate, unchecked** checkboxes: `I agree to the [Terms of Use]` (sends `agreedToTermsOfService`) and `I have read the [Privacy Policy]` (sends `agreedToPrivacyPolicy`). Block submission until both are checked, and show the server's 400 message if either is missing. Do not describe either checkbox as consent to all personal-data processing.
- [ ] **Existing Accounts:** Accounts created before 11 December 2026 have no agreement record. Decide whether to ask them to agree at their next sign-in.
- [ ] **Policy Versions:** Decide whether to record *which version* of each document a user agreed to. At present only the time is stored, so the version has to be worked out from each document's "Last updated" date. Also decide whether significant changes to the Terms of Use should require users to agree again (Section 7 currently treats continued use as acceptance).
- [ ] **Content Visibility Check:** Review each screen and endpoint before launch to confirm exactly what signed-out visitors can see (recipes, comments, reactions, profile fields).
- [ ] **Deletion & Request Process:** Confirm the identity-check process and response timeframe for manual data access/deletion requests sent to `404.recipe.not.found@spudsstuff.uk`.
- [ ] **Decommissioning (14 February 2027):** Confirm the deletion workflow for the database (including the sign-up agreement timestamps), backups, application logs, and metrics so no data remains accessible after the 14 February 2027 deadline.