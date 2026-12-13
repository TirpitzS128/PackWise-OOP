import { UiFormat } from "../ui-format.js";

/**
 * BagColumnView — draws one bag as a column: illustration, name, volume and weight meters,
 * its issues, a remove button (reports onRemove(bagId)) and the item cards packed inside.
 */
export class BagColumnView {
  #dragDrop;
  #itemCards;
  #onRemove;

  constructor(dragDrop, itemCards, onRemove) {
    this.#dragDrop = dragDrop;
    this.#itemCards = itemCards;
    this.#onRemove = onRemove;
  }

  create(bag, bagFindings, findingsByItem) {
    const esc = UiFormat.escapeHtml;
    const unit = document.createElement("section");
    unit.className = `column luggage-unit ${bag.category} ${bag.overflowing ? "overflow" : ""}`;
    unit.dataset.containerId = bag.id;
    this.#dragDrop.makeDropZone(unit);

    const volPct = Math.min(bag.fillPercentage, 100);
    const weightOver = bag.items.length > 0 && bag.totalWeightKg > bag.airlineWeightLimitKg;
    const weightPct = bag.airlineWeightLimitKg > 0
      ? Math.min((bag.totalWeightKg / bag.airlineWeightLimitKg) * 100, 100)
      : 0;
    const weightStatus = weightOver ? "OVERFLOW" : weightPct >= 85 && bag.items.length > 0 ? "TIGHT" : "SAFE";
    const overflowBadge = bag.overflowing ? `<div class="overflow-badge">Risk of Overflow!</div>` : "";

    const bagWorst = UiFormat.worstSeverity(bagFindings);
    const bagIssues = bagWorst
      ? `<span class="bag-issues ${bagWorst}" title="${esc(bagFindings.map(f => `${f.category}: ${f.message}`).join("\n"))}">${bagFindings.length} ${bagFindings.length === 1 ? "issue" : "issues"}</span>`
      : "";

    unit.innerHTML = `
      <div class="column-head">
        <div class="column-title">
          <span class="col-icon bag-figure">${UiFormat.bagSvg(bag)}</span>
          <div class="column-heading">
            <h2>${esc(bag.name)}</h2>
            <p class="column-meta">${esc(bag.dimensions)} · ${bag.cabinBag ? "Cabin bag" : "Checked hold"}</p>
          </div>
          ${bagIssues}
          <button type="button" class="icon-btn remove-bag-btn" title="Remove this bag (packed items return to To pack)" aria-label="Remove ${esc(bag.name)}">${UiFormat.ICONS.remove}</button>
        </div>
        ${overflowBadge}
        <div class="meters">
          ${BagColumnView.#meterHtml("vol", "Volume", `<strong>${bag.usedVolumeL.toFixed(1)}</strong> / ${bag.maxCapacityL.toFixed(0)} L · ${bag.fillPercentage.toFixed(0)}%`, volPct, bag.capacityStatus)}
          ${BagColumnView.#meterHtml("wt", "Weight", `<strong>${bag.totalWeightKg.toFixed(1)}</strong> / ${bag.airlineWeightLimitKg.toFixed(0)} kg`, weightPct, weightStatus, weightOver ? "weight-over" : "")}
        </div>
        <div class="drop-forecast" aria-live="polite"></div>
      </div>
      <div class="luggage-cavity item-list"></div>
    `;

    unit.querySelector(".remove-bag-btn").addEventListener("click", () => this.#onRemove(bag.id));
    const cavity = unit.querySelector(".luggage-cavity");
    if (bag.items.length === 0) {
      cavity.innerHTML = `<div class="empty-drop">${UiFormat.ICONS.drop}<span>Drag items here</span></div>`;
    } else {
      bag.items.forEach(item => cavity.appendChild(this.#itemCards.create(item, bag.id, findingsByItem[item.id] || [])));
    }
    return unit;
  }

  static #meterHtml(kind, label, valueHtml, pct, status, extraClass = "") {
    return `
      <div class="meter meter-${kind}">
        <div class="meter-label">
          <span class="meter-name">${label}</span>
          <span class="meter-value ${extraClass}">${valueHtml}</span>
        </div>
        <div class="progress-track">
          <div class="progress-fill ${status}" style="width:${pct}%"></div>
          <div class="progress-preview"></div>
        </div>
      </div>
    `;
  }
}
