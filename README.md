# PDFB-Generator

![Language](https://img.shields.io/badge/languages-C%20%7C%20Java-blue)
![Purpose](https://img.shields.io/badge/purpose-Defensive%20Security-green)
![Status](https://img.shields.io/badge/status-Experimental-orange)

## Overview

PDFB-Generator is an experimental cybersecurity research project exploring PDF resource-exhaustion risks and the resilience of document-processing systems.

The project supports the development of **AnchorWeight**, a security project focused on identifying and rejecting potentially dangerous content before it reaches protected applications.

A document does not need to contain executable malware to pose a security risk. Excessive processing demands can affect the availability of PDF parsers, renderers, indexing services, and document ingestion pipelines. File size alone is not a reliable measure of processing complexity.

## Objectives

- Evaluate defensive handling of computationally expensive documents in isolated environments.
- Research document validation and resource-budget enforcement.
- Identify opportunities to improve availability and graceful failure handling.
- Develop reproducible, bounded security regression tests.
- Inform future document-inspection capabilities in AnchorWeight.

## Repository structure

| File | Description |
| --- | --- |
| `pdf_bomb_generator.c` | C implementation. |
| `pdf_bomb_generator.java` | Java implementation. |
| `pdfb_generator_ii.java` | Additional Java implementation. |

The implementations are experimental. Their behavior, portability, and effectiveness across PDF-processing engines have not been independently verified for this documentation.

## Security background

Resource exhaustion is a class of availability risk in which processing demands exceed the resources allocated to an application. Relevant resources include CPU time, memory, storage, and worker capacity.

Related weakness classifications:

- [CWE-400: Uncontrolled Resource Consumption](https://cwe.mitre.org/data/definitions/400.html)
- [CWE-770: Allocation of Resources Without Limits or Throttling](https://cwe.mitre.org/data/definitions/770.html)

These classifications describe the general security problem; they do not establish that any particular PDF engine is vulnerable.

## Controlled testing methodology

> **Warning:** Experimental documents may cause application hangs, resource exhaustion, or service interruption. Do not open them on production systems or distribute them to unsuspecting recipients.

Use disposable, isolated environments with explicit CPU, memory, storage, and execution-time limits. Disable unnecessary network access and avoid mounting sensitive host directories. Use benign, bounded fixtures for routine regression testing.

### Evaluation criteria

| Metric | Desired defensive behavior |
| --- | --- |
| CPU consumption | Remains within an enforced processing budget. |
| Peak memory | Remains within the configured memory ceiling. |
| Processing time | Terminates predictably when a deadline is exceeded. |
| Worker health | Remains available or recovers automatically. |
| File disposition | Records an explicit allow, reject, or quarantine decision. |
| Observability | Produces actionable logs without exposing document contents. |
| Recovery | Subsequent legitimate documents can be processed normally. |

## AnchorWeight integration

PDFB-Generator is intended to inform a modular document-security architecture. The following is a proposed design, not a claim of an implemented integration.

```mermaid
flowchart TD
    A[Incoming document] --> B[File identification and validation]
    B --> C[PDF inspection module]
    C --> D[Policy and resource budget evaluation]
    D --> E{Policy decision}
    E -->|Allow| F[Protected application]
    E -->|Reject| G[Security event]
    E -->|Uncertain| H[Isolated quarantine]
```

Potential defensive capabilities include structural validation, bounded parsing, processing deadlines, isolated workers, policy-based rejection, and security-event reporting.

A document should not be considered safe solely because it passes a malware signature scan. Defense in depth is essential.

## Development roadmap

- [ ] Document implementation behavior and platform compatibility.
- [ ] Introduce safe, bounded regression fixtures.
- [ ] Establish an isolated test harness with enforced resource limits.
- [ ] Record standardized CPU, memory, and processing-time metrics.
- [ ] Define an AnchorWeight document-inspection module interface.
- [ ] Add automated defensive regression tests.
- [ ] Document supported policies and rejection reasons.
- [ ] Select and publish a repository license.

## Responsible use

This repository is intended for authorized defensive security research and education. Testing must be limited to systems you own or have explicit permission to evaluate. Do not submit experimental documents to public upload services, employment portals, email recipients, or other third-party systems without authorization.

Report suspected vulnerabilities privately to the affected vendor through its responsible disclosure process. Avoid attaching hazardous test files to public issues.

## Contributing

Contributions that improve defensive detection, bounded testing, documentation, reproducibility, and safe handling are welcome. Please describe the expected security benefit and any safety implications in proposed changes.

## License

No license has been specified in the repository at the time this README was prepared. Do not assume that public source availability grants permission to redistribute or modify the code.

## Author

**Dan Fuhr**

- [GitHub](https://github.com/fuhrdan)
- [Lakehouse Software](https://lakehousesoftware.com/)

---

*Security research should improve the resilience and availability of systems, not compromise them.*
