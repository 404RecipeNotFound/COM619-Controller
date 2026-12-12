# Privacy Policy

> **Draft — do not publish until all items in the publication checklist are completed and the policy has been reviewed by the project supervisor or the university's privacy contact.** This draft describes the expected recipe-sharing system based on the backend currently in this repository. It is not legal advice.

**Last updated:** 11 December 2026

## 1. Who operates this service?

This service is a non-commercial university student project named **404RecipeNotFound**, developed for the **COM619** module.

The project team is responsible for operating the system for the duration of the module, but the precise data-controller arrangement with the university has not yet been confirmed by university privacy advisers. This policy does not state or imply that the university endorses or operates the service unless that is confirmed.

For privacy questions, data deletion requests, or reports about content, contact: **404.recipe.not.found@spudsstuff.uk**.

## 2. Information we handle

Depending on how you use the service, it may handle:

- **Account information:** email address, optional first name, optional surname, account identifier, and account creation time. (Real names are optional to minimise personal data collected.)
- **Sign-up agreement records:** the date and time you agreed to the Terms of Use and confirmed you had read this Privacy Policy. We keep these as a record that you agreed when you created your account.
- **Authentication information:** a password hash. The application uses BCrypt password hashing; it does not store your password in readable form.
- **Profile image:** the optional image you choose to upload as your profile picture.
- **Recipe content:** recipe titles and descriptions, ingredients and quantities, instructions, preparation and cooking details, and recipe photos.
- **User interactions:** comments and reactions such as likes, bookmarks, or ratings, where those features are used.
- **Technical, security, and diagnostic information:** IP addresses are transmitted in HTTP request headers for security checks and DDoS mitigation (via Cloudflare), though we do not store IP addresses locally on our servers. The backend is also configured to export operational application metrics to a Graphite service.
- **Information in communications:** details you choose to include when contacting the project team.

Do not include sensitive personal information (such as medical dietary requirements or allergies) in recipes, comments, images, or other content.

## 3. How we use information and lawful bases

Under the UK GDPR, we rely on the following lawful bases for processing your information:

- **Account (registration, login, authentication):** **Contract** — Art. 6(1)(b), as it is necessary to provide the account service you requested.
- **Profile (optional identity & avatar):** **Contract** — Art. 6(1)(b), provided at your discretion to personalise your profile.
- **Recipe (creating, editing, publishing):** **Contract** — Art. 6(1)(b), as it is necessary to deliver the core user-generated content feature.
- **Reactions (likes, bookmarks, ratings):** **Legitimate Interests** — Art. 6(1)(f), supporting standard community engagement within users' reasonable expectations.
- **Comments (posting, displaying, moderating):** **Legitimate Interests** — Art. 6(1)(f), enabling discussion and moderation of spam or abuse.
- **Security Processing (DDoS mitigation, security checks):** **Legitimate Interests** — Art. 6(1)(f) and **Recognised Legitimate Interest** — Art. 6(1)(ea), necessary to protect the service from unauthorised access, DDoS attacks, and abuse.
- **Support & Communications:** Responding to privacy, support, or content reports.

*(Note: These lawful bases should be verified by the university's privacy contact before publication.)*

> **Internal note (implemented 11 December 2026):** the sign-up endpoint (`POST /api/v1/auth/signup`) refuses registration with `400 Bad Request` unless the request has both `agreedToPrivacyPolicy: true` and `agreedToTermsOfService: true`. Missing, `null` or `false` values are all refused, and no account is created. When both are true, the time of agreement is stored in `users.privacy_policy_accepted_at` and `users.terms_of_service_accepted_at` (migration `014-add-policy-consent-to-users`). Accounts created before this change have `null` in both columns. These records show that the user agreed to the terms and saw this policy. They are **not** a lawful basis or consent for processing: account processing still relies on Contract, as listed above.

## 4. Content visibility

Recipes marked public or published, and their associated recipe information and photos, may be viewable by anyone, including people who are not signed in. The guest recipe view currently returns recipe tile information, including title, description, the recipe author's public identifier, a photo, and reaction counts.

Only publish material you are comfortable sharing publicly. The current backend provides authenticated users with access to their own profile image; this draft does not promise that profile images or other account details are displayed publicly.

The source repository is not open source and is being kept inaccessible to the public until marking is complete. This does not automatically make recipe content or account profiles private; the application separately controls what signed-in and signed-out users can access.

## 5. Images and metadata

The application accepts JPEG, PNG, and WebP image data and limits an individual multipart upload to 5 MB. It checks image signatures; this does not guarantee that an image is harmless or remove information embedded in it.

Hidden metadata (such as GPS coordinates or device details) is removed from optional profile pictures upon upload. **A story is in progress to ensure metadata is stripped from all uploaded recipe photos. Until that work is verified, do not assume the backend strips EXIF or other embedded metadata from recipe photos.** Remove metadata yourself before uploading an image that will be displayed publicly.

## 6. Sharing and service providers

Information may be accessible to authorised members of the student project team who operate or maintain the service. The application and database are hosted locally on a virtual machine at a team member's home.

We use **Cloudflare** as a sub-processor to route traffic, run security checks, and mitigate DDoS attacks. Cloudflare may temporarily process and retain IP addresses for a short period for these security purposes. Further details can be found in [Cloudflare's Privacy Policy](https://www.cloudflare.com/privacypolicy/).

The project does not sell personal information or use it for targeted advertising. Any additional analytics, tracking, error-monitoring, or third-party integrations will be listed here before they are enabled.

## 7. Login tokens, cookies, and analytics

The backend uses stateless authentication with signed bearer tokens. Its configured token lifetime defaults to one hour. The backend configuration reviewed for this draft does not establish a traditional server-side login session or show a login cookie.

The frontend is maintained outside this repository, so its JWT storage, browser storage, cookies, analytics, advertising, and other tracking behaviour must be verified against the deployed frontend before publication.

## 8. How long information is kept

The project keeps information only while it is needed to operate and assess the student project. **All locally stored user accounts, personal data, and the live deployment—including stored profiles, profile photos, recipes, recipe photos, comments, and reactions—will be permanently deleted by 14 February 2027** (16:00 on 15 January 2027 + 30 days).

Transient security logs processed by Cloudflare are subject to Cloudflare's short-term retention schedules.

## 9. Your choices and data protection rights

You can ask the project team to provide a copy of your personal information, correct inaccurate information, or delete information, and you may have rights to restrict or object to certain processing or to request data portability. These rights depend on the circumstances and applicable law.

The current backend does not provide a self-service account-deletion endpoint. To make a request before the scheduled wipe, contact **404.recipe.not.found@spudsstuff.uk** and include enough information for the team to locate your account. Do not send your password.

You may also complain to the UK Information Commissioner's Office (ICO): [ico.org.uk](https://ico.org.uk/). If the university is the controller or is involved in the project, its privacy contact may also be able to advise you.

## 10. Keeping information secure

The project uses access controls and BCrypt password hashing in the backend. No internet service can be guaranteed completely secure. The deployed service is publicly presented over HTTPS, with traffic routed through Cloudflare.

## 11. Children

Users must meet the minimum age required by applicable law for the jurisdiction in which they use the service.

## 12. Changes to this policy

If the service or its data practices change, the project team will update this policy and show the revised date. Significant changes should be brought to users' attention before they take effect.