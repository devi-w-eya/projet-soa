# Auth service and JWT contract (Person A)

OpenAPI spec: `contracts/openapi/auth.yaml` (Swagger UI: `/swagger-ui.html` on the Auth service).

## Endpoints (all under the Gateway at :8080)

| Method + path | Auth | Body | Response |
|---|---|---|---|
| POST /api/v1/auth/register | public | `{email, password (min 8), fullName}` | 201 `{userId, email, role:"CUSTOMER"}` |
| POST /api/v1/auth/login | public | `{email, password}` | 200 `{token, expiresIn:86400}` |
| GET /api/v1/auth/me | JWT | - | 200 `{userId, email, role}` |

Roles: `CUSTOMER` (self-registration) and `ADMIN` (seeded from ADMIN_EMAIL / ADMIN_PASSWORD,
never created through the API). Passwords are BCrypt hashes.

## The token

- Algorithm: **HS256**, signed with the `JWT_SECRET` environment variable (min 32 chars,
  identical in Auth, Gateway, Catalogue, Order and Payment, otherwise validation fails silently).
- Claims: `sub` = userId (UUID string), `role` = `CUSTOMER` | `ADMIN`, `iat`, `exp` (iat + 86400 s).
- No refresh token: log in again after 24 h.
- Sent as `Authorization: Bearer <token>`.

## What the Gateway does

- Public: `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `GET /api/v1/catalogue/**`,
  `/actuator/health`. Everything else needs a valid token, otherwise 401 `UNAUTHORIZED`.
- On success it forwards `X-User-Id` and `X-User-Role` to the service. Headers with these names
  sent by a client are deleted first, so they cannot be forged.
- Services should still validate the JWT themselves (defense in depth); the headers are a convenience.

## Validating a token in your service (jjwt 0.12)

```java
SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
Claims claims = Jwts.parser().verifyWith(key).build()
        .parseSignedClaims(token).getPayload();   // throws JwtException if invalid or expired
String userId = claims.getSubject();
String role = claims.get("role", String.class);
```

## Error shape (all REST services)

`{"error": "...", "message": "...", "code": "..."}`
Auth codes: VALIDATION_ERROR (400), INVALID_CREDENTIALS (401), UNAUTHORIZED (401),
FORBIDDEN (403), EMAIL_ALREADY_EXISTS (409).