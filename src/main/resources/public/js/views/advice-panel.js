import { UiFormat } from "../ui-format.js";

/**
 * AdvicePanel — the luggage advisor (recommended bag and features) and the travel tips.
 */
export class AdvicePanel {
  #advisoryBox;
  #tipsList;

  constructor() {
    this.#advisoryBox = document.getElementById("advisoryBox");
    this.#tipsList = document.getElementById("tipsList");
  }

  render(advisory) {
    const esc = UiFormat.escapeHtml;
    const featurePills = (advisory.recommendedFeatures || [])
      .map(f => `<span class="tag">${esc(f)}</span>`).join("");
    this.#advisoryBox.innerHTML = `
      <div class="rec-type">${esc(advisory.recommendedBagType)}</div>
      ${featurePills ? `<div class="feature-pills">${featurePills}</div>` : ""}
    `;
    this.#tipsList.innerHTML = (advisory.tips || []).map(t => `<li>${esc(t)}</li>`).join("");
  }
}
