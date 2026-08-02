# Homologation checklist

Candidate commit/tag: ____________________  Date: __________  Owner: __________

- [ ] Backend CI passed, including PostgreSQL startup and Flyway validation.
- [ ] Mobile CI passed: analyze, tests, coverage and release web build.
- [ ] Homologation stack was built from the candidate commit without local edits.
- [ ] Web and API health checks passed through the public proxy.
- [ ] Registration, login, refresh and logout passed.
- [ ] Profile update and retrieval passed.
- [ ] Finance account, transaction and summaries passed.
- [ ] Driver vehicle, platform, ride, fuel and maintenance flows passed.
- [ ] Driver-to-Finance automatic entries passed without duplication.
- [ ] Logs contain no credentials, JWTs, personal data or unexpected stack traces.
- [ ] Backup was created and its restore procedure verified.
- [ ] Rollback to the previous candidate was rehearsed without deleting volumes.
- [ ] No critical/high defect remains open.

Decision: [ ] approved  [ ] rejected

Evidence links/paths:

____________________________________________________________
