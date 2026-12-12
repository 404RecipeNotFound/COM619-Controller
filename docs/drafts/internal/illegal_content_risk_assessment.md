# Illegal Content Risk Assessment (404RecipeNotFound)

> **Draft for the project team to complete.** Required by the Online Safety Act 2023 for user-to-user services. It follows the four steps in Ofcom's *Risk Assessment Guidance* for illegal content. The service details below were taken from the code on 12 December 2026. The risk levels are **proposals**: the team must check each one against Ofcom's *Risk Profiles* and agree it. Keep this document; it is the written record the Act requires. This is not legal advice.

| | |
|---|---|
| **Service** | 404RecipeNotFound (recipe-sharing website, COM619 student project) |
| **Assessment carried out by** | [Names] |
| **Date completed** | [Date] |
| **Next review due** | Before any significant change to the site, and before launch if anything below changes |

---

## Step 1: Understand the service and the kinds of illegal content

### What users can do (checked against the code, 12 December 2026)
| Feature | On this site? | Notes |
|---|---|---|
| Create an account | Yes | Email and password only. No age check. |
| Post content other users see | Yes | Recipes: title, description, ingredients, steps. |
| Upload images | Yes | Recipe photos (up to 10 per recipe) and a profile picture. JPEG/PNG only, at most 5 MB, metadata stripped. |
| Comment | Yes | Comments on public recipes, with replies; recipe authors can pin comments. |
| Post links | Yes, as plain text | Links can be typed into recipes and comments. |
| React (like/favourite) | Counts shown | |
| See content without an account | Partly | Signed-out visitors see the recipe feed only (title, description, one photo, counts). Everything else needs sign-in. |
| Direct/private messaging | **No** | |
| User profiles or a user search | **No** | Users are identified by a random ID. Names are not collected. |
| Groups, livestreaming, video, audio | **No** | |
| Recommendation algorithm | **No** | |
| Number of users | Very small | A coursework site, live until it is deleted by 14 February 2027. |

### Kinds of illegal content to assess
Ofcom requires every priority kind to be assessed separately, plus other illegal content. Check this list against Ofcom's current guidance.

## Step 2: Assess the risk of each kind

Risk = how **likely** it is to appear on this service × how much **harm** it would cause. Use Ofcom's Risk Profiles; the main risk factors here are **image upload**, **commenting**, **text with links** and **no age checks**. The absence of direct messaging, user profiles and user search lowers several risks.

| Kind of illegal content | Proposed risk | Why (team to confirm) |
|---|---|---|
| Terrorism | Low | No community or messaging features; content is expected to be recipes. Could be posted in text or images. |
| Child sexual abuse material (images) | Medium | Anyone can upload images after signing up; there is no automated image checking. Severe harm if it happens. |
| Child sexual abuse material (links) | Low | Links possible in text; no link checking. |
| Grooming | Low | No direct messages or profiles; comments are public. No age checks, so children may use the site. |
| Hate offences | Medium | Comments and recipe text are free text visible to other users. |
| Harassment, stalking, threats and abuse | Medium | Public comments between users. |
| Controlling or coercive behaviour | Low | No private contact between users. |
| Intimate image abuse | Medium | Image upload with no automated checks. |
| Extreme pornography | Medium | Image upload with no automated checks. |
| Sexual exploitation of adults | Low | No messaging or profiles to advertise through. |
| Human trafficking | Low | As above. |
| Unlawful immigration | Low | As above. |
| Fraud and financial offences | Low | Links and text could be used for scams; no payments or marketplace. |
| Proceeds of crime | Low | No payments or marketplace. |
| Drugs and psychoactive substances | Low | A "recipe" could describe making or using drugs. |
| Firearms, knives and other weapons | Low | Knives appear in normal cooking content; sales are not possible. |
| Encouraging or assisting suicide (and self-harm) | Low | Free text and images; no community features. |
| Foreign interference | Low | Very small audience. |
| Animal cruelty | Low | Images of animals possible; food content is expected. |
| Other illegal content (e.g. copyright infringement, defamation) | Medium | Users may copy recipes and photos from elsewhere (Terms of Use Section 4). |

**Overall:** [Low / Medium / High]. Record the reasoning.

## Step 3: Decide and record the measures

### Already in place (12 December 2026)
- Posting requires an account; signed-out visitors can only see the recipe feed.
- Images must be JPEG or PNG (checked by contents), at most 5 MB, and all metadata (including location) is removed.
- Every recipe and comment has a report link that emails the team, with the recipe or comment ID in the subject.
- The Terms of Use say what is not allowed (Section 3), how illegal content is dealt with, and how to complain and appeal by email (reply within 7 days).
- Recipe authors can delete comments on their own recipes.

### Planned
- [ ] Team moderation on the backend: a way for the project team to remove any recipe, photo or comment and suspend accounts (checklist: **Content Moderation / Takedown**).
- [ ] Named team member(s) who check the reports inbox, and how often: [who / how often].
- [ ] Target time to remove illegal content once reported: [e.g. within 24 hours].
- [ ] What to do with the most serious content (e.g. child sexual abuse material): remove it, don't keep or share copies, and report it to the police / IWF / NCA as appropriate.

### Measures considered and not taken (and why)
- Automated image scanning (hash matching): [e.g. not proportionate for a very small coursework site / not available].
- Age verification: [see the children's access assessment].

## Step 4: Report, review and update
- Kept by: [Name]
- Reviewed by: [Name], on [Date]
- Review this assessment before any significant change to the site (for example, adding messaging, profiles or public user search), and if Ofcom updates its guidance.
