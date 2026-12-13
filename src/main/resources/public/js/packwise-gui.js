import { ItemMenu } from "./item-menu.js";
import { UiFormat } from "./ui-format.js";
import { AddItemForm } from "./views/add-item-form.js";
import { AdvicePanel } from "./views/advice-panel.js";
import { BagColumnView } from "./views/bag-column-view.js";
import { CompliancePanel } from "./views/compliance-panel.js";
import { DragDropController } from "./views/drag-drop-controller.js";
import { ItemCardView } from "./views/item-card-view.js";
import { ReadinessPanel } from "./views/readiness-panel.js";
import { Toast } from "./views/toast.js";
import { TripForm } from "./views/trip-form.js";
import { TripSummaryView } from "./views/trip-summary-view.js";
import { UnpackedListView } from "./views/unpacked-list-view.js";

/**
 * PackWiseGUI — the PackWise webpage as an object (boundary object).
 *
 * Each public method is one use case the Traveler can start; it asks the server through
 * ApiClient and redraws the page with the state that comes back.
 * The page is composed of view objects, each responsible for one part of the page
 * (Single Responsibility); they report user actions back through callbacks to these
 * use-case methods, so no view talks to the server itself.
 */
export class PackWiseGUI {
  static UNPACKED_ID = UnpackedListView.CONTAINER_ID;

  // ---- Collaborators ----
  #api;
  #itemMenu;
  #toast;
  #tripForm;
  #addItemForm;
  #summary;
  #unpackedList;
  #bagsGrid;
  #bagColumns;
  #dragDrop;
  #compliance;
  #advice;
  #readiness;
  #addBagButtons;
  #undoButton;
  #readinessButton;

  // ---- View state ----
  #state = null;

  constructor(api) {
    this.#api = api;
    this.#itemMenu = new ItemMenu();
    this.#toast = new Toast(document.getElementById("toast"));

    this.#tripForm = new TripForm((dest, season, purpose, days, tier) =>
      this.configureTrip(dest, season, purpose, days, tier));
    this.#addItemForm = new AddItemForm((type, name, weightKg, volumeL, liquidMl, batteryMah, tags) =>
      this.addItem(type, name, weightKg, volumeL, liquidMl, batteryMah, tags));

    this.#dragDrop = new DragDropController((itemId, targetId) => this.moveItem(itemId, targetId));
    const itemCards = new ItemCardView(this.#dragDrop,
      (anchor, item, containerId) => this.#openItemMenu(anchor, item, containerId),
      () => this.#itemMenu.close());
    this.#unpackedList = new UnpackedListView(this.#dragDrop, itemCards);
    this.#bagColumns = new BagColumnView(this.#dragDrop, itemCards, bagId => this.removeLuggage(bagId));
    this.#bagsGrid = document.getElementById("bagsGrid");

    this.#summary = new TripSummaryView();
    this.#compliance = new CompliancePanel(() => this.viewComplianceAndTips());
    this.#advice = new AdvicePanel();
    this.#readiness = new ReadinessPanel();

    this.#addBagButtons = document.querySelectorAll("[data-add-bag]");
    this.#undoButton = document.getElementById("undoBtn");
    this.#readinessButton = document.getElementById("checkReadinessBtn");
  }

  /** Opens the page: fills the form options, then shows the current trip and its checks. */
  async start() {
    this.#wireButtons();
    try {
      this.#tripForm.fillOptions(await this.#api.getCatalog());
    } catch (err) {
      this.#toast.show(err.message);
      return;
    }
    if (await this.viewComplianceAndTips()) {
      this.#tripForm.showTrip(this.#state.trip);
    }
  }

  // ======================= Use cases =======================

  /** UC-01 Configure Trip */
  configureTrip(destCode, season, purpose, days, tier) {
    return this.#applyServerState(this.#api.createTrip({
      destinationCode: destCode,
      season,
      purpose,
      durationDays: days,
      airlineTier: tier
    }));
  }

  /** UC-02 Add Item (itemType: GENERAL, LIQUID, BATTERY, FOOD or DOCUMENT) */
  addItem(itemType, name, weightKg, volumeL, liquidMl, batteryMah, tags) {
    return this.#applyServerState(this.#api.addItem({
      itemType,
      name,
      category: itemType === "GENERAL" ? "Custom" : UiFormat.titleCase(itemType),
      weightKg,
      volumeL,
      liquidMl,
      batteryMah,
      tags,
      targetBagId: PackWiseGUI.UNPACKED_ID
    }));
  }

  /** UC-03 Edit Item Size (liquidMl / batteryMah: null keeps the current value) */
  editItemSize(itemId, weightKg, volumeL, liquidMl, batteryMah) {
    return this.#applyServerState(this.#api.updateItem(itemId, { weightKg, volumeL, liquidMl, batteryMah }));
  }

  /** UC-04 Remove Item */
  removeItem(itemId) {
    return this.#applyServerState(this.#api.deleteItem(itemId));
  }

  /** UC-05 Move Item */
  moveItem(itemId, targetContainerId) {
    return this.#applyServerState(this.#api.moveItem(itemId, { targetContainerId }));
  }

  /** UC-06 View Compliance & Tips */
  viewComplianceAndTips() {
    return this.#applyServerState(this.#api.getState());
  }

  /** UC-07 Add Extra Luggage (category: PERSONAL_ITEM, CARRY_ON or CHECKED_BAG) */
  addExtraLuggage(category) {
    return this.#applyServerState(this.#api.addLuggage({ category }));
  }

  /** UC-08 Remove Luggage (its items go back to "To pack") */
  removeLuggage(bagId) {
    return this.#applyServerState(this.#api.deleteLuggage(bagId));
  }

  /** UC-09 Check Departure Readiness */
  async checkReadiness() {
    try {
      this.#readiness.show(await this.#api.checkReadiness());
      return true;
    } catch (err) {
      this.#toast.show(err.message);
      return false;
    }
  }

  /** UC-10 Undo Last Change */
  undo() {
    return this.#applyServerState(this.#api.undo());
  }

  // ======================= Wiring =======================

  #wireButtons() {
    this.#addBagButtons.forEach(btn =>
      btn.addEventListener("click", () => this.addExtraLuggage(btn.dataset.addBag)));
    this.#readinessButton.addEventListener("click", () => this.checkReadiness());
    this.#undoButton.addEventListener("click", () => this.undo());
    // Ctrl+Z / Cmd+Z undoes, except while typing in a field
    document.addEventListener("keydown", (e) => {
      const typing = e.target.closest("input, select, textarea");
      if ((e.ctrlKey || e.metaKey) && !e.shiftKey && e.key.toLowerCase() === "z" && !typing
          && this.#state?.trip.canUndo) {
        e.preventDefault();
        this.undo();
      }
    });
  }

  /**
   * Waits for a server response, stores the new state and redraws the page.
   * Returns true on success; on failure shows the error and keeps the current page.
   */
  async #applyServerState(request) {
    try {
      this.#state = await request;
      this.#readiness.hide();
      this.#render();
      return true;
    } catch (err) {
      this.#toast.show(err.message);
      return false;
    }
  }

  // ======================= Item actions =======================

  #openItemMenu(anchor, item, currentContainerId) {
    const targets = [
      { id: PackWiseGUI.UNPACKED_ID, category: PackWiseGUI.UNPACKED_ID, label: "To pack" },
      ...this.#state.trip.luggageContainers.map(b => ({
        id: b.id,
        category: b.category,
        label: UiFormat.escapeHtml(UiFormat.shortBagName(b))
      }))
    ];

    const entries = [{ type: "label", text: "Move to" }];
    targets
      .filter(target => target.id !== currentContainerId)
      .forEach(target => entries.push({
        type: "action",
        label: target.label,
        leadingHtml: `<span class="dot to-${target.category}" aria-hidden="true"></span>`,
        onSelect: () => this.moveItem(item.id, target.id)
      }));
    entries.push({ type: "separator" });
    entries.push({
      type: "action",
      label: "Edit weight &amp; size",
      leadingHtml: UiFormat.ICONS.edit,
      onSelect: () => this.#promptItemSize(item)
    });
    entries.push({
      type: "action",
      label: "Remove",
      className: "danger",
      leadingHtml: UiFormat.ICONS.remove,
      onSelect: () => this.removeItem(item.id)
    });

    this.#itemMenu.toggle(anchor, entries);
  }

  /** Asks for the new size of an item, then runs the Edit Item Size use case. */
  #promptItemSize(item) {
    const weightText = prompt(`Edit weight (kg) for "${item.name}":`, item.weightKg);
    if (weightText === null) return;
    const volumeText = prompt(`Edit volume (L) for "${item.name}":`, item.volumeL);
    if (volumeText === null) return;

    let liquidMl = null;
    if (item.itemType === "LIQUID") {
      liquidMl = item.liquidMl;
      const liquidText = prompt(`Edit liquid volume (ml) for "${item.name}":`, item.liquidMl);
      if (liquidText !== null) liquidMl = parseInt(liquidText, 10) || 0;
    }

    let batteryMah = null;
    if (item.itemType === "BATTERY") {
      batteryMah = item.batteryMah;
      const mahText = prompt(`Edit battery capacity (mAh) for "${item.name}" (max 27,000 mAh):`, item.batteryMah || 20000);
      if (mahText !== null) batteryMah = parseInt(mahText, 10) || 0;
    }

    const weightKg = parseFloat(weightText);
    const volumeL = parseFloat(volumeText);
    if (Number.isNaN(weightKg) || Number.isNaN(volumeL)) {
      this.#toast.show("Please enter numbers for weight and volume.");
      return;
    }
    this.editItemSize(item.id, weightKg, volumeL, liquidMl, batteryMah);
  }

  // ======================= Rendering =======================

  #render() {
    const { trip, findings, advisory } = this.#state;
    this.#itemMenu.close();
    this.#dragDrop.endDrag();
    this.#dragDrop.setBags(trip.luggageContainers);
    document.body.dataset.season = trip.season;

    const atBagLimit = trip.luggageContainers.length >= trip.maxLuggage;
    this.#addBagButtons.forEach(btn => {
      btn.disabled = atBagLimit;
      btn.title = atBagLimit ? `Maximum of ${trip.maxLuggage} bags per trip reached` : "";
    });
    this.#undoButton.disabled = !trip.canUndo;

    // Index findings by the item / bag they refer to.
    const findingsByItem = {};
    const findingsByBag = {};
    findings.forEach(f => {
      if (f.itemId) (findingsByItem[f.itemId] = findingsByItem[f.itemId] || []).push(f);
      else if (f.bagId) (findingsByBag[f.bagId] = findingsByBag[f.bagId] || []).push(f);
    });

    this.#summary.render(trip);
    this.#unpackedList.render(trip, findingsByItem);
    this.#bagsGrid.innerHTML = "";
    trip.luggageContainers.forEach(bag =>
      this.#bagsGrid.appendChild(this.#bagColumns.create(bag, findingsByBag[bag.id] || [], findingsByItem)));
    this.#advice.render(advisory);
    this.#compliance.render(findings);
  }
}
