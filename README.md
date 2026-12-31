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

The [Scan workflow](.github/workflows/scan.yml) runs on every push and pull request, and
every day. On Mondays it scans; on the other days it ranks the scan again, see
[Ranking again every day](#ranking-again-every-day). A scan:

1. Semgrep scans the code and Trivy scans `pom.xml`. Both are pinned by SHA-256 or image
   digest.
2. On a pull request, the findings are compared with the report that the last successful
   scan of `main` kept as an artifact.
3. The [fix-first GitHub Action](https://github.com/ronkatz72/fix-first#github-action),
   pinned to the commit of release v0.11.0, ranks the findings with today's CISA KEV
   catalog and EPSS scores and writes one SARIF file. It also writes the start of the
   report to the run's page and, on a pull request, to one comment that it updates on
   every run.
4. The workflow uploads the SARIF file to code scanning, so each issue is one alert under
   **Security > Code scanning**, labelled critical, high, medium or low by fix-first's
   priority.

## Ranking again every day

CISA KEV and EPSS change faster than this code does. On the days when it does not scan, the
workflow downloads the scanners' output and the report that the last run on `main` kept,
ranks the same findings again with that day's KEV and EPSS data, and compares the result
with that report. No scanner runs. The run fails with exit code 5, after the new report is
saved, if a finding became more urgent or a new one appeared. A stored scan older than 10
days fails the run, because the weekly scan has not run. How it works is explained in
[fix-first's documentation](https://github.com/ronkatz72/fix-first/blob/main/docs/rerank.md).

## Pull requests

The scan compares a pull request with `main` and fails if the pull request adds a finding of
high priority or above. The report is written first, so the run page and the comment say
why.

To see it fail, open a pull request from the branch `new-vulnerable-dependency`. It adds
snakeyaml 1.30 (CVE-2022-1471, critical by score) to `pom.xml`.

## What to check

- Severity follows fix-first's priority. A finding in CISA KEV is labelled critical even
  when the scanner rated it lower.
- The reason is in the alert. Each alert's message ends with fix-first's verdict, for
  example `fix-first: critical. In CISA KEV since 2021-12-10, used in ransomware
  campaigns. Found by Trivy.`
- Code findings show their CWE.
- Alerts keep their identity between runs. Running the workflow again updates the same
  alerts instead of opening new ones, and fixing an issue closes its alert.
- The run page and the comment show a table of packages. A package with a vulnerability in
  CISA KEV is marked with a red circle and `KEV (N)`, and comes first.

## License

MIT, see [LICENSE](LICENSE).
