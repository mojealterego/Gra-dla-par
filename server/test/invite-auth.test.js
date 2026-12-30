// Punkt 82: etap 1 hostingu — token zaproszenia wydany przez właściciela
// działa w trybie produkcyjnym (bez dev-auth), token bez claimów
// zaproszenia jest odrzucany, a skrypt wydawania odmawia bez
// --confirm-adult. Prawdziwy proces serwera i prawdziwe WebSockety.
import assert from "node:assert/strict";
import { execFile, spawn } from "node:child_process";
import test from "node:test";
import { promisify } from "node:util";
import { signSession } from "../src/auth.js";

const execFileAsync = promisify(execFile);
const SECRET = "invite-test-secret-at-least-32-characters!";
const PORT = 18082;

function startServer() {
  return spawn(process.execPath, ["src/index.js"], {
    cwd: new URL("..", import.meta.url).pathname,
    env: {
      ...process.env,
      PORT: String(PORT),
      SESSION_SECRET: SECRET,
      NODE_ENV: "production",
      AGE_VERIFICATION_PROVIDER: "invite",
      ALLOW_DEV_AUTH: "",
    },
    stdio: ["ignore", "pipe", "pipe"],
  });
}

async function waitHealth() {
  const deadline = Date.now() + 5000;
  while (Date.now() < deadline) {
    try {
      const res = await fetch(`http://127.0.0.1:${PORT}/health`);
      if (res.ok) return await res.text();
    } catch { /* jeszcze nie słucha */ }
    await new Promise((r) => setTimeout(r, 50));
  }
  throw new Error("serwer nie wstał");
}

function connect() {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(`ws://127.0.0.1:${PORT}/ws`);
    const queue = [];
    const waiters = [];
    ws.addEventListener("message", (ev) => {
      const text = String(ev.data);
      if (waiters.length) waiters.shift()(text);
      else queue.push(text);
    });
    ws.addEventListener("error", reject);
    ws.addEventListener("open", () =>
      resolve({
        send: (t) => ws.send(t),
        next: () =>
          queue.length
            ? Promise.resolve(queue.shift())
            : Promise.race([
                new Promise((r) => waiters.push(r)),
                new Promise((_, rej) =>
                  setTimeout(() => rej(new Error("timeout")), 3000)
                ),
              ]),
        close: () => ws.close(),
      })
    );
  });
}

const msg = (type, idem, fields = {}, session = "") =>
  [
    `type=${type}`,
    "v=1",
    `idem=${idem}`,
    ...(session ? [`session=${session}`] : []),
    ...Object.entries(fields).map(([k, v]) => `f.${k}=${v}`),
  ].join("\n") + "\n";

test("token zaproszenia wchodzi w produkcji, token bez claimów nie", async (t) => {
  const proc = startServer();
  t.after(() => proc.kill());
  const health = await waitHealth();
  assert.match(health, /status=ok/);

  // Token wydany jak przez issue-token.mjs.
  const invite = signSession("anna", SECRET, 3600, Date.now(), {
    ageVerified: true,
    authMethod: "invite",
  });
  const a = await connect();
  a.send(msg("AUTH", "a1", { token: invite }));
  assert.match(await a.next(), /type=AGE_VERIFIED/);
  a.send(msg("ROOM_JOIN", "a2", { game: "online", maxPlayers: "2" }, "pokoj1"));
  assert.match(await a.next(), /f\.status=joined/);
  a.close();

  // Poprawnie podpisany token, ale bez potwierdzenia właściciela.
  const plain = signSession("ktos", SECRET, 3600);
  const b = await connect();
  b.send(msg("AUTH", "b1", { token: plain }));
  assert.match(await b.next(), /AGE_NOT_VERIFIED/);
  b.close();
});

test("issue-token odmawia bez --confirm-adult i wydaje token z flagą", async () => {
  const cwd = new URL("..", import.meta.url).pathname;
  const env = { ...process.env, SESSION_SECRET: SECRET };
  await assert.rejects(
    execFileAsync(process.execPath, ["scripts/issue-token.mjs", "--account", "anna"], { cwd, env }),
    /--confirm-adult/
  );
  const { stdout } = await execFileAsync(
    process.execPath,
    ["scripts/issue-token.mjs", "--account", "anna", "--days", "30", "--confirm-adult"],
    { cwd, env }
  );
  const token = stdout.trim().split("\n").at(-1);
  assert.match(token, /^[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+$/);
});
