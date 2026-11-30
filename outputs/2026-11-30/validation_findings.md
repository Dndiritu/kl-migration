# Kestrel Logistics - Customer Export V2
## Validation Findings Report

**Date:** 30 November 2026
**Input:** customer_export_v2.xml
**Total jobs checked:** 20
**Total issues:** 11
**Validation status:** Completed

## Findings

| Issue | Job | Details |
|---|---|---|
| Missing owner | KL_EDI_LOAD_03 | Job has no owner |
| Missing command | KL_EDI_VALIDATE_04 | Command job has no command |
| Missing target | KL_EDI_PUBLISH_05 | File transfer job has no target |
| Missing dependency | KL_STK_RECONCILE_02 | References KL_STK_SNAPSHOT_00 |
| Invalid name | kl stk export 04 | Violates job naming convention |
| Undefined machine | KL_BILL_NOTIFY_03 | References undeclared machine klx-app09 |
| Undefined chain | KL_BILL_ARCHIVE_04 | References undeclared chain KL_BILLING_ARCHIVE |
| Duplicate name | KL_NOTIFY_05 | Job name occurs twice |
| Invalid schedule | KL_CERT_WATCH | Invalid days: mon-fry |
| Invalid schedule | KL_LOG_TRIM | Invalid time: 25:30 |
| Dependency cycle | KL_SUP_LOAD_01 | KL_SUP_PUBLISH_03 -> KL_SUP_CHECK_02 -> KL_SUP_LOAD_01 -> KL_SUP_PUBLISH_03 |

## Dependency Cycle

The following jobs form a circular dependency:

1. KL_SUP_LOAD_01
2. KL_SUP_PUBLISH_03
3. KL_SUP_CHECK_02

## Summary

The validator successfully processed all 20 jobs and identified 11 data-quality issues.

All 11 pre-run predictions were confirmed.

No source XML corrections or automated fixes were applied during this validation.
