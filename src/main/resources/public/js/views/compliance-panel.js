import { UiFormat } from "../ui-format.js";

/**
 * CompliancePanel — the status pills in the summary bar and the list of compliance
 * findings (most severe first). A click on the pills reports onRefresh().
 */
export class CompliancePanel {
  #summaryPills;
  #findingsList;

  constructor(onRefresh) {
    this.#summaryPills = document.getElementById("checksSummary");
    this.#findingsList = document.getElementById("findingsList");
    this.#summaryPills.addEventListener("click", () => onRefresh());
  }

  render(findings) {
    this.#renderPills(findings);
    this.#renderList(findings);
  }

  #renderPills(findings) {
    const count = sev => findings.filter(f => f.severity === sev).length;
    const blocking = count("PROHIBITED") + count("ERROR");
    const warnings = count("WARNING");
    const tips = count("TIP");
    const plural = (n, word) => `${n} ${word}${n === 1 ? "" : "s"}`;
    const pills = [];
    if (blocking) pills.push(`<span class="status-pill bad">${plural(blocking, "issue")}</span>`);
    if (warnings) pills.push(`<span class="status-pill warn">${plural(warnings, "warning")}</span>`);
    if (tips) pills.push(`<span class="status-pill info">${plural(tips, "reminder")}</span>`);
    if (!pills.length) pills.push(`<span class="status-pill ok">${UiFormat.ICONS.check} All checks pass</span>`);
    this.#summaryPills.innerHTML = pills.join("");
  }

  #renderList(findings) {
    const esc = UiFormat.escapeHtml;
    if (findings.length === 0) {
      this.#findingsList.innerHTML =
        `<div class="finding-ok">${UiFormat.ICONS.check}<span>All packed bags pass current airline, security, and customs checks!</span></div>`;
      return;
    }
    const rank = UiFormat.SEVERITY_RANK;
    const sorted = [...findings].sort((a, b) => (rank[b.severity] || 0) - (rank[a.severity] || 0));
    this.#findingsList.innerHTML = sorted.map(f => `
      <div class="finding ${f.severity}">
        <div class="finding-head">
          <span class="sev">${esc(UiFormat.severityLabel(f.severity))}</span>
          <span class="finding-cat">${esc(f.category)}</span>
        </div>
        <div>${esc(f.message)}</div>
      </div>
    `).join("");
  }
}
