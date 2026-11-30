Project Lead Impact Note -- XML-to-JSON Conversion Validation
Project: Kestrel Logistics -- LegacySched to NewPlatform
Evidence: conversion_mismatches_final.csv
Comparison result: 16 reported differences
Purpose: Explain operational impact, remediation priorities, and
customer-testing readiness.
1. Executive summary
The latest XML-to-JSON comparison identified 16 reported
differences: 14 job-level findings and two additional chain records.
The findings span dependencies and conditions, parameters, chain
definitions, owner, job existence, machine assignment, job type, and
schedules.

The 16 rows are comparison findings, not automatically 16 confirmed
conversion defects. Three execution-relevant findings were manually
checked against both the source XML and converted JSON and logged in
Jira:
- KL_ORD_LOAD_04 is present in the source but missing from the
  converted output.
- KL_INV_NOTIFY_06 has a dependency condition changed from failure
  in the source to success in the converted output.
- KL_CUS_VALIDATE_02 is defined as CMD in the source but converted
  as FT/`FILE_TRANSFER`.
The highest immediate risks concern the missing job, dependency
differences, and schedule changes because they may affect workflow
availability, dependency gating, run frequency, or run time. The
job-type difference may cause the target to interpret a command step as
a file-transfer operation.

Recommendation: Do not test workflows affected by confirmed
execution-critical defects until those defects are corrected or formally
dispositioned. Unaffected areas may be considered for controlled testing
only where the scope is clearly isolated, residual risks are documented,
and the Project Lead/customer explicitly approve the approach.
2. Mismatch counts by category
  Difference category                           Rows Affected records
  Dependencies and                                 5 KL_INV_NOTIFY_06,
conditions                                         KL_FIN_CLEANUP_09,
KL_CUS_BACKUP_10,
KL_CUS_IMPORT_13,
KL_PAY_TRANSFORM_03

  Parameters                                       3 KL_EDI_AGGREGATE_11,
KL_EDI_SUMMARY_15,
KL_ARC_RECONCILE_05

  Additional chains                                2 KL_WAREHOUSE_ELT,
KL_PAYROLL

  Owner                                            1 KL_ORD_EXTRACT_01

  Missing job                                      1 KL_ORD_LOAD_04

  Machine                                          1 KL_RPT_EXTRACT_01

  Job type                                         1 KL_CUS_VALIDATE_02

  Schedule days                                    1 KL_REPORTING_WEEKLY

  Schedule time                                    1 KL_SUPPLIER_EDI
Total                                   16 14 job-level rows and
2 chain rows
These are counts of rows in the latest mismatch CSV. They should not be
interpreted as 16 independent root causes or 16 confirmed conversion
defects.
3. Differences with potential execution-control impact: 8 rows
  Record                  Source value                      Converted value                   Potential impact
  KL_ORD_LOAD_04        Job present                       Job missing                       The load step may
not be available
to execute; its
workflow may be
incomplete.

  KL_INV_NOTIFY_06      KL_INV_RECONCILE_05 [failure]   KL_INV_RECONCILE_05 [success]   Notification may
be triggered by
the wrong
upstream outcome.

  KL_FIN_CLEANUP_09     KL_FIN_REPORT_08 [success]      KL_FIN_REPORT_08 [failure]      Cleanup may be
triggered by
failure rather
than successful
completion.

  KL_CUS_BACKUP_10      KL_CUS_CLEANUP_09 [success]     KL_CUS_CLEANUP_09 [failure]     Backup may run
under the wrong
dependency
outcome.

  KL_CUS_IMPORT_13      KL_CUS_EXPORT_12 [success]      Dependency missing                Import may no
longer be gated
by the intended
export
completion.

  KL_PAY_TRANSFORM_03   KL_PAY_VALIDATE_02 [success]    Dependency missing                Transform may no
longer be gated
by successful
validation.

  KL_REPORTING_WEEKLY   sun                             daily                           Workflow may run
daily instead of
only on Sunday.
KL_SUPPLIER_EDI       00:30                           12:30                           Scheduled run
shifts by 12
hours.
These eight rows are direct differences in job availability,
dependencies/conditions, or schedules. They indicate potential execution
impact; the comparison alone does not prove exact NewPlatform runtime
behavior. Confirm the target platform's dependency and scheduling
semantics and test the affected workflows after correction.

The five dependency differences should not be treated as equally severe
by default. Assess each one against its upstream job, downstream
effects, success/failure handling, and the business purpose of the
workflow.
4. Other operationally relevant differences: 6 job-level rows
  Record                  Difference              Potential impact
requiring confirmation
  KL_CUS_VALIDATE_02    CMD → FT            Target may attempt
file-transfer behavior
instead of executing
the source command.

  KL_EDI_AGGREGATE_11   PARTNER_ID=EDI-0042 → May process or route
PARTNER_ID=EDI-0024   data for the wrong
partner.

  KL_EDI_SUMMARY_15     PARTNER_ID=EDI-0042 → May lack a required
missing                 partner parameter or
use a target default.

  KL_ARC_RECONCILE_05   RETENTION_DAYS=30 →   May change retention
missing                 behavior or rely on a
target default.

  KL_ORD_EXTRACT_01     Owner finsvc →        May affect permissions,
batchsvc              credentials, audit
attribution, or support
responsibility.
KL_RPT_EXTRACT_01     Machine klx-app02 →   May affect environment,
klx-app01             access, connectivity,
or resource
availability.
These differences are not all proven to change whether or when a job
runs. Their severity depends on target-platform behavior and business
meaning. Confirm them with the relevant system or business owners.
5. Additional structural differences: 2 chain rows
  Chain                Source XML        Converted JSON    Assessment
  KL_WAREHOUSE_ELT   No exact matching Present           Confirm whether
chain record                        this is an
intentional
rename, derived
chain, or
unintended
addition.
KL_PAYROLL         No exact matching Present           Confirm whether
chain record                        this is an
intentional
rename, derived
chain, or
unintended
addition.
The two additional chain records may affect workflow structure or
membership, but the CSV alone does not establish that they cause a job
to run incorrectly. Compare chain definitions, job-to-chain references,
and the approved mapping before classifying them as defects.
6. Recommended remediation order
  Priority                Finding(s)              Reason / action
  1 -- Critical           Missing                 Restore the source job
KL_ORD_LOAD_04        and verify its command,
chain membership, and
dependency.

  2 -- High investigation Five                    Assess each affected
priority                dependency/condition    workflow; correct
differences             changed conditions and
restore missing
dependencies where
required by the source
and approved mapping.

  3 -- High               KL_CUS_VALIDATE_02    Restore the command-job
job type                definition and verify
its command path.

  4 -- High               Two schedule            Confirm intended run
differences             frequency and time;
correct if the target
values are unintended.

  5 -- Business           Three parameter         Confirm partner IDs and
confirmation            differences             retention behavior;
severity depends on
business meaning and
target defaults.

  6 -- Environment/access Owner and machine       Verify service-account
confirmation            differences             permissions, audit
expectations, host
equivalence, and
connectivity.
7 -- Structural         Two additional chains   Reconcile chain names
confirmation                                    and membership against
the approved mapping.
Priority is preliminary. Dependency items should remain high-priority
investigations until their actual execution effects are understood; do
not assume every dependency mismatch has the same severity.
7. Customer-testing readiness
Testing recommendation: use risk-based gates rather than treating all
16 rows as automatic blockers for every test.

Before testing an affected workflow:
1. Restore KL_ORD_LOAD_04 and verify its required attributes,
   dependency, and chain membership.
2. Correct or formally disposition the dependency and condition
   differences affecting that workflow.
3. Restore KL_CUS_VALIDATE_02 as a command job with the source
   command.
4. Confirm the intended frequency for KL_REPORTING_WEEKLY and
   execution time for KL_SUPPLIER_EDI.
5. Confirm parameter differences with the relevant business owners and
   check how NewPlatform handles omitted values.
6. Confirm owner and machine mappings.
7. Confirm whether KL_WAREHOUSE_ELT and KL_PAYROLL are intentional
   target chain structures.
Controlled testing of demonstrably unaffected areas may be considered
only if:
- the test scope excludes workflows affected by unresolved
  execution-critical findings;
- residual risks and limitations are documented;
- required test data and environments are isolated appropriately; and
- the Project Lead and customer explicitly approve the scope and risk
  acceptance.
Before final migration sign-off, rerun the comparison using the agreed
source XML and target JSON, review the regenerated mismatch report, and
ensure every prior finding has been corrected or formally dispositioned.
8. Confidence, scope, and completeness controls
- The latest comparison reports 16 rows: 14 job-level findings and two
  additional chain records.
- Three execution-relevant findings were manually verified by reading
  both the source XML and converted JSON and were logged as Jira
  defects.
- The counts in this note come from the latest mismatch CSV, not the
  separate source XML validator report.
- Source-data problems already present in the XML and preserved
  unchanged in JSON must remain source-quality findings, not
  conversion defects.
- Additional chain records and other differences requiring business
  intent or mapping confirmation remain unresolved until confirmed.
- The comparison logic was reviewed to remove duplicate schedule
  reporting and improve chain-membership comparison. The final
  submission should retain the exact source and target file versions
  used for the run.
- A clean post-remediation result must be demonstrated by a fresh
  comparison run; it must not be assumed.
9. Conclusion for the Project Lead
The conversion comparison identified 16 differences requiring correction
or confirmation. The most significant risks concern a missing job,
dependency and condition changes, an incorrect job type, and schedule
changes because these may affect workflow execution. Three findings have
been manually verified and recorded in Jira. The remaining differences
require mapping or business-owner confirmation, particularly parameters,
machine and owner assignments, and additional chain structures.

Testing should be restricted according to risk: affected workflows
should not be tested until execution-critical findings are corrected or
formally dispositioned, while controlled testing of unaffected areas may
proceed only with explicit approval. Final sign-off requires a fresh
validation run against the agreed source and target files and a
documented disposition for every finding.
