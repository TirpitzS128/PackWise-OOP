import { UiFormat } from "../ui-format.js";

/**
 * ItemCardView — draws one item as a draggable card with its size, tags, any issue mark,
 * and a "…" button that reports onMenu(anchor, item, containerId).
 */
export class ItemCardView {
  #dragDrop;
  #onMenu;
  #onDragStart;

  constructor(dragDrop, onMenu, onDragStart) {
    this.#dragDrop = dragDrop;
    this.#onMenu = onMenu;
    this.#onDragStart = onDragStart;
  }

  create(item, containerId, itemFindings) {
    const esc = UiFormat.escapeHtml;
    const card = document.createElement("div");
    card.className = "item-card";
    this.#dragDrop.makeDraggable(card, item, containerId, this.#onDragStart);

    const liquidText = item.liquidMl > 0 ? ` · ${item.liquidMl} ml` : "";
    const batteryText = item.batteryMah > 0 ? ` · ${item.batteryMah.toLocaleString()} mAh` : "";
    const tagsHtml = (item.tags || [])
      .map(t => `<span class="tag ${t}">${esc(UiFormat.tagLabel(t))}</span>`).join("");

    const worst = UiFormat.worstSeverity(itemFindings);
    if (worst) card.classList.add(`has-${worst}`);
    const issueHtml = worst
      ? `<span class="issue-mark ${worst}" tabindex="0" role="img" aria-label="${esc(UiFormat.severityLabel(worst))}: ${esc(itemFindings.map(f => f.message).join(" "))}" title="${esc(itemFindings.map(f => `${UiFormat.severityLabel(f.severity)} – ${f.category}: ${f.message}`).join("\n"))}">${worst === "TIP" ? "i" : "!"}</span>`
      : "";

    card.innerHTML = `
      <span class="grip" aria-hidden="true">${UiFormat.ICONS.grip}</span>
      <span class="item-icon" aria-hidden="true">${UiFormat.itemIcon(item)}</span>
      <div class="item-main">
        <span class="item-name" title="${esc(item.name)}">${esc(item.name)}</span>
        <div class="item-sub">
          <span class="item-specs">${item.weightKg.toFixed(2)} kg · ${item.volumeL.toFixed(1)} L${liquidText}${batteryText}</span>
          ${tagsHtml}
        </div>
      </div>
      ${issueHtml}
      <button type="button" class="icon-btn menu-btn" aria-haspopup="menu" aria-expanded="false" title="Move, edit or remove" aria-label="Actions for ${esc(item.name)}">${UiFormat.ICONS.more}</button>
    `;

    card.querySelector(".menu-btn").addEventListener("click", (e) => {
      e.stopPropagation();
      this.#onMenu(e.currentTarget, item, containerId);
    });
    return card;
  }
}
