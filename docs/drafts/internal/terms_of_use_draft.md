# Terms of Use

**Last Updated:** 12 December 2026  
**Project Name:** 404RecipeNotFound  
**Contact:** 404.recipe.not.found@spudsstuff.uk

Welcome to **404RecipeNotFound**. By creating an account, accessing, or using this website, you agree to be bound by these Terms of Use. If you do not agree to these terms, please do not use the platform.

---

## 1. About This Platform (Student Project)
This website is a **non-commercial university student project** created for educational and coursework purposes (COM619 module). It is not officially endorsed by, or affiliated with, the university.

The university does not control the information on this site and is not given access to it. Only the project team has access to the stored data. The lecturer who marks the project will sign up and use the site in the same way as any other user, with no extra privileges. See the Privacy Policy for details.

Because this is a student project, the platform is provided on an "as-is" and "as-available" basis. We do not guarantee uninterrupted access, and the site or its data may be modified, reset, or taken offline after the coursework period ends. All locally stored user accounts and data will be permanently deleted by **14 February 2027**.

---

## 2. Eligibility & Account Responsibilities
* You must agree to these Terms of Use and to our Privacy Policy to create an account, by ticking the agreement box when you sign up. Registration cannot be completed without it.

> **Internal note (implemented 12 December 2026):** the backend (`POST /api/v1/auth/signup`) refuses registration with `400 Bad Request` unless `agreedToTermsOfService` and `agreedToPrivacyPolicy` are both `true`. It records the time of each agreement (`users.terms_of_service_accepted_at`, `users.privacy_policy_accepted_at`). The frontend sign-up form links to both documents and cannot be submitted until its agreement checkbox is ticked; it is one combined checkbox by design, which records both agreements at the same time. The Terms of Use page shows `docs/policies/public/terms_of_use_master.md`, served by `GET /api/v1/policies/terms-of-use`. Remove this note before publication.

* You must provide accurate information when registering an account.
* You are responsible for keeping your password secure and for all activity that occurs under your account.
* We reserve the right to suspend or delete accounts that violate these Terms of Use.

---

## 3. Acceptable Use & Content Rules
To keep this platform safe and compliant with applicable UK law (including the **Online Safety Act 2023**), you agree **not** to upload, post, or share any content that:
* **Is illegal** or promotes illegal acts under UK law (including terrorism, child sexual exploitation and abuse, fraud, or encouragement of self-harm).
* **Contains hate speech**, discrimination, or incitement to violence or hatred against individuals or groups based on protected characteristics (e.g., race, religion, gender, sexual orientation, disability).
* **Constitutes harassment, bullying, threats, or abuse** directed at other users.
* **Contains explicit, pornographic, or sexually explicit imagery**, or gratuitous violence/gore.
* **Infringes on the intellectual property, privacy, or other rights** of any third party.
* **Contains spam, malware, or phishing links.**

We reserve the right to remove any content that violates these rules without prior notice and to suspend or terminate the responsible account.

### Reporting content
If you see a recipe, photo or comment that breaks these Terms of Use, email **404.recipe.not.found@spudsstuff.uk** with:
* **The recipe ID.** Open the recipe and look at the address in your browser's address bar. It looks like this:

  `/recipes/3f2b8c1e-7a4d-4e9b-9c2a-5d6e7f8a9b0c?section=instructions`

  The recipe ID is the long code of letters, numbers and dashes straight after `/recipes/`, up to the `?`. Copy it, or the whole address, into your email. You don't need the author's details: we can find the author from the recipe ID.
* **What the problem is.** Say which part breaks the rules (the recipe text, a photo, or a comment).

The quickest way to report is to use the report links on the site, which open an email to this address with the details already filled in:
* **A recipe:** the **Report** flag on the recipe page puts the recipe ID in the subject line.
* **A comment:** the **flag** next to the comment puts that comment's ID and the recipe ID in the subject line, so we know exactly which comment you mean. If you email us another way, copy the comment's text and say roughly when it was posted.

### How we deal with illegal content
When we find out about content on the site that is illegal, or that breaks these Terms of Use, a member of the project team reviews it and removes it as quickly as possible. We may also suspend or delete the account that posted it. Where the law requires it, or where someone may be at risk, we will report it to the police or the relevant authority.

### Complaints and appeals
You can complain to us about:
* **Content on the site** that you think is illegal or breaks these Terms of Use (see "Reporting content" above).
* **A decision we made about you:** for example, if we removed your recipe, photo or comment, or suspended or deleted your account, and you think we got it wrong.
* **How we run the site's safety measures:** for example, if you reported something and we didn't deal with it properly.

To complain, email **404.recipe.not.found@spudsstuff.uk** with "Complaint" in the subject line. If the complaint is about your own account or content, send it from the email address registered to your account, so we know it's you. Tell us what the complaint is about (include the recipe ID if there is one) and why you are unhappy.

We will reply within **7 days** of receiving your complaint (including weekends), telling you what we decided and why. If we agree that we removed your content or restricted your account by mistake, we will restore your account, and restore your content where we can or let you post it again.

### Protecting children
This site has no age checks, so children may use it. To protect them:
* Content that is harmful to children is not allowed, even where it would be legal for adults. This includes pornography; content that encourages suicide, self-harm or eating disorders; abuse, hate and bullying; violent content; dangerous stunts and challenges (including dangerous food "challenges"); and content encouraging the use of harmful substances.
* There are no private messages, user profiles or user search, so other users cannot find or contact anyone privately through the site. Email addresses are never shown, and location data is removed from photos.
* Anyone can report content using the report links or by emailing us (see "Reporting content" above). We remove content that is harmful to children in the same way as illegal content.

Our [Illegal Content Risk Assessment](/policies/illegal-content-risk-assessment), [Children's Access Assessment](/policies/childrens-access-assessment) and [Children's Risk Assessment](/policies/childrens-risk-assessment) explain the risks we have identified and what we do about them.

> **Internal note (12 December 2026):** author IDs are not shown in the website (recipe pages are at `/recipes/<recipeId>` and there are no public profile pages); the recipe ID is enough to find the author in the database. Comment IDs are not shown on the page either, but each comment's report flag (frontend `comment-item.vue`, not shown on your own comments) puts the comment's uuid in the email subject. Remove this note before publication.

---

## 4. Copyright & User-Submitted Content
### Your Ownership & Warranty
By uploading recipes, text, photos, or other content ("User Content") to **404RecipeNotFound**, you confirm and warrant that:
* You are the original creator and owner of the User Content, **or** you have obtained all necessary rights and permissions from the copyright owner to upload and share it.
* Your User Content does not infringe the copyright, trademark, or other intellectual property rights of any third party (for example, do not copy-paste recipes or photos directly from cookbooks or other websites without permission).

### License Granted to Us
You retain full ownership of your User Content. However, by uploading it, you grant **404RecipeNotFound** a **non-exclusive, royalty-free, worldwide, revocable license** to host, store, display, reproduce, and format your User Content solely for the purpose of operating, displaying, and demonstrating the platform.

This license ends when you delete your User Content or your account (except where content has been cached or archived for coursework/backup purposes for a limited time prior to the scheduled deletion on **14 February 2027**).

---

## 5. Food Safety & Allergen Disclaimer
All recipes on this platform are **user-submitted and are not independently verified** for accuracy, nutritional value, or safety.
* **Allergens:** Users are solely responsible for checking all ingredients for potential allergens or dietary restrictions before preparing or consuming any recipe.
* **Safe Preparation:** Users are responsible for following safe food handling, hygiene, and cooking practices.
* **404RecipeNotFound** accepts no liability for any illness, allergic reaction, injury, or outcome resulting from the use of recipes found on this site.

---

## 6. Limitation of Liability
To the fullest extent permitted by law, **404RecipeNotFound** and its student creators shall not be liable for any indirect, incidental, or consequential damages arising from your use of the platform or reliance on any user-submitted content.

---

## 7. Changes to These Terms
We may update these Terms of Use from time to time. When we do, we will change the "Last Updated" date at the top of this page.

If we make a significant change, you will be asked to agree to the updated Terms of Use the next time you sign in. You will not be able to keep using your account until you agree. If you do not agree, you can ask us to delete your account by contacting **404.recipe.not.found@spudsstuff.uk**.

> **Internal note (decided 12 December 2026):** asking users to agree again will not be built, because these terms will not change once the site is live. The backend records the time of the original agreement at sign-up (`users.terms_of_service_accepted_at`), and the current master's date is in `docs/policies/public/policy_dates.json`, so the check could be added later by comparing the two. Remove this note before publication.
