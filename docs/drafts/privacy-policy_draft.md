# Privacy Policy

> **Draft — do not publish until the items in “Before publication” are completed and the policy has been reviewed by the project supervisor or the university's privacy contact.** This draft describes the expected recipe-sharing system based on the backend currently in this repository. It is not legal advice.

**Last updated:** 11 December 2026

## 1. Who operates this service?

This service is a non-commercial university student project named **404RecipeNotFound**, developed for the **COM619** module.

The project team is responsible for operating the system for the duration of the module, but the precise data-controller arrangement with the university has not yet been confirmed by university privacy advisers. This policy does not state or imply that the university endorses or operates the service unless that is confirmed.

For privacy questions, data deletion requests, or reports about content, contact: **404.recipe.not.found@spudsstuff.uk**.

## 2. Information we handle

Depending on how you use the service, it may handle:

- **Account information:** email address, first name and surname (both optional), account identifier, and account creation time.
- **Sign-up agreement records:** the date and time you agreed to the Terms of Use and confirmed you had read this Privacy Policy. We keep these as a record that you agreed when you created your account.
- **Authentication information:** a password hash. The application uses BCrypt password hashing; it does not need to store your password in readable form.
- **Profile image:** the image you choose to upload as your profile picture.
- **Recipe content:** recipe titles and descriptions, ingredients and quantities, instructions, preparation and cooking details, and recipe photos.
- **User interactions:** comments and reactions such as likes or favourites, where those features are used.
- **Technical and diagnostic information:** operational measurements used to monitor the application. The backend is configured to export application metrics to a Graphite service. The exact metrics collected, local retention, and the metrics provider's retention period must be confirmed before publication.
- **Information in communications:** details you choose to include when contacting the project team.

Do not include sensitive personal information in recipes, comments, images, or other content.

## 3. How we use information

The project expects to use this information to:

- create and maintain accounts and authenticate users;
- let users create, edit, and display recipes;
- store profile and recipe images;
- provide recipe comments and reactions;
- maintain and troubleshoot the service; and
- respond to privacy, support, or content reports.

**The project's UK GDPR lawful basis must be confirmed before publication.** We should not yet describe account data or public recipe content as processed under a particular lawful basis unless it has been checked by the appropriate university/privacy adviser. A sign-up checkbox must not be treated as a substitute for selecting an appropriate lawful basis. Agreement to Terms of Use, where required, should be presented separately from consent to any optional processing.

> **Internal note (implemented 11 December 2026):** the sign-up endpoint (`POST /api/v1/auth/signup`) now refuses registration with `400 Bad Request` unless the request has both `agreedToPrivacyPolicy: true` and `agreedToTermsOfService: true`. Missing, `null` or `false` values are all refused, and no account is created. When both are true, the time of agreement is stored in `users.privacy_policy_accepted_at` and `users.terms_of_service_accepted_at` (migration `014-add-policy-consent-to-users`). Accounts created before this change have `null` in both columns. These records show that the user agreed to the terms and saw the policy. They are **not** a UK GDPR lawful basis or consent for processing, so the lawful-basis item below is still open.

## 4. Content visibility

Recipes marked public or published, and their associated recipe information and photos, may be viewable by anyone, including people who are not signed in. The guest recipe view currently returns recipe tile information, including title, description, the recipe author's public identifier, a photo, and reaction counts.

Only publish material you are comfortable sharing publicly. The current backend provides authenticated users with access to their own profile image; this draft does not promise that profile images or other account details are displayed publicly. The team should review each screen and endpoint before launch to confirm exactly what visitors can see.

The source repository is not open source and is being kept inaccessible to the public until marking is complete. This does not automatically make recipe content or account profiles private; the application must separately control what signed-in and signed-out users can access.

## 5. Images and metadata

The application accepts JPEG, PNG, and WebP image data and limits an individual multipart upload to 5 MB. It checks image signatures; this does not guarantee that an image is harmless or remove information embedded in it.

**A story is in progress to remove metadata from uploaded photos. Until that work is verified, the current backend should not be assumed to strip EXIF or other embedded image metadata.** Photos may therefore contain information such as the date, device, or location where they were taken. Remove metadata yourself before uploading an image that will be displayed publicly.

## 6. Sharing and service providers

Information may be accessible to authorised members of the student project team who operate or maintain the service. The application and database are hosted locally on a virtual machine at a team member's home. No third-party hosting provider is currently identified in this repository.

The team must confirm whether the public VM, database, backups, networking provider, and metrics service store or transmit information outside the UK. They must record access and international-transfer arrangements before publication.

The project does not intend to sell personal information or use it for targeted advertising. Any analytics, tracking, error-monitoring, or other third-party integrations must be listed here before they are enabled.

## 7. Login tokens, cookies, and analytics

The backend uses stateless authentication with signed bearer tokens. Its configured token lifetime defaults to one hour. The backend configuration reviewed for this draft does not establish a traditional server-side login session or show a login cookie.

The frontend is maintained outside this repository, so its JWT storage, browser storage, cookies, analytics, advertising, and other tracking behavior have not been verified. This section must be checked against the deployed frontend. Do not state that the service uses only strictly necessary cookies or has no analytics until that check is complete. Any non-essential cookies or similar technologies must be described and handled in accordance with applicable UK rules.

## 8. How long information is kept

The project intends to keep information only while it is needed to operate and assess the student project. **All account and user-submitted data, including stored profiles, profile photos, recipes, recipe photos, comments, and reactions, will be permanently wiped in mid-January after marking is complete.**

Before publication, confirm the exact mid-January date and set out the treatment of database backups, application logs, metrics, and copies held by hosting or support providers. No backup or log should remain accessible after the public deletion deadline unless there is a specific, documented reason to retain it.

## 9. Your choices and data protection rights

You can ask the project team to provide a copy of your personal information, correct inaccurate information, or delete information, and you may have rights to restrict or object to certain processing or to request data portability. These rights depend on the circumstances and applicable law.

The current backend does not provide a self-service account-deletion endpoint. To make a request before the scheduled wipe, contact **404.recipe.not.found@spudsstuff.uk** and include enough information for the team to locate your account. Do not send your password. The team should confirm the identity-check process and a response timeframe before publication.

You may also complain to the UK Information Commissioner's Office (ICO): [ico.org.uk](https://ico.org.uk/). If the university is the controller or is involved in the project, its privacy contact may also be able to advise you.

## 10. Keeping information secure

The project uses access controls and BCrypt password hashing in the backend. No internet service can be guaranteed completely secure. The deployed service is publicly presented over HTTPS. The project team should verify certificate validity, redirection from HTTP, and secure token/header handling during deployment.

The project team should restrict database and hosting access to people who need it, keep credentials out of source control, apply security updates, and have a plan for handling suspected data breaches.

## 11. Children

Users must meet the minimum age required by applicable law for the jurisdiction in which they use the service. The project team has not selected a separate higher minimum age. If the service is to restrict UK users under a particular age, that rule must be added and enforced here before publication.

## 12. Changes to this policy

If the service or its data practices change, the project team will update this policy and show the revised date. Significant changes should be brought to users' attention before they take effect.

## Before publication

The project team must resolve each item below and update this draft:

- Confirm the precise data-controller and university relationship with the university/privacy adviser.
- Confirm the UK GDPR lawful bases for account, profile, recipe, reaction, comment, and security-processing purposes.
- Replace the mid-January statement with the exact calendar date and define backup/log deletion deadlines.
- Confirm the home VM setup, database and backup access, Graphite/metrics provider, exact countries, and any international transfers.
- Review the deployed frontend for token storage, cookies, analytics, advertising, and other tracking.
- Verify HTTPS and secure certificate/redirect configuration on the public deployment.
- Complete the image metadata-stripping story and verify that EXIF/location metadata is removed before images are stored or published.
- Confirm which information is visible to signed-out visitors, including recipes, comments, reactions, and profile fields.
- [x] Backend: refuse sign-up unless the user has agreed to both the Privacy Policy and the Terms of Use, and record when each was agreed (done 11 December 2026; see the internal note in section 3).
- Frontend: link this policy from account registration and other relevant screens. Show **two separate, unchecked** controls, one for this Privacy Policy and one for the Terms of Use, that send `agreedToPrivacyPolicy` and `agreedToTermsOfService`. Do not describe either control as consent to all personal-data processing.
- Decide what happens to accounts created before 11 December 2026, which have no agreement record (for example, ask them to agree at their next sign-in).
- Decide whether to record *which version* of each document a user agreed to. At present only the time is stored, so the version has to be worked out from each document's "Last updated" date.
- Add the sign-up agreement timestamps to section 8 retention and to the mid-January wipe.
- Have the final text reviewed by the university's appropriate privacy contact before publication.
