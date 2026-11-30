
import json
import csv
from collections import Counter
from pathlib import Path


def main():
    # Load the JSON export from the same folder as this script
    file_path = Path(__file__).with_name("customer_export.json")

    with file_path.open("r", encoding="utf-8") as file:
        data = json.load(file)

    jobs = data.get("jobs", [])
    machines = data.get("machines", [])
    chains = data.get("chains", [])

    print("========== CUSTOMER EXPORT PROFILE ==========")
    print(f"Total machines: {len(machines)}")
    print(f"Total chains: {len(chains)}")
    print(f"Total jobs: {len(jobs)}")

    # Build registered machine and chain name sets
    machine_names = {
        machine.get("name")
        for machine in machines
        if machine.get("name")
    }

    chain_names = {
        chain.get("name")
        for chain in chains
        if chain.get("name")
    }

    # Collect findings for CSV report
    findings = []

    def record_finding(issue_type, job_name, detail):
        findings.append({
            "issue_type": issue_type,
            "job_name": job_name or "<MISSING>",
            "detail": detail
        })

    # 1. Jobs per type
    print("\n===== JOBS PER TYPE =====")
    type_counts = Counter(
        job.get("type") or "<MISSING>"
        for job in jobs
    )

    for job_type, count in sorted(type_counts.items()):
        print(f"{job_type}: {count}")

    # 2. Jobs per chain
    print("\n===== JOBS PER CHAIN =====")
    chain_counts = Counter(
        job.get("chain") or "<MISSING>"
        for job in jobs
    )

    for chain, count in sorted(chain_counts.items()):
        print(f"{chain}: {count}")

    # 3. Jobs per machine
    print("\n===== JOBS PER MACHINE =====")
    machine_counts = Counter(
        job.get("machine") or "<MISSING>"
        for job in jobs
    )

    for machine, count in sorted(machine_counts.items()):
        print(f"{machine}: {count}")

    # 4. Jobs with no owner
    print("\n===== JOBS WITH NO OWNER =====")

    no_owner = [
        job for job in jobs
        if not str(job.get("owner") or "").strip()
    ]

    for job in no_owner:
        name = job.get("name")
        print(name)
        record_finding(
            "MISSING_OWNER",
            name,
            "Job has no assigned owner"
        )

    print(f"Total jobs without owner: {len(no_owner)}")

    # 5. Duplicate job names
    print("\n===== DUPLICATE JOB NAMES =====")

    name_counts = Counter(
        str(job.get("name") or "").strip()
        for job in jobs
    )

    duplicates = {
        name: count
        for name, count in name_counts.items()
        if name and count > 1
    }

    for name, count in sorted(duplicates.items()):
        print(f"{name}: {count} occurrences")
        record_finding(
            "DUPLICATE_JOB_NAME",
            name,
            f"Job name occurs {count} times"
        )

    print(f"Total duplicate names: {len(duplicates)}")

    # 6. Command jobs with no command
    print("\n===== COMMAND JOBS WITH NO COMMAND =====")

    missing_commands = [
        job for job in jobs
        if job.get("type") == "CMD"
        and not str(job.get("command") or "").strip()
    ]

    for job in missing_commands:
        name = job.get("name")
        print(name)
        record_finding(
            "MISSING_COMMAND",
            name,
            "CMD job has no command path"
        )

    print(
        f"Total command jobs without command: "
        f"{len(missing_commands)}"
    )

    # 7. File transfer jobs with no source
    print("\n===== FILE TRANSFER JOBS WITH NO SOURCE =====")

    missing_sources = [
        job for job in jobs
        if job.get("type") == "FT"
        and not str(job.get("source") or "").strip()
    ]

    for job in missing_sources:
        name = job.get("name")
        print(name)
        record_finding(
            "MISSING_SOURCE",
            name,
            "FT job has no source path"
        )

    print(f"Total file transfer jobs without source: {len(missing_sources)}")

    # 8. File transfer jobs with no target
    print("\n===== FILE TRANSFER JOBS WITH NO TARGET =====")

    missing_targets = [
        job for job in jobs
        if job.get("type") == "FT"
        and not str(job.get("target") or "").strip()
    ]

    for job in missing_targets:
        name = job.get("name")
        print(name)
        record_finding(
            "MISSING_TARGET",
            name,
            "FT job has no target path"
        )

    print(f"Total file transfer jobs without target: {len(missing_targets)}")

    # 9. Jobs referencing unregistered machines
    print("\n===== UNKNOWN MACHINE REFERENCES =====")

    unknown_machines = [
        job for job in jobs
        if job.get("machine")
        and job.get("machine") not in machine_names
    ]

    for job in unknown_machines:
        name = job.get("name")
        machine = job.get("machine")
        print(f"{name}: {machine}")

        record_finding(
            "UNKNOWN_MACHINE",
            name,
            f"Machine '{machine}' is not in the machine catalogue"
        )

    print(f"Total unknown machine references: {len(unknown_machines)}")

    # 10. Jobs referencing unregistered chains
    print("\n===== UNKNOWN CHAIN REFERENCES =====")

    unknown_chains = [
        job for job in jobs
        if job.get("chain")
        and job.get("chain") not in chain_names
    ]

    for job in unknown_chains:
        name = job.get("name")
        chain = job.get("chain")
        print(f"{name}: {chain}")

        record_finding(
            "UNKNOWN_CHAIN",
            name,
            f"Chain '{chain}' is not in the chain catalogue"
        )

    print(f"Total unknown chain references: {len(unknown_chains)}")

    # 11. Write findings to CSV
    report_path = Path(__file__).with_name("profile_summary.csv")

    with report_path.open(
        "w",
        newline="",
        encoding="utf-8"
    ) as file:
        writer = csv.DictWriter(
            file,
            fieldnames=["issue_type", "job_name", "detail"]
        )

        writer.writeheader()
        writer.writerows(findings)

    print("\n========== PROFILE SUMMARY ==========")
    print(f"Total profiling findings: {len(findings)}")
    print(f"Report saved to: {report_path}")


if __name__ == "__main__":
    main()
