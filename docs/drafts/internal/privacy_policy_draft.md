# Privacy Policy

> **Draft — do not publish until all items in the publication checklist are completed and the policy has been reviewed by the project supervisor or the university's privacy contact.** This draft describes the expected recipe-sharing system based on the backend currently in this repository. It is not legal advice.

**Last updated:** 12 December 2026

## 1. Who operates this service?

This service is a non-commercial university student project named **404RecipeNotFound**, developed for the **COM619** module.

The project team operates the system for the duration of the module and is responsible for the information stored on it. **Although this is a university project, the university does not control the information on this site and is not given access to it.** Only the project team has access to the stored data (see Section 6). This policy does not state or imply that the university endorses or operates the service.

For privacy questions, data deletion requests, or reports about content, contact: **404.recipe.not.found@spudsstuff.uk**. To report content that breaks the Terms of Use, include the recipe ID from the recipe's web address, as explained in the Terms of Use (Section 3, "Reporting content").

### Who is responsible for your information

The four members of the project team listed below are jointly responsible for your personal information: under data protection law they are its joint "controllers". They decide how the information on this site is used, and they are the only people with access to it.

| Name | Contact email |
|---|---|
| [Team member 1 name] | [Team member 1 email address] |
| [Team member 2 name] | [Team member 2 email address] |
| [Team member 3 name] | [Team member 3 email address] |
| [Team member 4 name] | [Team member 4 email address] |

Please send privacy questions and requests to the shared address, **404.recipe.not.found@spudsstuff.uk**, so the whole team sees them. You can also contact any of the people above directly.

## 2. Information we handle

Depending on how you use the service, it may handle:

- **Account information:** email address, optional first name, optional surname, a randomly generated account identifier, and account creation time. (Real names are optional to minimise personal data collected.)
- **Sign-up agreement records:** when you sign up, you tick a single box to agree to the Terms of Use and confirm you have read this Privacy Policy. We record the date and time you ticked it, as a record that you agreed when you created your account.
- **Authentication information:** a password hash. The application uses BCrypt password hashing; it does not store your password in readable form.
- **Profile image:** the optional image you choose to upload as your profile picture.
- **Recipe content:** recipe titles and descriptions, ingredients and quantities, instructions, preparation and cooking details, and recipe photos.
- **User interactions:** comments and reactions such as likes, bookmarks, or ratings, where those features are used.
- **Technical, security, and diagnostic information:** IP addresses are transmitted in HTTP request headers for security checks and DDoS mitigation (via Cloudflare), though we do not store IP addresses locally on our servers. The backend is also configured to export operational application metrics to a Graphite service. These are counts and timings (for example, how many requests the server handled and how long they took), not information about individual users.
- **Information in communications:** details you choose to include when contacting the project team.

Do not include sensitive personal information (such as medical dietary requirements or allergies) in recipes, comments, images, or other content.

### What you have to provide

To create an account, you must give an email address and a password, and tick the box agreeing to the Terms of Use and confirming you have read this Privacy Policy. These are needed to set up and run your account under our agreement with you (the Terms of Use). If you don't provide them, you can't create an account, although you can still see the recipe feed without one.

Everything else is optional: your name, a profile picture, recipes, photos, comments and reactions. You can use your account without giving any of them.

You don't have to type anything in to see the recipe feed, but, as with any website, your browser sends your IP address when it loads the pages (see Section 6).

## 3. How we use information and lawful bases

Under the UK GDPR, we rely on the following lawful bases for processing your information:

- **Account (registration, login, authentication):** **Contract** — Art. 6(1)(b), as it is necessary to provide the account service you requested.
- **Profile (optional identity & avatar):** **Contract** — Art. 6(1)(b), provided at your discretion to personalise your profile.
- **Recipe (creating, editing, publishing):** **Contract** — Art. 6(1)(b), as it is necessary to deliver the core user-generated content feature.
- **Reactions (likes, bookmarks, ratings):** **Legitimate Interests** — Art. 6(1)(f), supporting standard community engagement within users' reasonable expectations.
- **Comments (posting, displaying, moderating):** **Legitimate Interests** — Art. 6(1)(f), enabling discussion and moderation of spam or abuse.
- **Website fonts (Google Fonts):** **Legitimate Interests** — Art. 6(1)(f), to display the website's text consistently. Your browser sends your IP address and browser information to Google when it loads the fonts.
- **Security Processing (DDoS mitigation, security checks):** **Legitimate Interests** — Art. 6(1)(f) and **Recognised Legitimate Interest** — Art. 6(1)(ea), necessary to protect the service from unauthorised access, DDoS attacks, and abuse.
- **Support & Communications:** Responding to privacy, support, or content reports.

*(Note: These lawful bases should be verified by the university's privacy contact before publication.)*

> **Internal note (implemented 11 December 2026):** the sign-up endpoint (`POST /api/v1/auth/signup`) refuses registration with `400 Bad Request` unless the request has both `agreedToPrivacyPolicy: true` and `agreedToTermsOfService: true`. Missing, `null` or `false` values are all refused, and no account is created. When both are true, the time of agreement is stored in `users.privacy_policy_accepted_at` and `users.terms_of_service_accepted_at` (migration `014-add-policy-consent-to-users`). Accounts created before this change have `null` in both columns.
>
> **Frontend (implemented 12 December 2026):** the sign-up form links to this policy and the Terms of Use, and cannot be submitted until its agreement checkbox is ticked. It then sends both flags as `true`. It is one combined checkbox by design (decided 12 December 2026), so both times are recorded together. These records show that the user agreed to the terms and saw this policy. They are **not** a lawful basis or consent for processing: account processing still relies on Contract, as listed above.

## 4. Content visibility

Recipes that are public and published appear in a recipe feed that **anyone can see, including people who are not signed in**. For each recipe the feed shows its title, description, one photo, its like and favourite counts, and the author's public identifier (a random identifier, not their email address or name). To open the full recipe, read or write comments, or like a recipe, you need to sign in: the website takes you to the sign-in page and back to the recipe afterwards.

> **Internal note (12 December 2026):** account and recipe records are only ever exposed by uuid. Sign up and `GET /api/v1/auth/me` return `UserDetailDto`, without the internal `users.id`, the password hash or the picture bytes, and the frontend never reads or sends numeric database ids.

> **Internal note (checked 12 December 2026):** `SecurityConfig` lets signed-out visitors use `GET /api/v1/guest/**` (currently only `/guest/tiles`), the policy documents, sign-up, sign-in, the CSRF token and the health check; everything else needs sign-in (`GuestEndpointsTest`). The full recipe (`GET /api/v1/recipe/{uuid}`), its comments and profile pictures need sign-in by design, and the frontend's recipe page (`guest.recipe`, `requiresAuth`) sends signed-out visitors to sign in. Remove this note before publication.

Recipes you keep private, and drafts, are only visible to you.

If you sign in, other signed-in users can see:
- **Your profile picture**, if you upload one. Anyone signed in can view it using your public identifier, for example next to your recipes or comments.
- **Your name next to your comments**, if you have given one. Comments show the author's public identifier and their first name and surname where provided; otherwise they show a generic name. The website does not currently ask for names, so comments normally show the generic name.
- Your public recipes and comments.

Your email address is never shown to other users.

Only publish material you are comfortable sharing publicly.

The source repository is not open source and is being kept inaccessible to the public until marking is complete. This does not automatically make recipe content or account profiles private; the application separately controls what signed-in and signed-out users can access.

## 5. Images and metadata

The application accepts JPEG and PNG images only, and limits an individual upload to 5 MB. Profile pictures may be at most 4096 pixels wide or tall, and a recipe can have at most 10 photos. It checks the image's contents; this does not guarantee that an image is harmless.

Every uploaded image, including profile pictures and recipe photos, is copied into a new image file before it is stored. Only the picture itself is kept: hidden metadata such as GPS location, the date and time a photo was taken, and camera or device details is removed. If a phone recorded which way up a photo should be shown, the photo is turned the right way up before that information is removed.

## 6. Sharing and service providers

Only the members of the student project team who operate and maintain the service have access to the stored data. The application and database are hosted locally on a virtual machine at a team member's home.

The university is not given access to the stored data. The lecturer who marks the project will sign up and use the website in the same way as any other user, with no extra privileges: they can only see what any other signed-in user can see.

We use **Cloudflare** as a sub-processor to route traffic, run security checks, and mitigate DDoS attacks. Cloudflare may temporarily process and retain IP addresses for a short period for these security purposes. Further details can be found in [Cloudflare's Privacy Policy](https://www.cloudflare.com/privacypolicy/).

The website loads its fonts from **Google Fonts** (`fonts.googleapis.com` and `fonts.gstatic.com`). When a page loads, your browser requests the fonts from Google, which receives your IP address and browser information. Further details can be found in [Google's Privacy Policy](https://policies.google.com/privacy).

### Transfers outside the UK

Cloudflare and Google are based in the United States and run their services around the world, so the information they receive may be processed outside the UK, including in the United States. For Google, that is your IP address and browser information when the fonts load. Cloudflare routes all traffic to and from the website, so everything sent between your browser and the website passes through its network.

Both companies are certified under the UK Extension to the EU–US Data Privacy Framework (the "UK–US data bridge"). The UK government recognises this as giving adequate protection to personal information sent to certified US companies.

> **Internal note (added 12 December 2026):** before launch, check on the Data Privacy Framework list (dataprivacyframework.gov) that Cloudflare, Inc. and Google LLC are both still active participants **with the UK Extension**. If either is not, replace the paragraph above with the safeguard that company relies on instead (usually the UK International Data Transfer Addendum in its data processing terms). Remove this note before publication.

The project does not sell personal information or use it for targeted advertising. Any additional analytics, tracking, error-monitoring, or third-party integrations will be listed here before they are enabled.

## 7. Login tokens, cookies, and analytics

The backend uses stateless authentication with signed bearer tokens. Its configured token lifetime defaults to one hour. There is no login cookie.

The website stores the following in your browser:

- **Login token (session storage):** after you sign in, your login token and its expiry time are kept in your browser's session storage. It is removed when you sign out, when it expires, or when you close the tab.
- **Security cookie (`JSESSIONID`):** set by the backend when the website changes data, so it can check that requests come from this website (CSRF protection). It does not identify you and is removed when you close your browser.
- **Theme (local storage):** whether you chose light or dark mode, so the choice is remembered on your next visit. It contains no personal information.

The website does not use analytics, advertising, or other tracking cookies or scripts. The fonts are loaded from Google Fonts (see Section 6).

> **Internal note (12 December 2026):** reviewed against the frontend source (`src/api/core/token-store.ts`, `src/composables/use-theme.ts`, `src/components/comments/comment-section.vue`, `src/assets/main.css`). Recheck against the live deployment before publication.

## 8. How long information is kept

The project keeps information only while it is needed to operate and assess the student project. **All locally stored user accounts, personal data, and the live deployment—including stored profiles, profile photos, recipes, recipe photos, comments, and reactions—will be permanently deleted by 14 February 2027** (16:00 on 15 January 2027 + 30 days).

Transient security logs processed by Cloudflare are subject to Cloudflare's short-term retention schedules.

The application's own log files record when the application starts and when some pages of the service are used. They do not record your email address, IP address or the content you post. They are kept on the same server and deleted with everything else by 14 February 2027.

> **Internal note (checked 12 December 2026):** `log4j2.xml` writes `org.example.com619` messages to `logs/404-recipe-not-found.log`, rolling at 10 MB and keeping 5 compressed old files. The only messages are "Application Started", "/login hit" and "/me hit". No access log is enabled. Recheck if logging is added.

## 9. Your choices and data protection rights

You can ask the project team to provide a copy of your personal information, correct inaccurate information, or delete information, and you may have rights to restrict or object to certain processing or to request data portability. These rights depend on the circumstances and applicable law.

The current backend does not provide a self-service account-deletion endpoint. To make a request before the scheduled wipe, email **404.recipe.not.found@spudsstuff.uk** **from the email address registered to your account**. This is how we confirm the request comes from you: we will not act on requests about an account sent from any other address. Do not send your password.

We will respond within **7 days** of receiving your request (including weekends).

You may also complain to the UK Information Commissioner's Office (ICO): [ico.org.uk](https://ico.org.uk/). The university does not control or have access to the information on this site, so please send requests about your data to the project team.

## 10. Keeping information secure

The project uses access controls and BCrypt password hashing in the backend. Almost every part of the service requires you to be signed in, and changes are protected against cross-site request forgery. Passwords and keys used by the server are kept encrypted or outside the source code. No internet service can be guaranteed completely secure. The deployed service is publicly presented over HTTPS, with traffic routed through Cloudflare.

## 11. Children

Users must meet the minimum age required by applicable law for the jurisdiction in which they use the service.

## 12. Changes to this policy

If the service or its data practices change, the project team will update this policy and change the "Last updated" date at the top of this page.

If we make a significant change, you will be asked to confirm that you have read the updated policy the next time you sign in. You will not be able to keep using your account until you do. If you do not want to continue under the updated policy, you can ask us to delete your account by contacting **404.recipe.not.found@spudsstuff.uk**.

> **Internal note (decided 12 December 2026):** asking users to confirm again will not be built, because this policy will not change once the site is live. The backend records the time of the original confirmation at sign-up (`users.privacy_policy_accepted_at`), and the current master's date is in `docs/policies/public/policy_dates.json`, so the check could be added later by comparing the two. Remove this note before publication.
