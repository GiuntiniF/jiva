# 02 — Domain Model: User

Status: ready-for-agent
Blocked by: 01

Package `jiva.domainmodel.user`. Ogni entità ha l'`id` implicito e
`reconstitute(...)` (ADR-0010).

## Checklist

- [x] `User` (astratta)
- [x] `PT`
- [ ] `Athlete`: `getAge`, `isProfileComplete`; `birthDate`, `height` e
      `weight` facoltativi fino ad A-01
- [ ] `PTAssignment`: `isActive(today)`
- [ ] `PasswordResetToken`
