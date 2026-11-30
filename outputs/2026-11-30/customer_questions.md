# Kestrel Logistics – Customer Clarification Questions

**Source:** `customer_export_v2.xml`  
**Date:** 30 November 2026

The following questions relate to issues identified during validation of the V2 customer export. Clarification is required before making changes to the migration data.

| No. | Affected job | Issue identified | Question for Kestrel Logistics |
|---:|---|---|---|
| 1 | `KL_EDI_LOAD_03` | Missing owner | Which user or service account should own this job? |
| 2 | `KL_EDI_VALIDATE_04` | Empty command | What command should this job execute, or is it intended to be a different job type? |
| 3 | `KL_EDI_PUBLISH_05` | Missing target | What is the intended destination path for this file-transfer job? |
| 4 | `KL_STK_RECONCILE_02` | Missing dependency | Should `KL_STK_SNAPSHOT_00` be included in the export, or should this job reference a different dependency? |
| 5 | `kl stk export 04` | Invalid job name | What is the intended job name according to your naming convention? |
| 6 | `KL_BILL_NOTIFY_03` | Undefined machine | Should this job run on `klx-app09`, and if so, should that machine be included in the machine declarations? |
| 7 | `KL_BILL_ARCHIVE_04` | Undefined chain | Is `KL_BILLING_ARCHIVE` an intended chain that should be declared, or should this job belong to another existing chain? |
| 8 | `KL_NOTIFY_05` | Duplicate job name | The export contains two definitions of `KL_NOTIFY_05` with identical configurations. Are these intended to represent one job or two separate jobs? |
| 9 | `KL_CERT_WATCH` | Invalid schedule days | The schedule contains `mon-fry`. Which days should this job run? |
| 10 | `KL_LOG_TRIM` | Invalid schedule time | The schedule specifies `25:30`, which is not a valid 24-hour time. What is the intended execution time? |
| 11 | `KL_SUP_LOAD_01`, `KL_SUP_CHECK_02`, `KL_SUP_PUBLISH_03` | Circular dependency | The three jobs depend on one another in a cycle. What is the intended execution order and which dependency should be changed? |

**Important:** No changes have been made to the original `customer_export_v2.xml`. These questions are intended to obtain customer confirmation before correcting the export.

