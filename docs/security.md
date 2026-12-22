# Snyk evidence

![Result of snyk test for the npm dependencies, without vulnerable paths](../img/Evidencia-snyk.png)

The screenshot shows `snyk test` on the npm dependencies of the web application (`package-lock.json`). It found no vulnerable paths.

It covers npm only. Snyk reported other manifests that this run did not analyze, so the Gradle dependencies and the container images are not part of this evidence. The Excel reader was added after the screenshot. `npm audit` reported no vulnerabilities with it installed.

A screenshot describes one moment. Repeat the analysis with:

```powershell
snyk test --all-projects
```
