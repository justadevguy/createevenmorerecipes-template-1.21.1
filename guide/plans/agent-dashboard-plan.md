---
name: agent-dashboard-plan
description: "Claude Code agent dashboard (developer tooling, not mod content): 15 features in 2 chats; chat 1 done"
chat_topic: AgentDashboard
metadata:
  type: project
---

Agreed with the user 2026-12-25. Goal: one web page showing every running Claude Code session with its agents and subagents, and what each is doing right now. Developer tooling only: no mod content, no `mod_version`-relevant code. Lives in `dashboard/` in this repo.

**User decisions:** watch cloud AND local sessions; view in a PC browser only (no phone layout); wants alerts, tokens and cost, history timeline, stuck detection. Plan saved as proposed: Cloudflare free tier for hosting, code in this repo.

**Design:** a cloud session cannot be read from outside, so each session pushes: a `command` hook (`"async": true`, fails silently, never blocks) posts events to a hosted collector (Cloudflare Worker, assumed); the page is served by the collector. Tokens and cost come from OpenTelemetry `api_request` events (`agent_id`, `OTEL_EXPORTER_OTLP_PROTOCOL=http/json`), not from transcripts (format is internal, do not parse). Docs: code.claude.com/docs/en/ `hooks.md`, `monitoring-usage.md`, `cloud-environments.md`.

Facts from the docs (2026-12-25): tool hooks inside a subagent carry `agent_id` and `agent_type`; `SubagentStart` / `SubagentStop` mark start and end (`last_assistant_message`; a `SubagentHandback` report may be in `tool_input.message` instead); repo `.claude/settings.json` hooks run in cloud sessions only when the session has exactly one repo (not Claude Tag or project cloud threads); repo settings cannot set OTel exporter variables, so they go in the cloud environment's variables or the user's own settings; `agent_id` on OTel events needs Claude Code 2.1.310+; metrics carry no `agent_id`.

**This repo is public:** no dashboard URL, token or account details in it. They come from environment variables (local: user settings; cloud: environment variables, readable by anyone using the environment, or a network secret).

## Chats

Sequential, each merged first.

1. DONE 2026-12-25. Chat 1, Sonnet medium (new framework) - see agents live: (1) collector that receives and stores events, token-protected; (2) async hook sender; (3) privacy filter: tool name and a short redacted summary only, no prompts or file contents; (4) live page, session -> agent tree; (5) "doing now" with elapsed time, plus thinking / waiting for you / idle; (6) one-command local setup (user-level hooks); (7) cloud setup: allowed domain, secret, repo hooks; (8) replay test with fake events.
2. Chat 2, Sonnet medium (second data input) - extras: (9) browser notifications for finished / error / waiting (tab open); (10) stuck detection: repeated calls, repeated failures, long silence; (11) history timeline per session; (12) tokens and cost per agent; (13) daily and weekly totals, by agent type; (14) filters by repo and status, compact view; (15) each finished agent's final report, shortened.

## Notes

**VERIFY before building (chat 1):**
- Cloudflare free tier (Workers, SQLite Durable Objects, limits, whether a card is needed). `developers.cloudflare.com` was blocked when planning: ask the user to allow it, do not rely on memory.
- A cloud session can reach the collector: the user must add its domain to the environment's allowed domains. Check both hook posts and OTel export.
- How a hook learns the claude.ai session id, to link the page to the session.

**Built in chat 1** (`dashboard/README.md`): `hook/send.py` (stdlib only, redacts), `collector/` (Worker + one SQLite Durable Object; `src/state.js` is the pure reducer, raw events kept 7 days in table `events` for chat 2's timeline), `collector/public/index.html`, `setup.py` (local install, `--repo` writes the cloud hooks), `test/replay.py`. VERIFY answers: the free plan has SQLite Durable Objects (100k requests and 100k rows written a day; card need unknown); the session link comes from `CLAUDE_CODE_REMOTE_SESSION_ID`. Not tested: a real Cloudflare deploy and a real cloud session reaching it (needs the user's account).

**Chat 2 notes:** Claude Code's telemetry export does not pass the cloud agent proxy, so a network secret cannot authenticate it: OTel needs the token in `OTEL_EXPORTER_OTLP_HEADERS` (use the ingest-only token) and the host in allowed domains; verify this on a real deploy. A subagent's report (feature 15) is `last_assistant_message` on `SubagentStop`, or `tool_input.message` of `SubagentHandback`; chat 1 sends neither. `developers.cloudflare.com` is readable with `curl` (append `index.md`), not WebFetch.

**Extras to fold in per chat:** setup steps in `dashboard/README.md` (user does the deploy and environment settings); a way to run the collector locally for testing.

**Stretch:** phone layout; push alerts with the tab closed.

**Why:** agents run in cloud sessions, and the built-in views show one session at a time (desktop Background tasks pane) or local sessions only (`claude agents`).
