# UK GDPR Compliance & Justification Document

**Project:** University Coursework Recipe Website  
**Status:** Pre-Deployment / Active Prototype

## 1. Purpose & Necessity of Internet Exposure

Under the UK GDPR, the "household exemption" does not apply to university coursework deployed to the public internet. To satisfy the Information Commissioner's Office (ICO) **necessity test**, public exposure is strictly limited to what is required to meet the assessment criteria:

* **Assessment Requirement:** Providing a live, accessible web application for module markers and authorised peer testers, which cannot be achieved on a local-only machine.
* **Limiting Discoverability:** The site is configured to discourage search engine indexing so it is not surfaced to the general public.
* **Synthetic Data:** Where possible, the live deployment is populated with dummy accounts and sample recipes for grading rather than real user data.

## 2. Lawful Bases by Processing Purpose

In accordance with ICO guidance, lawful bases have been determined and documented prior to data collection. Consent is avoided for core functionality so users are not locked out if consent is withdrawn, and no Special Category Data (Article 9)—such as medical dietary requirements or allergies—is collected on user profiles.

| Processing Purpose | What We Store | Lawful Basis (UK GDPR) | Justification |
| :--- | :--- | :--- | :--- |
| **Account** *(registration, login, auth)* | Email address, securely protected password, account creation date | **Contract** — Art. 6(1)(b) | Necessary to provide the account service requested by the user. |
| **Profile** *(optional identity & avatar)* | Optional first name, optional surname, optional profile picture | **Contract** — Art. 6(1)(b) | Provided at the user's discretion to personalise their profile. |
| **Recipe** *(creating, editing, publishing)* | Recipe content linked to the user's account | **Contract** — Art. 6(1)(b) | Necessary to deliver the core user-generated content feature. |
| **Reaction** *(likes, bookmarks, ratings)* | Reaction records linked to the user's account | **Legitimate Interests** — Art. 6(1)(f) | Standard community engagement within users' reasonable expectations. |
| **Comment** *(posting, displaying, moderating)* | Comment text linked to the user's account | **Legitimate Interests** — Art. 6(1)(f) | Enables discussion and allows moderation of spam or abuse. |
| **Security Processing** *(access logs, rate limiting)* | IP addresses and request activity | **Legitimate Interests** — Art. 6(1)(f) *(and **Recognised Legitimate Interest** — Art. 6(1)(ea) for crime/attack prevention)* | Necessary to protect the service from unauthorised access, brute-force attacks, and abuse. |

## 3. Data Minimisation & Privacy Safeguards

* **Optional Real Names:** Users are not required to provide their first name or surname to register or use the platform, minimising the personal data collected.
* **Credential Protection:** Passwords are never stored in readable text; they are protected using industry-standard one-way cryptographic hashing.
* **Location & Device Metadata:** When a user uploads an optional profile picture, hidden metadata (such as GPS coordinates or device details) is removed so unintended personal data is not retained.

## 4. Retention & Decommissioning

* **Retention Period:** All user accounts, personal data, access logs, and the live deployment will be permanently deleted by **14th February 2027** (16:00 on 15th January 2027 + 30 days).
* **User Rights:** Users can request immediate deletion or export of their data at any time by contacting the project team.