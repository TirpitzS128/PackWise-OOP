import { UiFormat } from "../ui-format.js";

/**
 * DragDropController — HTML5 drag and drop of item cards between "To pack" and the bags.
 * While an item hovers over a bag it previews where the bag's volume and weight would land.
 * A drop is reported through the onDrop(itemId, targetContainerId) callback.
 */
export class DragDropController {
  #onDrop;
  #bagsById = new Map();
  #dragState = null;

  constructor(onDrop) {
    this.#onDrop = onDrop;
  }

  /** The bags currently on the page, used for the drop preview. */
  setBags(bags) {
    this.#bagsById = new Map(bags.map(bag => [bag.id, bag]));
  }

  /** Makes an item card draggable from the given container. */
  makeDraggable(card, item, sourceId, onStart) {
    card.draggable = true;
    card.addEventListener("dragstart", (e) => {
      onStart?.();
      e.dataTransfer.setData("text/plain", item.id);
      e.dataTransfer.effectAllowed = "move";
      this.#dragState = { item, sourceId };
      document.body.classList.add("is-dragging");
      // Fade the original after the browser has captured the drag image.
      requestAnimationFrame(() => card.classList.add("dragging"));
    });
    card.addEventListener("dragend", () => this.endDrag());
  }

  /** Lets items be dropped into a container element (its data-container-id says which). */
  makeDropZone(zone) {
    zone.addEventListener("dragover", (e) => {
      e.preventDefault();
      if (e.dataTransfer) e.dataTransfer.dropEffect = "move";
      zone.classList.add("drag-over");
      if (!zone.dataset.previewing) {
        zone.dataset.previewing = "1";
        this.#showPreview(zone);
      }
    });
    zone.addEventListener("dragleave", (e) => {
      if (!zone.contains(e.relatedTarget)) {
        zone.classList.remove("drag-over");
        DragDropController.#clearPreview(zone);
      }
    });
    zone.addEventListener("drop", (e) => {
      e.preventDefault();
      zone.classList.remove("drag-over");
      DragDropController.#clearPreview(zone);
      const itemId = e.dataTransfer.getData("text/plain");
      const targetId = zone.dataset.containerId;
      // Dropping back where it came from changes nothing.
      if (this.#dragState && this.#dragState.item.id === itemId && this.#dragState.sourceId === targetId) return;
      if (itemId && targetId) this.#onDrop(itemId, targetId);
    });
  }

  endDrag() {
    this.#dragState = null;
    document.body.classList.remove("is-dragging");
    document.querySelectorAll(".item-card.dragging").forEach(el => el.classList.remove("dragging"));
    document.querySelectorAll(".drag-over").forEach(el => el.classList.remove("drag-over"));
    document.querySelectorAll("[data-previewing]").forEach(zone => DragDropController.#clearPreview(zone));
  }

  #showPreview(zone) {
    const bag = this.#bagsById.get(zone.dataset.containerId);
    if (!bag || !this.#dragState || this.#dragState.sourceId === bag.id) return;
    const item = this.#dragState.item;

    const volNow = Math.min(bag.fillPercentage, 100);
    const volAfterRaw = ((bag.usedVolumeL + item.volumeL) / bag.maxCapacityL) * 100;
    const volAfter = Math.min(volAfterRaw, 100);
    const volStatus = UiFormat.capacityStatus(volAfterRaw);

    const limit = bag.airlineWeightLimitKg;
    const wtAfterKg = bag.totalWeightKg + item.weightKg;
    const wtNow = limit > 0 ? Math.min((bag.totalWeightKg / limit) * 100, 100) : 0;
    const wtAfter = limit > 0 ? Math.min((wtAfterKg / limit) * 100, 100) : 0;
    const wtStatus = limit > 0 && wtAfterKg > limit ? "OVERFLOW" : wtAfter >= 85 ? "TIGHT" : "SAFE";

    const setPreview = (selector, from, to, status) => {
      const el = zone.querySelector(selector);
      if (!el) return;
      el.style.left = `${from}%`;
      el.style.width = `${Math.max(to - from, 0)}%`;
      el.className = `progress-preview ${status}`;
    };
    setPreview(".meter-vol .progress-preview", volNow, volAfter, volStatus);
    setPreview(".meter-wt .progress-preview", wtNow, wtAfter, wtStatus);

    const worst = volStatus === "OVERFLOW" || wtStatus === "OVERFLOW" ? "OVERFLOW"
      : volStatus === "TIGHT" || wtStatus === "TIGHT" ? "TIGHT" : "SAFE";
    const verdict = { OVERFLOW: "Won't fit", TIGHT: "Tight fit", SAFE: "Fits" }[worst];
    const forecast = zone.querySelector(".drop-forecast");
    if (forecast) {
      forecast.className = `drop-forecast ${worst}`;
      forecast.innerHTML = `<strong>${verdict}</strong> · after drop ${(bag.usedVolumeL + item.volumeL).toFixed(1)} / ${bag.maxCapacityL.toFixed(0)} L · ${wtAfterKg.toFixed(1)} / ${limit.toFixed(0)} kg`;
    }
  }

  static #clearPreview(zone) {
    delete zone.dataset.previewing;
    zone.querySelectorAll(".progress-preview").forEach(el => { el.style.width = "0"; });
    const forecast = zone.querySelector(".drop-forecast");
    if (forecast) forecast.className = "drop-forecast";
  }
}
