import { UiFormat } from "../ui-format.js";

/**
 * ReadinessPanel — shows the result of a departure readiness check
 * (ready or not, what must be fixed, and heads-ups) until it is dismissed.
 */
export class ReadinessPanel {
  #panel;

  constructor() {
    this.#panel = document.getElementById("readinessPanel");
  }

  show(report) {
    const esc = UiFormat.escapeHtml;
    const list = (label, lines) => (lines || []).length
      ? `<div class="readiness-label">${label}</div><ul class="readiness-list">${lines.map(l => `<li>${esc(l)}</li>`).join("")}</ul>`
      : "";

    this.#panel.className = `readiness-panel ${report.ready ? "ready" : "not-ready"}`;
    this.#panel.innerHTML = `
      <div class="readiness-head">
        <h3 class="readiness-title">${report.ready ? "✓ Ready to Go!" : "✕ Not Ready Yet"}</h3>
        <button type="button" class="icon-btn" id="closeReadinessBtn" aria-label="Dismiss readiness check">✕</button>
      </div>
      <p class="readiness-meta">${report.packedItemCount} item${report.packedItemCount === 1 ? "" : "s"} packed · ${report.unpackedItemCount} left in To pack</p>
      ${list("Must fix before departure", report.blockers)}
      ${list("Heads up", report.warnings)}
    `;
    this.#panel.querySelector("#closeReadinessBtn").addEventListener("click", () => this.hide());
  }

  hide() {
    this.#panel.classList.add("hidden");
  }
}
