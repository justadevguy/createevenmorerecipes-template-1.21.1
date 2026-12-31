// Pure session state: one event in, the session changed. No Cloudflare APIs here, so it can be tested with plain node.
//
// Hooks are async, so events can arrive out of order. `ts` is the sender's clock and orders the events of one session;
// `since` / `lastAt` are the collector's clock and are what the page shows.

const WAITING_TOOLS = new Set(["AskUserQuestion", "ExitPlanMode"]);
const WAITING_NOTICES = new Set(["permission_prompt", "elicitation_dialog", "elicitation_url_dialog", "agent_needs_input"]);
const CLOSED_KEPT = 40;
const AGENTS_KEPT = 60;

const TEXT = {
  event: 40, session: 100, host: 10, repo: 80, link: 200, title: 80, agent_id: 100, agent_type: 100, tool_name: 100,
  tool_use_id: 100, notification_type: 60, source: 20, reason: 40, summary: 120, error: 60,
};

/** Keeps only the known fields, with their length limits. Returns null for anything that is not an event. */
export function clean(raw) {
  if (!raw || typeof raw !== "object") return null;
  const event = {};
  for (const [key, max] of Object.entries(TEXT)) {
    if (typeof raw[key] === "string") event[key] = raw[key].slice(0, max);
  }
  event.ts = Number.isFinite(raw.ts) ? raw.ts : 0;
  event.background = Number.isFinite(raw.background) ? raw.background : 0;
  if (event.link && !event.link.startsWith("https://claude.ai/code/")) delete event.link;
  return event.event && event.session ? event : null;
}

function newAgent(id, type, now) {
  return { id, type, status: "idle", since: now, at: 0, lastAt: now, startedAt: now, tools: {}, last: null, waitingFor: "" };
}

function setStatus(agent, status, event, now, waitingFor = "") {
  if (event.ts < agent.at) return;
  agent.at = event.ts;
  if (agent.status !== status || agent.waitingFor !== waitingFor) agent.since = now;
  agent.status = status;
  agent.waitingFor = waitingFor;
}

const resting = (agent) => Object.keys(agent.tools).length ? "tool" : "thinking";

export function apply(previous, event, now) {
  const session = previous || {
    id: event.session, startedAt: now, lastAt: now, ended: false, endReason: "", title: "", repo: "", host: "",
    link: "", background: 0, agents: { main: newAgent("main", "main", now) }, closed: [], descriptions: [],
  };
  session.lastAt = now;
  for (const key of ["title", "repo", "host", "link"]) if (event[key]) session[key] = event[key];

  const name = event.event;
  if (name === "SessionEnd") {
    session.ended = true;
    session.endReason = event.reason || "";
    for (const agent of Object.values(session.agents)) {
      agent.tools = {};
      if (agent.status !== "done") setStatus(agent, "done", event, now);
    }
    return session;
  }
  session.ended = false;

  const id = event.agent_id || "main";
  let agent = session.agents[id];
  if (!agent) {
    // A SubagentStop for an agent never seen is one of Claude Code's internal helpers.
    if (name === "SubagentStop") return session;
    agent = session.agents[id] = newAgent(id, event.agent_type || "agent", now);
    const match = session.descriptions.findIndex((d) => d.type === agent.type);
    if (match >= 0) agent.description = session.descriptions.splice(match, 1)[0].text;
    prune(session);
  }
  agent.lastAt = now;
  const main = id === "main";

  switch (name) {
    case "SessionStart":
      if (event.source !== "compact") {
        agent.tools = {};
        setStatus(agent, "idle", event, now);
      }
      break;
    case "UserPromptSubmit":
      agent.tools = {};
      session.background = 0;
      setStatus(agent, "thinking", event, now);
      break;
    case "PreToolUse": {
      const key = event.tool_use_id || event.tool_name;
      if (session.closed.includes(key)) break; // its PostToolUse got here first
      const tool = { tool: event.tool_name || "?", summary: event.summary || "", since: now, ts: event.ts };
      agent.tools[key] = tool;
      agent.last = tool;
      if ((tool.tool === "Agent" || tool.tool === "Task") && tool.summary) {
        session.descriptions.push({ type: "general-purpose", text: tool.summary });
        session.descriptions = session.descriptions.slice(-10);
      }
      if (WAITING_TOOLS.has(tool.tool)) setStatus(agent, "waiting", event, now, tool.tool);
      else setStatus(agent, "tool", event, now);
      break;
    }
    case "PostToolUse":
    case "PostToolUseFailure": {
      const key = event.tool_use_id || event.tool_name;
      delete agent.tools[key];
      session.closed.push(key);
      session.closed = session.closed.slice(-CLOSED_KEPT);
      if (agent.status !== "done") setStatus(agent, resting(agent), event, now);
      break;
    }
    case "PermissionRequest":
      setStatus(agent, "waiting", event, now, event.tool_name || "permission");
      break;
    case "Notification":
      if (WAITING_NOTICES.has(event.notification_type)) {
        setStatus(agent, "waiting", event, now, agent.waitingFor || "you");
      } else if (event.notification_type === "idle_prompt") {
        agent.tools = {};
        setStatus(agent, "idle", event, now);
      }
      break;
    case "SubagentStart":
      setStatus(agent, "thinking", event, now);
      break;
    case "SubagentStop":
      agent.tools = {};
      setStatus(agent, "done", event, now);
      break;
    case "Stop":
      if (main) {
        agent.tools = {};
        session.background = event.background;
        setStatus(agent, "idle", event, now);
      }
      break;
    case "StopFailure":
      agent.tools = {};
      setStatus(agent, "error", event, now, event.error || "error");
      break;
  }
  return session;
}

// Drop the oldest finished agents of a very long session.
function prune(session) {
  const all = Object.values(session.agents);
  if (all.length <= AGENTS_KEPT) return;
  all.filter((a) => a.status === "done" && a.id !== "main")
    .sort((a, b) => a.lastAt - b.lastAt)
    .slice(0, all.length - AGENTS_KEPT)
    .forEach((a) => delete session.agents[a.id]);
}
