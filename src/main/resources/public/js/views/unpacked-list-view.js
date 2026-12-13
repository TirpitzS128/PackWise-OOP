import { UiFormat } from "../ui-format.js";

/**
 * UnpackedListView — the "To pack" column: how many recommended items are left,
 * the search box, and the item cards that match the search.
 */
export class UnpackedListView {
  static CONTAINER_ID = "UNPACKED";

  #countLabel;
  #searchInput;
  #dropZone;
  #itemCards;
  #lastTrip = null;
  #lastFindingsByItem = {};

  constructor(dragDrop, itemCards) {
    this.#countLabel = document.getElementById("unpackedCount");
    this.#searchInput = document.getElementById("itemSearchInput");
    this.#dropZone = document.getElementById("unpackedDropZone");
    this.#itemCards = itemCards;
    dragDrop.makeDropZone(this.#dropZone);
    this.#searchInput.addEventListener("input", () => {
      if (this.#lastTrip) this.render(this.#lastTrip, this.#lastFindingsByItem);
    });
  }

  render(trip, findingsByItem) {
    this.#lastTrip = trip;
    this.#lastFindingsByItem = findingsByItem;

    const recommendedLeft = trip.unpackedItems.filter(i => i.recommended).length;
    this.#countLabel.textContent = recommendedLeft === 0
      ? "All recommended items packed"
      : `${recommendedLeft} recommended item${recommendedLeft === 1 ? "" : "s"} left`;

    const query = (this.#searchInput.value || "").trim().toLowerCase();
    const visibleItems = query
      ? trip.unpackedItems.filter(item => UnpackedListView.#matches(item, query))
      : trip.unpackedItems;

    this.#dropZone.innerHTML = "";
    if (trip.unpackedItems.length === 0) {
      this.#dropZone.innerHTML =
        `<div class="empty-drop">${UiFormat.ICONS.check}<span>All items are packed into your luggage!</span></div>`;
    } else if (visibleItems.length === 0) {
      this.#dropZone.innerHTML =
        `<div class="empty-drop"><span>No items match "${UiFormat.escapeHtml(query)}"</span></div>`;
    } else {
      visibleItems.forEach(item => this.#dropZone.appendChild(
        this.#itemCards.create(item, UnpackedListView.CONTAINER_ID, findingsByItem[item.id] || [])));
    }
  }

  static #matches(item, query) {
    const text = [item.name, item.category, ...(item.tags || []).map(t => UiFormat.tagLabel(t))]
      .join(" ").toLowerCase();
    return text.includes(query);
  }
}
