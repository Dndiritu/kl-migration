LegacySched -- Source Data Validation Findings
Project: Redwood Data Migration
Validation source: LegacySched XML export
Validator: Java Validator.java
Report: validation_report_fixed.csv
Total findings: 19
1. Purpose
This section records issues identified while validating the original
LegacySched XML source. These findings describe source-data quality and
integrity concerns. They are separate from XML-to-JSON conversion
mismatches and should not automatically be treated as conversion
defects.
2. Findings and classification
             \# Job / reference         Finding                  Classification   Initial
                                                                                  priority

              1 `KL_ORD_RECONCILE_05`   References nonexistent   Potential        High
                                        dependency               source-data      
                                        `KL_ORD_TRANSFORM_3`     issue            

              2 `KL_ORD_BACKUP_10`      References unregistered  Reference        Medium
                                        machine `klx-app03`      integrity        

              3 `KL_INV_TRANSFORM_03`   Missing owner            Source-data      Low
                                                                 quality          

              4 `KL_INV_CLEANUP_09`     References nonexistent   Potential        High
                                        dependency               source-data      
                                        `KL_INV_RECONCILE_05X`   issue            

              5 `KL_FIN_BACKUP_10`      Command job has no       Incomplete job   High
                                        command                  configuration    

              6 `KL_CUS_TRANSFER_07`    File-transfer job has no Incomplete job   High
                                        target                   configuration    

              7 `KL_CUS_AGGREGATE_11`   References unregistered  Reference        Medium
                                        machine `kwin-fs1`       integrity        

              8 `KL_WHS_TRANSFER_07`    Missing owner            Source-data      Low
                                                                 quality          

              9 `KL_WHS_EXPORT_12`      References undeclared    Reference        Medium
                                        chain `KL_WAREHOUSE_ELT` integrity        

             10 `KL_WHS_CHECK_14`       Command job has no       Incomplete job   High
                                        command                  configuration    

             11 `KL_RPT_NOTIFY_06`      References nonexistent   Potential        High
                                        dependency               source-data      
                                        `KL_RPT_AGGREGATE_99`    issue            

             12 `KL_PAY_AGGREGATE_11`   References undeclared    Reference        Medium
                                        chain `KL_PAYROLL`       integrity        

             13 `KL_EDI_LOAD_04`        Missing owner            Source-data      Low
                                                                 quality          

             14 `KL_EDI_IMPORT_13`      File-transfer job has no Incomplete job   High
                                        target                   configuration    

             15 `KL_ARC_AGGREGATE_11`   Command job has no       Incomplete job   High
                                        command                  configuration    

             16 `KL_ARC_TRANSFORM_03`   Job name occurs twice    Structural       High
                                                                 integrity        

             17 `KL_SHP_BACKUP_10`      Job name occurs twice    Structural       High
                                                                 integrity        

             18 `KL_LOG_ROTATE`         Invalid 24-hour schedule Scheduling       High
                                        time: `25:30`            integrity        

             19 `KL_ARC_TRANSFER_07`    Circular dependency:     Structural       Critical
                                        `KL_ARC_CLEANUP_09` →    integrity        
                                        `KL_ARC_REPORT_08` →                      
                                        `KL_ARC_TRANSFER_07` →                    
                                        `KL_ARC_CLEANUP_09`                       

Priorities are preliminary assessments based on potential operational
impact. They should be confirmed with the client or system owner.
3. Findings summary
  Finding category                     Count
  Missing dependencies                     3
Missing owners                           3
Incomplete CMD/FT configuration          5
Undefined machine references             2
Undefined chain references               2
Duplicate job names                      2
Invalid schedules                        1
Dependency cycles                        1
Total                           19
4. Initial priority summary
  Priority                                     Count Recommended treatment
  Critical                                         1 Investigate the
circular dependency
before migration
execution

  High                                            11 Resolve or obtain an
approved disposition
before migration

  Medium                                           4 Confirm machine and
chain references
against the
authoritative
configuration

  Low                                              3 Record missing
ownership and request
owner assignment
Total                                   19
5. Recommended investigation and remediation
Critical
- Circular dependency: Review the dependency relationships among
  KL_ARC_CLEANUP_09, KL_ARC_REPORT_08, and KL_ARC_TRANSFER_07.
  Confirm whether the cycle is intentional. If not, agree which
  dependency should be changed before execution.
High
- Missing dependencies: Confirm whether KL_ORD_TRANSFORM_3,
  KL_INV_RECONCILE_05X, and KL_RPT_AGGREGATE_99 are misspellings,
  renamed jobs, or genuinely missing records.
- Incomplete job configuration: Obtain the missing commands for
  CMD jobs and targets for FT jobs from the system owner or
  authoritative source.
- Duplicate names: Determine which occurrence of each duplicate
  job name is authoritative and how each should be represented in the
  target system.
- Invalid schedule: Confirm the intended execution time for
  KL_LOG_ROTATE; 25:30 is not a valid 24-hour time.
Medium
- Machine references: Confirm whether klx-app03 and kwin-fs1
  should be added to the machine catalogue or mapped to existing
  registered machines.
- Chain references: Confirm whether KL_WAREHOUSE_ELT and
  KL_PAYROLL are valid chain names or references that should map to
  declared chains.
Low
- Missing owners: Obtain and record accountable owners for
  KL_INV_TRANSFORM_03, KL_WHS_TRANSFER_07, and KL_EDI_LOAD_04.
6. Validation interpretation and limitations
- These 19 findings were produced by validating the source XML.
- A source-data finding is not, by itself, evidence that the converter
  introduced a defect.
- Potential naming errors and reference mismatches must be confirmed
  against the authoritative source or client requirements before being
  corrected.
- Standalone jobs with their own schedules are permitted to have no
  chain assignment; the validator accounts for this.
- The priorities in this report are initial triage recommendations,
  not confirmed business-impact ratings.
- This report does not replace the separate XML-to-JSON conversion
  comparison.
7. Relationship to the other migration deliverables
Keep this section separate from:
1. Conversion Mismatch Register: Records differences found when
   comparing the source XML with converted JSON. The latest comparison
   reported 16 differences requiring assessment.
2. Verified Migration Defects: Records the three manually verified
   conversion defects for which Jira tickets were raised.
3. Source Data Validation Findings: This section, containing the 19
   findings from the Java source XML validator.
The same item should not be counted as a conversion defect unless
comparison evidence shows that the conversion introduced or changed the
problem.
