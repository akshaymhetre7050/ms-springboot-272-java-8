## Migration Run: java8-java21-springboot3-phase1

### What changed
- Applied approved assisted batch of 48 files with namespace migration (`javax.* -> jakarta.*`) in non-manual paths.
- Kept manual/security-sensitive files out of automated transformation per safety routing.
- Added Jakarta API dependencies in `pom.xml` to support migrated imports.

### Validation outcome
- Build: FAIL
- Tests: FAIL

### Current blockers
- Mixed `javax`/`jakarta` type boundaries in persistence and servlet code paths.
- Manual Spring Security redesign still pending (`WebSecurityConfigurerAdapter` removal path).

### Recommended next PR after this
1. Manual security configuration migration.
2. Full dependency corridor alignment for Spring Boot 3.x and Spring Security 6.x.
3. Re-validation and focused remediation on remaining compile errors.
