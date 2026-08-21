# vulnerable-springboot-demo

A deliberately vulnerable Spring Boot app, built as a test fixture for the
Sonar CVE remediation agent - not for any other purpose.

**Do not deploy this anywhere reachable. Do not use these dependency
versions in a real project.**

## What's deliberately vulnerable, and why

| Dependency | Version used | CVE | Real-world issue | Realistic fix |
|---|---|---|---|---|
| `jackson-databind` | 2.9.8 | CVE-2019-12384, CVE-2019-14540, CVE-2019-16942 | Polymorphic deserialization gadget chains | Bump to a patched 2.9.x/2.10.x+ - straightforward, API-compatible |
| `commons-text` | 1.6 | CVE-2022-42889 ("Text4Shell") | `StringSubstitutor` enables script/dns/url interpolators by default, allowing RCE if user input reaches a template | Bump to 1.10.0+ - straightforward |
| `snakeyaml` | 1.26 | CVE-2022-1471 | `Yaml.load()`'s default `Constructor` allows instantiating arbitrary Java types during deserialization, enabling RCE on untrusted YAML | Bump to 2.0+, or use `SafeConstructor` explicitly - mostly straightforward |
| `log4j` (1.x) | 1.2.17 | CVE-2019-17571, CVE-2022-23305, CVE-2021-4104 | EOL, multiple RCE/injection vectors | **Not a simple version bump** - see below |
| `commons-jxpath` | 1.3 | CVE-2022-41852 | `JXPathContext` expressions can invoke arbitrary constructors/methods via reflection, enabling RCE on untrusted expressions | **No fix available** - project retired to the Apache Attic, no patched release exists |
| `xalan` | 2.7.2 | CVE-2022-34169 | Integer truncation in XSLT number formatting can cause type confusion, potentially leading to RCE on attacker-influenced stylesheets | **No fix available** - Xalan-Java is unmaintained/EOL, no patched release exists |

## Why log4j, commons-jxpath, and xalan are the interesting ones for testing

Every other dependency here is a normal "bump the version number" fix - useful
for testing the deterministic manifest-bump path in `manifest_bump.py`.
`commons-jxpath` and `xalan` join `log4j` 1.x as no-fix-available cases: both
projects are effectively EOL and no patched release exists for their CVE, so
the only realistic remediation is migrating off the library entirely - there
is no version number to bump to.

`log4j` 1.x is different on purpose: there is no 1.x patched release, since
the project is EOL. The real fix is migrating to log4j2, where every class
moved from `org.apache.log4j.*` to `org.apache.logging.log4j.*` - a
completely different package. `LegacyAuditLogger.java` directly imports
`org.apache.log4j.Logger` and calls `.info(...)` on it.

If the agent (or a naive script) just bumps the `<log4j.version>` property
and swaps the Maven coordinates to `org.apache.logging.log4j:log4j-core`,
**the build will fail to compile** - `org.apache.log4j.Logger` won't exist
under the new artifact at all. Fixing it correctly requires updating the
import and adjusting the call site, then verifying the build actually
passes - which is exactly the fix-and-verify retry loop the agent is built
around, not something a version-bump-only approach can handle.

## Where each vulnerable dependency is actually used, not just declared

- `LegacyAuditLogger.java` - log4j 1.x, called from `ProductService`
- `DescriptionTemplateUtil.java` - commons-text, called from `ProductService.renderDescription()`
- `YamlConfigLoader.java` - snakeyaml, called from `ProductService.loadSupplementalConfig()`, exposed via `POST /api/products/config`
- `jackson-databind` - used implicitly by Spring's `@RestController` JSON serialization on every endpoint
- `ProductQueryUtil.java` - commons-jxpath, called from `ProductService.queryProduct()`, exposed via `GET /api/products/{id}/query?expr=...`
- `XsltReportUtil.java` - xalan, called from `ProductService.generateXmlReport()`, exposed via `POST /api/products/report` (raw XSLT body)

## Building and running

```bash
mvn clean verify   # runs the JUnit tests in src/test
mvn spring-boot:run
# or:
docker build -t vulnerable-springboot-demo .
docker run -p 8080:8080 vulnerable-springboot-demo
```

Endpoints: `GET /api/products`, `GET /api/products/{id}`,
`GET /api/products/{id}/description`, `POST /api/products`,
`POST /api/products/config` (raw YAML body), `GET /api/products/{id}/query?expr=...`,
`POST /api/products/report` (raw XSLT body).

## A note on how this was built

This repo's Java/Maven syntax was written carefully against well-established,
stable APIs (Jackson, commons-text, snakeyaml, log4j 1.x), but it has **not**
been compiled in the environment that generated it - that sandbox's network
access doesn't reach Maven Central, so dependency resolution wasn't possible
there. Run `mvn clean verify` yourself as the first step before relying on
this as a test fixture, and treat any compile error as something to fix in
the repo itself, not an issue with your Sonar/agent setup.
