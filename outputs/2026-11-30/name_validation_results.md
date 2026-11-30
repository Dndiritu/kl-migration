# Job Name Validation – Expected vs Actual

**Date:** 30 November 2026  
**Test class:** `NameCheckTest.java`  
**Method tested:** `Validator.isValidName(String name)`

| Test input | Expected result | Actual result | Status |
|---|---|---|---|
| `kl orders validate 02` | INVALID | INVALID | PASS |
| `KL-SHP-LOAD-04` | INVALID | INVALID | PASS |
| `Kl_Fin_Reconcile_05` | INVALID | INVALID | PASS |
| `KL_CUS_NOTIFY_06!` | INVALID | INVALID | PASS |
| Empty string `""` | INVALID | INVALID | PASS |
| Whitespace `"   "` | INVALID | INVALID | PASS |
| `kl_orders_validate_02` | INVALID | INVALID | PASS |
| `KL_ORDERS_VALIDATE_02` | VALID | VALID | PASS |
| `1KL_ORDERS_02` | INVALID | INVALID | PASS |
| `_KL_ORDERS_02` | INVALID | INVALID | PASS |
| `KL_ORDERS_02` | VALID | VALID | PASS |

## Test summary

- Total test cases: 11
- Passed: 11
- Failed: 0

**Conclusion:** All 11 test cases produced the expected result. The validator accepts uppercase job names containing letters, digits and underscores, provided the name starts with a letter. It rejects lowercase letters, spaces, hyphens, special characters, blank values and names beginning with digits or underscores.
