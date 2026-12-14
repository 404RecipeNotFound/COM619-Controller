# Illegal Content Risk Assessment

> **Internal note (draft, 12 December 2026):** This is the working copy. The published version is `docs/policies/public/illegal_content_risk_assessment_master.md`, which is this file without the internal notes (Project Rules 2.8). The assessment was written by Claude from the code and from Ofcom's published approach to illegal content risk assessments (Risk Assessment Guidance and Risk Profiles), as understood at the time of writing. It was not checked line by line against Ofcom's current documents. The team should read it, and change anything it disagrees with, in both files. This is not legal advice.

**Service:** 404RecipeNotFound, a recipe-sharing website built as a university student project (COM619)  
**Provider:** the 404RecipeNotFound project team (see the Privacy Policy, Section 1)  
**Date of assessment:** 12 December 2026  
**Contact:** 404.recipe.not.found@spudsstuff.uk

The Online Safety Act 2023 requires every user-to-user service to assess the risk of illegal content appearing on it, and to keep a written record. This document is that record. It follows Ofcom's four steps: understand the kinds of illegal content to assess, assess the risk of each, decide and put in place measures, and report, review and update.

---

## Step 1: The service and the kinds of illegal content

### What users can do
| Feature | On this service? | Notes |
|---|---|---|
| Create an account | Yes | An email address and a password. No age checks. |
| Post content that other users see | Yes | Recipes: title, description, ingredients and method. |
| Upload images | Yes | Recipe photos (up to 10 per recipe) and a profile picture. JPEG or PNG only, at most 5 MB each. All metadata, including location, is removed before storage. |
| Comment | Yes | Public comments on recipes, with replies. Recipe authors can pin and delete comments on their own recipes. |
| Post links | Yes, as plain text | Links can be typed into recipes and comments. |
| React | Yes | Likes and favourites; only counts are shown. |
| View content without an account | Partly | Signed-out visitors see the recipe feed only: title, description, one photo and counts. Everything else needs an account. |
| Private or direct messaging | **No** | |
| User profiles, user search or following | **No** | Users are identified by a random ID. Names are optional and shown only on comments. |
| Groups, livestreaming, video or audio | **No** | |
| Recommendation algorithm | **No** | The feed is not personalised. |
| Payments or a marketplace | **No** | |

### Size and audience
The service is very small. It exists for coursework marking and is shared with markers and invited testers; it is not advertised and asks search engines not to index it. It will be shut down, and its data deleted, by 14 February 2027.

### Kinds of illegal content assessed
Every kind of priority illegal content in Ofcom's Risk Profiles, and other illegal content, in Step 2. Child sexual exploitation and abuse is assessed in three parts (abuse images, links to abuse material, and grooming).

---

## Step 2: Risk of each kind of illegal content

Each risk level (Negligible, Low, Medium or High) combines how **likely** the content is to appear on this service with how much **harm** it would cause. The main risk factors on this service are **image upload**, **public comments**, **links in text** and **no age checks**. Having no private messaging, no user profiles, no user search, no recommendation algorithm and a very small audience lowers most risks.

| Kind of illegal content | Risk | Reasons |
|---|---|---|
| Terrorism | Low | No groups, messaging or channels to recruit or spread material through. Text or images could still be posted. |
| Child sexual exploitation and abuse: abuse images | Medium | Anyone with an account can upload images, and there is no automated image checking. Harm would be very severe. |
| Child sexual exploitation and abuse: links to abuse material | Low | Links can be typed but are not clickable previews; no link checking. |
| Child sexual exploitation and abuse: grooming | Low | No private messages, profiles or user search, so adults cannot easily find or contact children privately. Comments are public. |
| Hate offences | Medium | Recipes and comments are free text that other users see. |
| Harassment, stalking, threats and abuse | Medium | Users can reply to each other in public comments. No private contact or profiles to target. |
| Controlling or coercive behaviour | Low | No private contact between users. |
| Intimate image abuse | Medium | Images can be uploaded with no automated checks. |
| Extreme pornography | Medium | Images can be uploaded with no automated checks. |
| Sexual exploitation of adults | Low | No messaging or profiles to advertise or arrange through. |
| Human trafficking | Low | As above. |
| Unlawful immigration | Low | As above. |
| Fraud and financial offences | Low | Scam text or links could be posted, but there are no payments, marketplace or private messages. |
| Proceeds of crime | Negligible | No payments or marketplace. |
| Drugs and psychoactive substances | Low | A "recipe" could describe making drugs or offer them for sale, but nothing can be sold through the site. |
| Firearms, knives and other weapons | Low | Knives appear in normal cooking content; nothing can be sold through the site. |
| Encouraging or assisting suicide | Low | Free text and images, but no community features or recommendation. |
| Foreign interference | Negligible | Very small, closed audience; no political or news content. |
| Animal cruelty | Low | Images of animals are possible; food preparation is expected and lawful. |
| Other illegal content (for example copyright infringement, defamation, encouraging serious self-harm, cyberflashing, threatening or false communications) | Medium | Users may copy recipes and photos from elsewhere, and comments are free text. |

**Overall:** the service is **low risk** for most kinds of illegal content, and **medium risk** for image-based harms (child sexual abuse images, intimate image abuse and extreme pornography) and for hate and harassment in comments and recipe text. No kind of illegal content is assessed as high risk.

> **Internal note:** Ofcom's codes recommend automated hash matching for child sexual abuse images on services at **high** risk of that harm (and on large or file-sharing services). This service is assessed as medium, so hash matching is listed under "considered and not taken" below. If the team rates image-based abuse as high, that changes.

---

## Step 3: Measures

### In place
- **Accounts:** posting, commenting and uploading all need an account; signed-out visitors can only see the recipe feed.
- **Image checks:** images must be real JPEG or PNG files (checked by their contents), at most 5 MB, and all metadata, including location, is removed.
- **Reporting:** every recipe and every comment has a report link that emails the team, with the recipe or comment ID in the subject line. Anyone can also report by emailing 404.recipe.not.found@spudsstuff.uk.
- **Terms of Use:** say what is not allowed (Section 3), how illegal content is dealt with, and how to complain or appeal (reply within 7 days).
- **Recipe authors** can delete comments on their own recipes.
- **No features that raise risk:** no private messaging, user profiles, user search, recommendation algorithm or livestreaming.

### Being put in place before launch
- **Takedown:** the team will be able to remove any recipe, photo or comment, and suspend accounts, through moderation features on the backend. Until those exist, the team removes content directly in the database.
- **Accountable person:** [Team member name] is responsible for the service's online safety duties, including this assessment.
- **Checking reports:** a member of the project team checks the reports inbox at least once a day while the service is live.
- **Removal time:** content the team judges to be illegal is removed within 24 hours of the report being read, and the account that posted it is reviewed for suspension.
- **The most serious content:** child sexual abuse material is removed at once, no copies are kept or shared, and it is reported to the Internet Watch Foundation and the police (or the National Crime Agency).

> **Internal note:** "Daily" and "24 hours" are suggested commitments; change them in both files if the team cannot keep them. The accountable person's name must be filled in before launch.

### Considered and not taken
- **Automated hash matching or image scanning:** not proportionate for a very small, short-lived service assessed as medium (not high) risk of image-based abuse. Reports and manual takedown cover this risk.
- **Keyword filtering of text:** not proportionate at this size; reports and manual takedown cover this risk.
- **Age verification:** see the Children's Access Assessment and Children's Risk Assessment.

---

## Step 4: Review
- This assessment will be reviewed before any significant change to the service (for example, adding private messaging, profiles, user search or video), if Ofcom changes its guidance, or if reports show a risk is higher than assessed.
- It is kept by the project team and published at `GET /api/v1/policies/illegal-content-risk-assessment`.
