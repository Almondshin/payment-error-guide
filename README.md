# Payment Error Guide

**English** | [한국어](README.ko.md)

An internal tool for a payment support team. Paste an error log, and it explains the likely cause, what to do next and what to tell the customer.

PayLane, its error codes and the sample cases are made up for this project.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/report-dark.png">
  <img src="docs/images/report.png" alt="Report for PAY-2001 with next steps on the left and a customer reply to copy on the right">
</picture>

*Report written from the catalog, without AI. The interface is in Korean.*

## What it does

- Finds the error code in the log, or lets you choose one
- Writes a report from the error catalog, the three most recent confirmed cases and the log
- Works without AI: if no key is set, the quota is used up or the call fails, it builds the report from the catalog and says so
- Keeps a history of reports, and lets admins manage error codes and resolution cases

## Design decisions

**Logs are masked before they are stored or sent.** Card numbers, phone numbers, emails, ID numbers and secrets are replaced first, so neither the database nor the AI provider receives the original values. Card numbers are confirmed with a Luhn check, so long order numbers stay readable.

**AI output is treated as untrusted.** The model must answer in a fixed JSON format. Quotes that do not appear in the log are dropped, and every value is escaped on the page. A Content Security Policy blocks inline scripts.

**A failed AI call never looks like a real answer.** Failures raise an exception, and the report is marked as written from the catalog.

**People confirm what the tool learns from.** AI reports are not saved as resolution cases. An admin writes the confirmed fix, and only those are used in later reports.

**No database transaction is held during an AI call.** A call can take many seconds, and holding a connection for that long could use up the pool.

**Tests use the same database as the app.** Both run on PostgreSQL, using Testcontainers and Flyway migrations.

## Run it

You need Java 21 and Docker.

```sh
./gradlew bootRun
```

Open http://localhost:8080 and sign in as `agent` or `admin`. PostgreSQL starts automatically. The passwords are generated on each run and printed in the log.

| Variable | Purpose |
|---|---|
| `AGENT_PASSWORD`, `ADMIN_PASSWORD` | Set your own passwords |
| `GEMINI_API_KEY` | Turn on AI reports |
| `GEMINI_MODEL` | Change the model (default `gemini-3.8-flash`) |

Try this log:

```text
2026-12-14 10:21:07 ERROR PAY-2001 signature mismatch orderId=A-1024
2026-12-14 10:21:07 INFO  customerName=Kim phone=010-1234-5678
```

![Form with an error log pasted in](docs/images/diagnose.png)

## Test

```sh
./gradlew test
```

The tests cover masking, the AI request and its failure cases, access rules, CSRF, HTML escaping and the main flows. The AI is replaced with a fake server, so no key is needed.

## Limits

- Masking works on known patterns and can miss values in unusual formats.
- The two accounts are kept in memory. A real deployment would use the company's sign-in.
- There is no rate limit on reports yet.

## Stack

Java 21, Spring Boot 4.1, Spring Security, Spring Data JPA, Thymeleaf, PostgreSQL, Flyway, Testcontainers, Gemini API
