# fix-first-vulnerable-demo

> **Deliberately vulnerable. Do not use this code or its dependencies anywhere.**

A small Java service written with well-known security mistakes and outdated libraries, so
that security scanners have something to find. It exists to test
[fix-first](https://github.com/ronkatz72/fix-first) end to end with
[GitHub code scanning](https://docs.github.com/en/code-security/code-scanning): the scanners'
findings are ranked by fix-first and uploaded as alerts, and the alerts are checked against
what fix-first promises.

Nothing here is real code from anywhere: it was written for this purpose, and it is never
built or run.

## What is in it

| File | Mistake | Expected finding |
|---|---|---|
| `src/main/java/.../OrderController.java` | Customer name concatenated into SQL | SQL injection, CWE-89 |
| | File name from the request appended to a path | Path traversal, CWE-22 |
| | XML parser that resolves DOCTYPE declarations | XML external entities, CWE-611 |
| | MD5 for passwords | Weak hash, CWE-328 |
| `pom.xml` | log4j-core 2.14.1 | Log4Shell, CVE-2021-44228, in CISA KEV |
| | spring-webmvc 5.3.17 | Spring4Shell, CVE-2022-22965, in CISA KEV |
| | commons-text 1.9 | Text4Shell, CVE-2022-42889, critical by score, not in KEV |
| | xstream 1.4.5 | many CVEs, CVE-2021-39144 in KEV |

## How it is scanned

The [Scan workflow](.github/workflows/scan.yml) runs on every push and pull request and
weekly:

1. runs Semgrep on the code and Trivy on `pom.xml`, both pinned by SHA-256 or image digest;
2. ranks the findings with the
   [fix-first GitHub Action](https://github.com/ronkatz72/fix-first#github-action), pinned
   to the commit of release v0.3.0. The action downloads the release jar, checks its build
   attestation, downloads today's CISA KEV catalog and EPSS scores, writes one SARIF file,
   and shows the start of the report on the run's page;
3. uploads that file to code scanning, so each issue is one alert under
   **Security > Code scanning**, labelled critical, high, medium or low by fix-first's
   priority.

## What to check in the alerts

- **Severity follows fix-first's priority.** A finding in CISA KEV is labelled critical even
  when the scanner rated it lower.
- **The reason is in the alert.** Each alert's message ends with fix-first's verdict, for
  example `fix-first: critical. In CISA KEV since 2021-12-10, used in ransomware campaigns.`
- **CWEs are shown** on code findings.
- **Alerts keep their identity between runs.** Running the workflow again updates the same
  alerts instead of opening new ones; fixing an issue closes its alert.

## License

MIT, see [LICENSE](LICENSE).
