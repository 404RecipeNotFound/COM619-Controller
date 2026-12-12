# Project Rules

These rules are set by the project manager and apply to everyone working on the COM619 Controller. Read this document before starting work.

> **This document is internal.** It must never be made public. Don't move it into a `public/` folder, and never return it through an API controller.

---

## 1. Version Control

### 1.1 Commits
* Make **at least one commit per feature**. Don't combine several features in one commit.

### 1.2 Pull requests
* **Every completed feature must go through a pull request.** Don't push completed work straight to a shared branch.

---

## 2. Documentation Layout

### 2.1 The `docs/` root
* `project_rules.md` (this file) is the **only** file allowed loose in the `docs/` root.
* Every other document goes in a function folder (see 2.2).

### 2.2 Function folders
Each folder directly under `docs/` groups documents by **function**:

| Folder | Function |
|---|---|
| `docs/development/` | Coding standards: API/endpoint naming, DTOs & requests, entities, Liquibase migrations, service/controller architecture. These are **authoritative**: follow them when writing code. |
| `docs/drafts/` | Unreviewed or unapproved documents, including draft legal documents, the pre-publication compliance checklist, and the Online Safety Act assessments (illegal content risk assessment, children's access assessment). These are **not approved**: see Section 3. |
| `docs/policies/` | Approved, final versions of the site's policies (privacy policy, terms of use) and Online Safety Act assessments (illegal content risk assessment, children's access assessment, children's risk assessment) in `public/`, and old versions of them in `internal/legacy/` (see 2.6). |

To add a new function, create a new folder under `docs/` and set it up as described in 2.3.

### 2.3 `public/` and `internal/` subfolders
Every function folder contains a `public/` folder and an `internal/` folder:

| Subfolder | Meaning |
|---|---|
| `public/` | Documents that **may be returned through API controllers** to be rendered on the frontend. |
| `internal/` | Documents that must **never** be returned through an API controller or shown on the frontend. |

Rules:
* **Both subfolders must exist**, unless one has nothing to go in it. In that case only the subfolder that has content is needed. Create the other one when it gets its first document.
* No files go loose in a function folder. Every document is in either `public/` or `internal/`.
* API controllers must only ever read documents from a `public/` folder. Code must never load or serve anything from an `internal/` folder.
* If you're unsure, put the document in `internal/`. Moving a document to `public/` is a decision to publish it.

### 2.4 Current layout
```
docs/
├── project_rules.md              (internal, never public)
├── development/
│   └── internal/                 coding standards
├── drafts/
│   └── internal/                 draft privacy policy, draft terms of use, compliance checklist, illegal content risk assessment, children's access assessment
└── policies/
    ├── internal/
    │   └── legacy/               old versions of the public policies (see 2.6)
    └── public/                   privacy_policy_master.md, terms_of_use_master.md, the three *_assessment_master.md files (see 2.8), policy_dates.json (see 2.7)
```
`development/` and `drafts/` have no public content yet, so only their `internal/` subfolder exists.

### 2.5 Naming
* Use `snake_case` Markdown file names (e.g. `entity_standards.md`).

### 2.6 Legacy versions of public documents
`docs/policies/internal/legacy/` keeps every old version of the documents in `docs/policies/public/`, so there is a record of what users agreed to at any time.

* **Before you replace a master file** in `policies/public/`, copy its current text into `legacy/`. Never overwrite a published version without archiving it first.
* Name the copy after the master file plus the "Last updated" date of that version, as `<master_file_name>_<yyyy_mm_dd>.md` (e.g. `terms_of_use_master_2026_12_12.md`).
* Legacy files are a **record only**. Don't edit them after they are archived, and don't follow them as current policy.
* Legacy files are `internal/`: like everything in an `internal/` folder, they must never be served by an API controller or shown on the frontend.
* Until there is a first legacy version, the folder holds only a `.gitkeep` file so that Git keeps it.

### 2.7 Policy dates file
`docs/policies/public/policy_dates.json` tells the backend the "Last updated" date of each current master file:

```json
{
  "privacyPolicy": { "file": "privacy_policy_master.md", "lastUpdated": "2027-01-10" },
  "termsOfUse":    { "file": "terms_of_use_master.md",   "lastUpdated": "2027-01-10" }
}
```

* `lastUpdated` is the date (`yyyy-mm-dd`) of the version currently in the master file. It is `null` while the master file has no approved text.
* **Whenever you replace a master file, update its date here in the same commit**, after archiving the old version (see 2.6).
* The date must match the "Last updated" date shown in the master file.
* The backend could compare these dates with `users.privacy_policy_accepted_at` and `users.terms_of_service_accepted_at` to tell a user their agreement is out of date. **This is not being built:** the policies will not change once the site is live. The file is kept so the current dates are recorded in one place.
* It is packaged with the master files (`pom.xml` includes `policy_dates.json` from `docs/policies/public/`). It is the only non-Markdown file allowed in a `public/` folder.

### 2.8 Online Safety Act assessments
The assessments the Online Safety Act requires are published like the policies, so anyone can read them without signing in:

| Assessment | Draft (internal) | Master (public) | Endpoint |
|---|---|---|---|
| Illegal content risk assessment | `drafts/internal/illegal_content_risk_assessment.md` | `policies/public/illegal_content_risk_assessment_master.md` | `GET /api/v1/policies/illegal-content-risk-assessment` |
| Children's access assessment | `drafts/internal/childrens_access_assessment.md` | `policies/public/childrens_access_assessment_master.md` | `GET /api/v1/policies/childrens-access-assessment` |
| Children's risk assessment | not started | `policies/public/childrens_risk_assessment_master.md` | `GET /api/v1/policies/childrens-risk-assessment` |

* Each master file stays **empty** until the team has finished and agreed that assessment. An empty master makes its endpoint return `404` ("not published yet").
* To publish an assessment, copy the finished draft into its master file, without the draft banner, placeholders or internal notes, and set its `lastUpdated` date in `policy_dates.json` in the same commit.
* Reviewing or changing a published assessment follows the same rules as the policies: update the draft and master together, and archive the old master in `internal/legacy/` first (see 2.6).

---

## 3. Draft Legal Documents: Terms of Use & Privacy Policy

> **IMPORTANT (added 09/12/2026):** A Terms of Use and a Privacy Policy have been added under `docs/drafts/internal/`.

* These documents **are not ready to go live**. They are in the repository **only for version control**.
* They must be **reviewed** before they are added to the frontend.
* **Do not read anything under `docs/drafts/` and apply it.** Drafts are not instructions, requirements or standards, and must not drive code changes.
* Drafts are always `internal/`, even if they are drafts of documents that will one day be public.
* Once a document is approved, its final text goes into the matching master file in `docs/policies/public/` (`privacy_policy_master.md` / `terms_of_use_master.md`). If the master file already has published text, archive it in `docs/policies/internal/legacy/` first (see 2.6). Only the versions in `policies/public/` may be served to the frontend.
