# Customer Export V2 - Pre-run Predictions
Date: 30 November 2026

Expected issues:
1. Missing owner - KL_EDI_LOAD_03
2. Empty command - KL_EDI_VALIDATE_04
3. Missing target - KL_EDI_PUBLISH_05
4. Missing dependency - KL_STK_RECONCILE_02
5. Invalid job name - kl stk export 04
6. Undefined machine - KL_BILL_NOTIFY_03
7. Undefined chain - KL_BILL_ARCHIVE_04
8. Duplicate job name - KL_NOTIFY_05
9. Invalid schedule - KL_CERT_WATCH
10. Invalid schedule - KL_LOG_TRIM
11. Circular dependency - supplier standalone jobs

These are pre-run predictions and have not yet been confirmed.

## Confirmed rules from source-code inspection

- CMD jobs require a non-blank command.
- FT jobs require both a non-blank source and target.
- Schedule days must match the VALID_DAYS list in Schedule.java.
- Schedule time must be valid 24-hour HH:MM.
- These findings are predictions until Validator is executed.

