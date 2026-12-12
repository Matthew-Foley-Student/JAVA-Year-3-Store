# Known Issues and Project Risks

## Database and Application Findings

1. Earlier product price restoration attempts through
   the application were unsuccessful. SQL cleanup
   restored the original value. Cause remains unconfirmed.

2. JavaDoc generation completed successfully but
   reported 100 warnings.

3. Username uniqueness should be enforced at the
   database level after compatibility review.

4. OpenAPI example identifiers should be synchronized
   with the verified database records.

5. Responsive frontend layout issues were observed,
   including horizontal overflow and overlapping content.

6. Placeholder content was observed on the storefront.

## Integration Risks

The tested backend commit was cc20b28 from the
backend-milestone7 branch.

Final integration with the team's submission branch
requires confirmation.

## Schema Documentation Risks

The individual DDL table names match the live schema.
Detailed column and constraint equivalence has not
been fully established.

The ERD and Workbench model are retained from earlier
milestones and require detailed alignment review.

## Security Considerations

- Require HTTPS for production HTTP Basic authentication.
- Avoid committing database passwords.
- Use least-privilege database service accounts.
- Review uniqueness constraints and indexes.

## Review Status

Formal peer review acknowledgment remains pending.

The listed issues do not invalidate the eight successful
database regression tests, but should be considered
before final team submission.
