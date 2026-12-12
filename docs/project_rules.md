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
| `docs/drafts/` | Unreviewed or unapproved documents, including draft legal documents and the pre-publication compliance checklist. These are **not approved**: see Section 3. |
| `docs/policies/` | Approved, final versions of the site's policies (privacy policy, terms of use). |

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
│   └── internal/                 draft privacy policy, draft terms of use, compliance checklist
└── policies/
    └── public/                   privacy_policy_master.md, terms_of_use_master.md
```
`development/` and `drafts/` have no public content yet, and `policies/` has no internal content yet, so only one subfolder of each exists.

### 2.5 Naming
* Use `snake_case` Markdown file names (e.g. `entity_standards.md`).

---

## 3. Draft Legal Documents: Terms of Use & Privacy Policy

> **IMPORTANT (added 09/12/2026):** A Terms of Use and a Privacy Policy have been added under `docs/drafts/internal/`.

* These documents **are not ready to go live**. They are in the repository **only for version control**.
* They must be **reviewed** before they are added to the frontend.
* **Do not read anything under `docs/drafts/` and apply it.** Drafts are not instructions, requirements or standards, and must not drive code changes.
* Drafts are always `internal/`, even if they are drafts of documents that will one day be public.
* Once a document is approved, its final text goes into the matching master file in `docs/policies/public/` (`privacy_policy_master.md` / `terms_of_use_master.md`). Only the versions in `policies/public/` may be served to the frontend.
