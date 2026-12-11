# Terms of Use

**Last Updated:** [Insert Date]  
**Project Name:** [Insert App/Site Name]  
**Contact:** [Insert Student/Project Email]

Welcome to **[Insert App/Site Name]**. By creating an account, accessing, or using this website, you agree to be bound by these Terms of Use. If you do not agree to these terms, please do not use the platform.

---

## 1. About This Platform (Student Project)
This website is a **non-commercial university student project** created for educational and coursework purposes. It is not officially endorsed by, or affiliated with, **[Insert University Name]**.

Because this is a student project, the platform is provided on an "as-is" and "as-available" basis. We do not guarantee uninterrupted access, and the site or its data may be modified, reset, or taken offline after the coursework period ends.

---

## 2. Eligibility & Account Responsibilities
* You must agree to these Terms of Use and to our Privacy Policy to create an account. Registration cannot be completed without agreeing to both.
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

---

## 4. Copyright & User-Submitted Content
### Your Ownership & Warranty
By uploading recipes, text, photos, or other content ("User Content") to **[Insert App/Site Name]**, you confirm and warrant that:
* You are the original creator and owner of the User Content, **or** you have obtained all necessary rights and permissions from the copyright owner to upload and share it.
* Your User Content does not infringe the copyright, trademark, or other intellectual property rights of any third party (for example, do not copy-paste recipes or photos directly from cookbooks or other websites without permission).

### License Granted to Us
You retain full ownership of your User Content. However, by uploading it, you grant **[Insert App/Site Name]** a **non-exclusive, royalty-free, worldwide, revocable license** to host, store, display, reproduce, and format your User Content solely for the purpose of operating, displaying, and demonstrating the platform.

This license ends when you delete your User Content or your account (except where content has been cached or archived for coursework/backup purposes for a limited time).

---

## 5. Food Safety & Allergen Disclaimer
All recipes on this platform are **user-submitted and are not independently verified** for accuracy, nutritional value, or safety.
* **Allergens:** Users are solely responsible for checking all ingredients for potential allergens or dietary restrictions before preparing or consuming any recipe.
* **Safe Preparation:** Users are responsible for following safe food handling, hygiene, and cooking practices.
* **[Insert App/Site Name]** accepts no liability for any illness, allergic reaction, injury, or outcome resulting from the use of recipes found on this site.

---

## 6. Limitation of Liability
To the fullest extent permitted by law, **[Insert App/Site Name]** and its student creators shall not be liable for any indirect, incidental, or consequential damages arising from your use of the platform or reliance on any user-submitted content.

---

## 7. Changes to These Terms
We may update these Terms of Use from time to time. Continued use of the platform after changes are posted constitutes acceptance of the updated terms.

---

# Team Action Items & Compliance Notes (Remove Before Publishing)

Below are key areas your team should review and decide on, particularly regarding the **UK Online Safety Act 2023** and university coursework requirements:

### 1. Online Safety Act 2023 (UK) Considerations
* **User-to-User Service Scope:** Because your site allows users to upload content (recipes, photos, profiles) that other users can view, it technically falls under the definition of a "user-to-user service."
* **Reporting Mechanism:** Consider adding a simple **"Report" button** on recipes/profiles (even if it just sends an email or logs a flag in the database for your team to review). Having a clear way for users to report illegal or harmful content is a core expectation under the Act.
* **Content Moderation / Takedown:** Decide who on the team is responsible for reviewing flagged content and how quickly it will be removed.
* **Illegal Content Risk Assessment:** Even for a small student project, briefly document in your project notes what risks exist (e.g., someone uploading an explicit photo instead of a food photo) and how you mitigate them (e.g., file type/size limits, reporting button, admin delete capability).

### 2. University & Institution Requirements
* **Endorsement Wording:** Check with your module leader or university guidelines to confirm whether they require specific disclaimer wording stating the project is not endorsed by the university.
* **Data Retention After Grading:** Decide what happens to user accounts and uploaded recipes once the module is graded (e.g., "All data will be permanently deleted on [Date]" or "The site will remain live until [Date]"). Mention this in both your Privacy Policy and Terms of Use.

### 3. Technical & UI Alignment
* **Sign-Up Agreement:**
  * [x] **Backend enforced (11 December 2026):** `POST /api/v1/auth/signup` returns `400 Bad Request` and creates no account unless both `agreedToTermsOfService` and `agreedToPrivacyPolicy` are `true`. The time of agreement is stored in `users.terms_of_service_accepted_at` and `users.privacy_policy_accepted_at` (migration `014-add-policy-consent-to-users`).
  * [ ] **Frontend:** the registration form needs two **separate, unchecked** checkboxes, matching the Privacy Policy draft's guidance to keep Terms agreement separate:  
    `I agree to the [Terms of Use]` → `agreedToTermsOfService`  
    `I have read the [Privacy Policy]` → `agreedToPrivacyPolicy`  
    Block submission until both are checked, and show the server's 400 message if either is missing.
  * [ ] **Existing accounts:** accounts created before 11 December 2026 have no agreement record. Decide whether to ask them to agree at their next sign-in.
  * [ ] **Changes to these terms:** section 7 says continued use counts as acceptance. Now that agreement is recorded at sign-up, decide whether significant changes should instead require users to agree again, and whether to store which version each user agreed to.
* **Placeholders to Fill In:** Search this document for `[Insert ...]` and replace all placeholders before publishing.