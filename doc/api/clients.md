# Clients API

Accounts of the clients. Pilots and flight staff cannot log in.

The logged-in client is kept in an HTTP session (`JSESSIONID` cookie, HttpOnly, `SameSite=Lax`).
Restarting the backend ends every session.

| Route                      | Body                         | Success                  |
|----------------------------|------------------------------|--------------------------|
| `POST /api/clients`        | Sign-up form, see below      | `201`, client, logged in |
| `POST /api/clients/login`  | `{"email", "password"}`      | `200`, client            |
| `POST /api/clients/logout` | none                         | `204`                    |
| `GET /api/clients/me`      | none                         | `200`, client            |

A client is returned as:

```json
{ "id": 1, "email": "ana@example.com", "firstNames": "Ana", "lastNames": "Gómez" }
```

## Sign-up

```json
{
  "documentNumber": "CC-1",
  "firstNames": "Ana",
  "lastNames": "Gómez",
  "birthDate": "1990-05-17",
  "email": "ana@example.com",
  "password": "s3cret-password"
}
```

- Every field is required. Document number and names hold 45 characters at most, the email 254.
- The client must be at least 18 years old.
- The password has 8 characters minimum and 72 bytes maximum (BCrypt limit). It is stored hashed.
- The email is unique and stored in lower case.
- A document number already in `Persona` (a pilot, for instance) gets an account only if the names match
  and that person has none yet.

## Errors

```json
{ "code": "UNDERAGE", "field": "birthDate" }
```

`field` is `null` when the error is not tied to one input. Only the first error is reported.
The frontend translates `code` with the `errors.<CODE>` keys of its locale file.

| Status | Codes |
|--------|-------|
| `400`  | `REQUIRED_FIELD`, `FIELD_TOO_LONG`, `INVALID_EMAIL`, `INVALID_BIRTH_DATE`, `UNDERAGE`, `PASSWORD_TOO_SHORT`, `PASSWORD_TOO_LONG`, `INVALID_REQUEST` (unreadable JSON or date) |
| `401`  | `INVALID_CREDENTIALS` (unknown email or wrong password), `NOT_AUTHENTICATED` |
| `409`  | `EMAIL_ALREADY_USED`, `DOCUMENT_ALREADY_USED` |
