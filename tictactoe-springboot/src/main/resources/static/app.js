// Thin browser client: all game rules run in Spring Boot (GameController -> Game).
const API = "/api/game";
const CPU_DELAY_MS = 450;

const $ = (id) => document.getElementById(id);
const boardEl = $("board");
let state = null;
let cpuTimer = null;

const svg = {
  X: '<svg viewBox="0 0 100 100" aria-hidden="true"><g stroke="var(--x)" stroke-width="12" stroke-linecap="round"><line x1="22" y1="22" x2="78" y2="78"/><line x1="78" y1="22" x2="22" y2="78"/></g></svg>',
  O: '<svg viewBox="0 0 100 100" aria-hidden="true"><circle cx="50" cy="50" r="30" fill="none" stroke="var(--o)" stroke-width="12"/></svg>',
};

// Build the 9 cells once
for (let i = 0; i < 9; i++) {
  const b = document.createElement("button");
  b.className = "cell";
  b.dataset.index = i;
  b.addEventListener("click", () => call("POST", "/move", { index: i }));
  boardEl.appendChild(b);
}

async function call(method, path = "", body) {
  try {
    const res = await fetch(API + path, {
      method,
      headers: body ? { "Content-Type": "application/json" } : undefined,
      body: body ? JSON.stringify(body) : undefined,
    });
    if (!res.ok && res.status !== 409) throw new Error(res.status);
    $("error").hidden = true;
    render(await res.json());
  } catch (e) {
    console.error(e);
    $("error").hidden = false;
  }
}

function render(next) {
  const prev = state;
  state = next;
  const winLine = next.winningLine || [];

  [...boardEl.children].forEach((cell, i) => {
    const mark = next.board[i];
    const wasEmpty = !prev || !prev.board[i];
    const disabled = !!mark || next.over || next.cpuTurn;
    cell.disabled = disabled;
    cell.className = "cell";
    if (mark) {
      cell.classList.add("mark-" + mark.toLowerCase());
      if (wasEmpty && prev) cell.classList.add("pop");
      if (winLine.includes(i)) cell.classList.add("win");
      cell.innerHTML = svg[mark];
      cell.setAttribute("aria-label", `Cell ${Math.floor(i / 3) + 1}-${(i % 3) + 1}, ${mark}`);
    } else {
      cell.innerHTML = disabled ? "" : `<span class="preview">${svg[next.turn]}</span>`;
      cell.setAttribute("aria-label", `Cell ${Math.floor(i / 3) + 1}-${(i % 3) + 1}`);
    }
  });
  boardEl.classList.toggle("over", next.over);

  const cpu = next.mode === "CPU";
  document.querySelectorAll(".mode button").forEach((b) => b.classList.toggle("active", b.dataset.mode === next.mode));
  $("label-x").textContent = cpu ? "You (X)" : "Player X";
  $("label-o").textContent = cpu ? "CPU (O)" : "Player O";
  $("score-x").querySelector(".value").textContent = next.scores.x;
  $("score-o").querySelector(".value").textContent = next.scores.o;
  $("score-draw").querySelector(".value").textContent = next.scores.draw;
  $("score-x").classList.toggle("active", !next.over && next.turn === "X");
  $("score-o").classList.toggle("active", !next.over && next.turn === "O");

  const status = $("status");
  status.textContent = next.status;
  status.className = "status" + (next.winner ? " " + next.winner.toLowerCase() : "");

  clearTimeout(cpuTimer);
  if (next.cpuTurn) cpuTimer = setTimeout(() => call("POST", "/cpu-move"), CPU_DELAY_MS);
}

document.querySelectorAll(".mode button").forEach((b) =>
  b.addEventListener("click", () => {
    if (state && state.mode !== b.dataset.mode) call("PUT", "/mode", { mode: b.dataset.mode });
  }),
);
$("new-round").addEventListener("click", () => call("POST", "/new-round"));
$("reset").addEventListener("click", () => call("POST", "/reset"));

call("GET");
