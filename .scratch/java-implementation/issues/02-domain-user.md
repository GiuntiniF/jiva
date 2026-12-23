# 02 — Domain Model: User

Status: done
Blocked by: 01

Package `jiva.domainmodel.user`. Ogni entità ha l'`id` implicito e
`reconstitute(...)` (ADR-0010).

## Checklist

- [x] `User` (astratta)
- [x] `PT`
- [x] `Athlete`: `getAge`, `isProfileComplete`; `birthDate`, `height` e
      `weight` facoltativi fino ad A-01
- [x] `PTAssignment`: `isActive(today)`
- [x] `PasswordResetToken`
