# Kestrel Logistics — Customer Export V2
## Validation Findings and Evidence Report

**Date:** 30 November 2026  
**Input:** `data/input/customer_export_v2.xml`  
**Total jobs checked:** 20  
**Total issues:** 11

**Command executed:**
```powershell
java -cp ".\out;.\lib\gson-2.15.0.jar" Validator data\input\customer_export_v2.xml outputs\2026-11-30\validation_report_task1_v2.csv
```

## Findings and evidence

| Issue type | Job name | Command run | Output line proving issue | Fix or customer question |
|---|---|---|---|---|
| Missing owner | `KL_EDI_LOAD_03` | Validator command above | `MISSING_OWNER,KL_EDI_LOAD_03,Job has no owner` | Ask the customer which owner should be assigned. |
| Missing command | `KL_EDI_VALIDATE_04` | Validator command above | `TYPE_SPECIFIC_PROBLEM,KL_EDI_VALIDATE_04,Command job has no command` | Ask for the intended command or whether this job should use another job type. |
| Missing target | `KL_EDI_PUBLISH_05` | Validator command above | `TYPE_SPECIFIC_PROBLEM,KL_EDI_PUBLISH_05,File transfer job has no target` | Ask for the intended destination path. |
| Missing dependency | `KL_STK_RECONCILE_02` | Validator command above | `MISSING_DEPENDENCY,KL_STK_RECONCILE_02,References nonexistent job: KL_STK_SNAPSHOT_00` | Ask whether `KL_STK_SNAPSHOT_00` should be included or whether the dependency name is incorrect. |
| Invalid job name | `kl stk export 04` | Validator command above | `BADLY_FORMATTED_NAME,kl stk export 04,Job name must contain uppercase letters, digits and underscores, starting with a letter` | Ask the customer to confirm the intended name in the required naming convention. |
| Undefined machine | `KL_BILL_NOTIFY_03` | Validator command above | `UNDEFINED_MACHINE,KL_BILL_NOTIFY_03,Machine is missing or not declared: klx-app09` | Ask whether `klx-app09` should be added to the machine definitions or replaced with an existing machine. |
| Undefined chain | `KL_BILL_ARCHIVE_04` | Validator command above | `UNDEFINED_CHAIN,KL_BILL_ARCHIVE_04,Chain is not declared: KL_BILLING_ARCHIVE` | Ask whether the chain should be declared or whether the job references the wrong chain. |
| Duplicate name | `KL_NOTIFY_05` | Validator command above | `DUPLICATE_NAME,KL_NOTIFY_05,Job name occurs 2 times` | Ask whether the two definitions represent separate jobs or whether one is an accidental duplicate. |
| Invalid schedule days | `KL_CERT_WATCH` | Validator command above | `INVALID_SCHEDULE,KL_CERT_WATCH,Invalid schedule days: mon-fry` | Ask the customer to confirm the intended schedule days. |
| Invalid schedule time | `KL_LOG_TRIM` | Validator command above | `INVALID_SCHEDULE,KL_LOG_TRIM,Invalid 24-hour time: 25:30` | Ask the customer to confirm the intended execution time. |
| Dependency cycle | `KL_SUP_LOAD_01` | Validator command above | `DEPENDENCY_CYCLE,KL_SUP_LOAD_01,Circular dependency detected: KL_SUP_PUBLISH_03 -> KL_SUP_CHECK_02 -> KL_SUP_LOAD_01 -> KL_SUP_PUBLISH_03` | Ask the customer to confirm the intended execution order and which dependency should be changed. |

## Summary

The validator processed all 20 jobs and identified 11 issues. The findings matched the 11 pre-run predictions recorded before the validation report was generated.

The original XML was not modified. No automatic corrections were applied.

The evidence lines above are copied from `validation_report_task1_v2.csv`.
