# Browser authentication guide

This guide describes the JWT login flow provided by the API and how the webpage can call it. The current deployment assumption is that the page and API share one browser origin, for example `https://recipes.example.edu` with API routes proxied to the Spring application.

## What happens behind the scenes

1. A browser obtains a CSRF token before sending a state-changing request.
2. Signup validates the distinct username, email, and password fields, hashes the password with BCrypt, and stores the user in PostgreSQL. Signup does not sign the user in automatically.
3. Login verifies the supplied username and password against the stored BCrypt hash; the email address is not used as the login username.
4. On successful login, the API signs a short-lived JWT and returns it in a `Set-Cookie` header. The browser stores and sends the cookie automatically; JavaScript cannot read it because it is `HttpOnly`.
5. On protected API requests, Spring Security reads the cookie, verifies the JWT signature and expiry, and loads the user from the database. No server-side login session is created.
6. Spring Security checks the CSRF token on state-changing requests. This is still needed because browsers attach cookies automatically.

The JWT lifetime defaults to 15 minutes. There is no refresh token, password-reset flow, or server-side revocation in this version. Once a token expires, the user must log in again. `POST /recipe/logout` expires the browser cookie; it does not revoke a copied token, which remains valid until expiry. Rotating the signing key also invalidates all outstanding tokens.

## Frontend flow

### 1. Get a CSRF token

Call this once before the page's first POST/PUT/PATCH/DELETE request (including signup and login):

```js
const csrfResponse = await fetch("/recipe/csrf", {
  credentials: "same-origin",
});

if (!csrfResponse.ok) {
  throw new Error(`Could not get CSRF token (${csrfResponse.status})`);
}

const { token: csrfToken } = await csrfResponse.json();
```

The response also sets an `XSRF-TOKEN` cookie. That cookie is intentionally readable by browser code; pass the matching response token in the `X-XSRF-TOKEN` header on each state-changing request. The JWT cookie is separate and remains inaccessible to JavaScript.

### 2. Sign up

Send JSON to `POST /recipe/signup`:

```js
const response = await fetch("/recipe/signup", {
  method: "POST",
  credentials: "same-origin",
  headers: {
    "Content-Type": "application/json",
    "X-XSRF-TOKEN": csrfToken,
  },
  body: JSON.stringify({
    username: "alice",
    emailAddress: "alice@example.com",
    password: "StrongPass1",
  }),
});
```

Current password validation requires 8–25 characters, including an uppercase letter, a lowercase letter, and a number. The API returns:

| Status | Meaning |
|---|---|
| `200` | Account created; proceed to login |
| `400` | Invalid or incomplete username, email, or password |
| `409` | Username or email is already registered |

### 3. Log in

Send JSON to `POST /recipe/login`, with the same CSRF header:

```js
const response = await fetch("/recipe/login", {
  method: "POST",
  credentials: "same-origin",
  headers: {
    "Content-Type": "application/json",
    "X-XSRF-TOKEN": csrfToken,
  },
  body: JSON.stringify({
    username: "alice",
    password: "StrongPass1",
  }),
});

if (response.status === 204) {
  // The browser has stored the HttpOnly AUTH_TOKEN cookie.
} else if (response.status === 401) {
  // Show a generic incorrect-username-or-password message.
}
```

The successful response has no token body. Missing or blank username/password fields return `400`; invalid credentials return `401`. Do not expect or try to read a JWT from JavaScript, and do not copy it into local storage or session storage. The browser handles the `AUTH_TOKEN` cookie.

### 4. Check whether a user is signed in

Call `GET /recipe/me` during page initialization or when the UI needs to re-check authentication:

```js
const response = await fetch("/recipe/me", {
  credentials: "same-origin",
});

if (response.status === 200) {
  const { username, email } = await response.json();
  // Render the signed-in state.
} else if (response.status === 401) {
  // No valid login; render the signed-out state or ask the user to log in.
}
```

The success response is `{ "username": "alice", "email": "alice@example.com" }`. A protected request with a missing or invalid/expired JWT returns `401`. A `403` on a POST usually means the CSRF header was missing or did not match the CSRF cookie; obtain a fresh token from `GET /recipe/csrf` and retry only if appropriate.

## Endpoint access

| Endpoint                      | Access                 | Notes                                         |
|-------------------------------|------------------------|-----------------------------------------------|
| `GET /recipe/csrf`            | Public                 | Returns a CSRF token and sets the CSRF cookie |
| `POST /recipe/signup`         | Public + CSRF required | Creates an account; does not log in           |
| `POST /recipe/login`          | Public + CSRF required | Sets the HttpOnly JWT cookie on success       |
| `POST /recipe/logout`         | Public + CSRF required | Expires the HttpOnly JWT cookie                |
| `GET /recipe/me`              | Authenticated          | Returns the current username and email        |
| Other `/recipe/**` API routes | Authenticated          | Send the browser-managed cookie               |
| `GET /recipe/up`              | Public                 | Existing status endpoint                      |
| `GET /actuator/health`        | Public                 | Health check                                  |

Static webpage files are not authentication-gated. Keep new protected API endpoints under `/recipe/**`; endpoints outside that path are public unless security rules are deliberately changed. Actuator endpoints other than health are not public and are not part of the browser JWT API.

## Cookie and deployment details

The JWT cookie is named `AUTH_TOKEN`, has `HttpOnly`, `SameSite=Lax`, path `/`, and a 15-minute default maximum age. In production, serve the site over HTTPS and set `APP_JWT_COOKIE_SECURE=true`; otherwise browsers will not send the secure cookie over plain HTTP. For local HTTP development, set `APP_JWT_COOKIE_SECURE=false` only in the local environment.

Set `APP_JWT_SECRET` to a Base64-encoded random key containing at least 32 bytes. One way to generate it is:

```sh
openssl rand -base64 32
```

On the Rocky Linux VM, put that command's output in the Compose `.env` file next to `compose.yml`:

```dotenv
APP_JWT_SECRET=paste-the-command-output-here
```

Keep the `.env` file private and out of Git. Compose now stops immediately with a setup message if `APP_JWT_SECRET` is unset; the app also fails at startup if its value is invalid Base64 or decodes to fewer than 32 bytes. `APP_JWT_EXPIRATION_MINUTES` is optional and defaults to `15`.

The examples use relative URLs and `credentials: "same-origin"` for a same-origin frontend/API deployment. The API does not currently configure cross-origin credentialed CORS. If the frontend is hosted on another origin, the teams must first agree on CORS allowlists, credential forwarding, CSRF behavior, and cookie `SameSite` settings; do not simply switch to `credentials: "include"` without that configuration.

## Recipe and profile data API

The recipe schema is in the PostgreSQL `recipe` schema. Public catalog reads (`GET /recipe/ingredients`, `/preference-types`, `/preference-types/{id}/values`, `/reactions`, and `/recipes`) do not require authentication. Public recipes are visible to everyone; a signed-in author can also see their own private recipes. All state-changing POST, PUT, and DELETE requests require a CSRF header. Authentication and ownership requirements vary by route: recipe authors manage their recipes and steps/photos/ingredient links; users manage their own profiles, preferences, and reactions; comment authors can edit their own comments, while recipe authors can also delete comments. Preference and reaction catalog writes require `ROLE_ADMIN`. Profile and preference routes are scoped to the signed-in user and never accept a client-supplied profile ID.

Every table has an auto-increment integer primary key and a unique UUID. `users.password` is migrated to `users.password_hash`. `profile_preferences.id` remains the primary key and `(profile_id, preference_type_id)` is unique; the supplied definition listed both an ID primary key and the pair as a primary key, which PostgreSQL cannot represent as two primary keys.

The signup form intentionally remains username, email, and password. To support those accounts, `users.profile_id` is nullable until the user completes profile setup using `POST /recipe/me/profile` with `{ "firstName": "...", "surname": "..." }`. Profile creation links that profile to the authenticated user. Recipe creation, comments, reactions, and preferences require the user to have completed this step. Existing accounts also need to complete profile setup. This is the one intentional difference from a schema where every user must have a profile immediately at signup.

Example frontend use:

```ts
import { getIngredients, getRecipes, addRecipe, addIngredient } from "@/auth/api";

const ingredients = await getIngredients();
const visibleRecipes = await getRecipes();

// POST helpers obtain a CSRF token and send X-XSRF-TOKEN automatically.
const ingredient = await addIngredient({ name: "Chickpeas" });
const recipe = await addRecipe({
  title: "Chickpea salad",
  description: "A quick lunch.",
  isPublic: true,
});
```

`addRecipe` requires a profile first; `addIngredient` requires only login. Recipe creation accepts `title`, optional `description`, `timeToCook`, `preparationTime`, and `isPublic`. Recipe-step and photo order values must be positive integers. Photos are sent as Base64 in `imageData` and are limited to 5 MB. List responses use database-style snake_case field names. Duplicate keys, foreign-key violations, and other database integrity conflicts return HTTP `409`. Recipe deletion removes its associated ingredient links, steps, photos, comments, and reactions in one transaction.

The frontend client also exports `getRecipe`, `getRecipeIngredients`, `addRecipeIngredient`, `deleteRecipeIngredient`, `getRecipeSteps`, `addRecipeStep`, `updateRecipeStep`, `deleteRecipeStep`, `getRecipePhotos`, `addRecipePhoto`, `updateRecipePhoto`, `deleteRecipePhoto`, `getRecipeComments`, `addRecipeComment`, `updateRecipeComment`, `deleteRecipeComment`, `getRecipeReactions`, `addRecipeReaction`, `updateRecipeReaction`, `deleteRecipeReaction`, `getMyProfile`, `createMyProfile`, `updateMyProfile`, `deleteMyProfile`, `getMyPreferences`, `addMyPreference`, `updateMyPreference`, and `deleteMyPreference`, along with update/delete helpers for ingredients, recipes, and catalog records. Creating or maintaining preference types, preference values, and reaction catalog entries requires `ROLE_ADMIN`. The current account service only grants `ROLE_USER`, so those reference catalogs should be managed through Liquibase/database seed data until admin-role management is implemented.

## Existing development accounts

Signup now stores BCrypt password hashes; existing development accounts created by the old plaintext-password implementation will not authenticate. Development data is considered disposable for this initial rollout, so reset those accounts and register again. Before deploying to a database with valuable user data, take a backup and plan a migration or password-reset process rather than allowing plaintext-password fallback.
