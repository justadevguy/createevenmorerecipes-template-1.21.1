# Agent dashboard

One web page showing every Claude Code session with its agents and subagents, and what each is doing now. Developer tooling, not part of the mod. Plan: `guide/plans/agent-dashboard-plan.md`.

Each session's hooks (`hook/send.py`) push small events to a collector (a Cloudflare Worker with a Durable Object, `collector/`), which serves the live page.

**What is sent:** event name, session and agent ids, agent type, session title, repo folder name, tool name and a summary of at most 120 characters (file path inside the project, the command's description or else only the program name, a subagent's task description, a skill name, a web host). Secrets and email addresses are redacted. Never prompts, file contents, commands, tool output or replies.

## 1. Deploy the collector (once, on your computer)

Needs Node.js 22+ and a free Cloudflare account. (Cloudflare's docs do not say whether signing up asks for a card.)

Make two tokens, one for sessions to send with and one for you to watch with (run twice, keep both):

```bash
python3 -c "import secrets; print(secrets.token_hex(32))"
```

```bash
cd dashboard/collector
```

```bash
npx wrangler@4 login
```

```bash
npx wrangler@4 deploy
```

```bash
npx wrangler@4 secret put INGEST_TOKEN
```

```bash
npx wrangler@4 secret put VIEW_TOKEN
```

`deploy` prints the address (`https://agent-dashboard.<you>.workers.dev`). Open it and enter the view token. Never commit the address or a token: this repo is public.

## 2. Local sessions

From the repo root (on Windows use `python`); it asks for the ingest token and adds hooks to your user settings, so every project on this computer reports:

```bash
python3 dashboard/setup.py --url https://agent-dashboard.<you>.workers.dev
```

New sessions report. `--remove` undoes it. Rerun after pulling a change to `hook/send.py`.

## 3. Cloud sessions

The hooks are already in this repo's `.claude/settings.json`. In the cloud environment's settings at claude.ai/code:

1. **Environment variable** `AGENT_DASHBOARD_URL=https://agent-dashboard.<you>.workers.dev`
2. **Network secret** (preferred: the token never enters the session): allowed website is the Worker's host, header `Authorization`, prefix `Bearer`, value the ingest token. This also allows the host.
   Without network secrets: add the host to the allowed domains and set `AGENT_DASHBOARD_TOKEN=<ingest token>` as a variable (anyone using the environment can read it).

Then start a new session: it should appear on the page.

Limits: repo hooks only run in cloud sessions that have exactly this one repository (not Claude Tag, project threads or multi-repo sessions). Cloud sessions of other repositories do not report.

## Testing

```bash
python3 dashboard/test/replay.py
```

Starts the collector locally (`wrangler dev`), sends fake events through the real sender and checks the result; `--keep` leaves it running to look at the page.

## Numbers

Free plan: 100,000 requests and 100,000 rows written a day, roughly 30,000 events a day. Events are kept 7 days; the page lists sessions active in the last 24 hours. A session whose machine vanishes never says it ended: judge by "last event".

After changing the hook event list in `setup.py`, run `python3 dashboard/setup.py --repo`.
