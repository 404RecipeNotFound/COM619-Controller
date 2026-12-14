# Children's Risk Assessment

> **Internal note (draft, 12 December 2026):** This is the working copy. The published version is `docs/policies/public/childrens_risk_assessment_master.md`, which is this file without the internal notes (Project Rules 2.8). It was written by Claude from the code and from Ofcom's published approach to children's risk assessments; the kinds of content harmful to children follow Ofcom's online safety glossary. It was not checked line by line against Ofcom's Children's Risk Profiles or Children's Risk Assessment Guidance. This is not legal advice.

**Service:** 404RecipeNotFound, a recipe-sharing website built as a university student project (COM619)  
**Provider:** the 404RecipeNotFound project team (see the Privacy Policy, Section 1)  
**Date of assessment:** 12 December 2026  
**Contact:** 404.recipe.not.found@spudsstuff.uk

Our Children's Access Assessment found that the service is likely to be accessed by children. The Online Safety Act 2023 therefore requires us to assess the risk of children meeting content that is harmful to them on the service, and to keep a written record. This document is that record. It follows the same four steps as our Illegal Content Risk Assessment, which covers illegal content (including child sexual exploitation and abuse and grooming) and is published alongside this document.

---

## Step 1: The service and the kinds of harmful content

### How children could meet harmful content here
- **Signed-out visitors**, including children, can see the recipe feed: titles, descriptions and one user-uploaded photo per recipe.
- **Signed-in users**, including children, can see all public recipes, photos and comments, and can post their own.
- **Risk factors:** user-uploaded images (not checked automatically), free-text recipes and comments, public replies between users, links typed as text, and no age checks.
- **Features that lower the risk:** no private messaging, no user profiles, no user search or following, no recommendation algorithm or personalised feed, no livestreaming, video or audio, and a very small, unadvertised audience. Recipes and photos are expected to be about food.

### Kinds of content assessed
- **Primary priority content:** pornographic content; content that encourages, promotes or instructs suicide; self-harm content; eating disorder content.
- **Priority content:** abusive content; content that incites hatred; bullying content; violent content (against people, against animals or fictional creatures, and content giving instructions for violence); dangerous stunts and challenges content; harmful substances content.
- **Non-designated content:** other content that presents a material risk of significant harm to an appreciable number of children.

---

## Step 2: Risk of each kind of harmful content

Each risk level (Negligible, Low, Medium or High) combines how **likely** children are to meet the content here with how much **harm** it would cause them.

| Kind of content | Risk | Reasons |
|---|---|---|
| Pornographic content | Low | Images can be uploaded with no automated checks, and the feed is visible without an account. But the service is about food, the audience is very small, content can be reported from every recipe, and the team removes it. |
| Suicide content | Low | Possible in free text or images, but no community features, recommendation or private contact. |
| Self-harm content | Low | As above. |
| Eating disorder content | Low | The most relevant primary priority harm for a food site (for example, extreme dieting or "pro-ana" recipes). There are no diet communities, no recommendation algorithm and no calorie-tracking features. Reported content is removed. |
| Abusive content and content that incites hatred | Low | Comments are free text and public, but the audience is small and comments can be reported individually. |
| Bullying content | Low | Users can reply to each other in public comments, but there is no private contact, no profiles and no user search to target someone. Recipe authors can delete comments on their recipes. |
| Violent content (people) | Low | Not expected on a recipe site; possible in images or text. |
| Violent content (animals or fictional creatures) | Low | Food preparation involving animals is normal and lawful; gratuitous violence is not expected. |
| Violent content (instructions) | Negligible | No realistic route on a recipe site beyond ordinary misuse. |
| Dangerous stunts and challenges content | Low | Food "challenges" (for example, extreme chilli eating or swallowing dangerous amounts of a substance) could be posted as recipes. No trends, video or recommendation to spread them. |
| Harmful substances content | Low | A "recipe" could describe preparing alcohol, drugs or dangerous substances. Alcohol in ordinary recipes is normal; other content would be removed. |
| Non-designated content (for example, body shaming or food-related misinformation) | Low | Possible in comments; reported content is removed. |

**Overall:** the service is **low risk** for all kinds of content harmful to children. No kind is assessed as medium or high risk, so under Ofcom's definitions it is a low-risk service for children.

> **Internal note:** If the team rates any kind as medium or high (for example, pornographic content, because images are unchecked and the feed is public), more of Ofcom's children's code measures apply. Change both files if so.

---

## Step 3: Measures

### In place
- **Accounts:** posting, commenting and uploading all need an account. Signed-out visitors can only see the recipe feed, not full recipes or comments.
- **Reporting:** every recipe and every comment has a report link that emails the team; anyone can also email 404.recipe.not.found@spudsstuff.uk.
- **Takedown:** the team reviews reports and removes content that is harmful to children, as for illegal content (see the Illegal Content Risk Assessment, Step 3, for how often reports are checked and how quickly content is removed).
- **Complaints and appeals:** set out in the Terms of Use, with a reply within 7 days.
- **Terms of Use:** say that harmful content is not allowed, and explain how children are protected ("Protecting children", Section 3).
- **Privacy by design:** no names are needed, emails are never shown, there are no profiles or private messages, and location metadata is removed from photos, so children cannot be found or contacted privately through the service.
- **No features that raise risk:** no recommendation algorithm, personalised feed, livestreaming, private messaging or user search.

### Considered and not taken
- **Highly effective age assurance:** not proportionate for a low-risk recipe site, and it would mean collecting much more personal data (see the Children's Access Assessment).
- **Hiding the recipe feed from signed-out visitors:** the feed is the service's front page; given the low risk and the measures above, we have kept it public.
- **Automated image or text filtering:** not proportionate at this size; reports and manual takedown cover these risks.

---

## Step 4: Review
- This assessment will be reviewed before any significant change to the service (for example, adding private messaging, profiles, user search, video or recommendations), if Ofcom changes its guidance, or if reports show a risk is higher than assessed.
- It is kept by the project team and published at `GET /api/v1/policies/childrens-risk-assessment`.
