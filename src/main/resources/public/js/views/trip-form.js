import { UiFormat } from "../ui-format.js";

/**
 * TripForm — the trip settings bar (destination, season, purpose, days, airline tier).
 * Fills its options from the catalog, shows the active trip's settings, and reports
 * a submit through the onSubmit callback.
 */
export class TripForm {
  #form;
  #destinationSelect;
  #seasonSelect;
  #purposeSelect;
  #durationInput;
  #airlineSelect;

  constructor(onSubmit) {
    this.#form = document.getElementById("tripForm");
    this.#destinationSelect = document.getElementById("destinationSelect");
    this.#seasonSelect = document.getElementById("seasonSelect");
    this.#purposeSelect = document.getElementById("purposeSelect");
    this.#durationInput = document.getElementById("durationInput");
    this.#airlineSelect = document.getElementById("airlineSelect");

    this.#form.addEventListener("submit", (e) => {
      e.preventDefault();
      onSubmit(
        this.#destinationSelect.value,
        this.#seasonSelect.value,
        this.#purposeSelect.value,
        parseInt(this.#durationInput.value, 10) || 5,
        this.#airlineSelect.value
      );
    });
  }

  fillOptions(catalog) {
    TripForm.#populate(this.#destinationSelect, catalog.destinations.map(d => ({ value: d.code, label: d.name })));
    TripForm.#populate(this.#seasonSelect, catalog.seasons.map(s => ({ value: s, label: UiFormat.titleCase(s) })));
    TripForm.#populate(this.#purposeSelect, catalog.purposes.map(p => ({ value: p, label: UiFormat.titleCase(p) })));
    TripForm.#populate(this.#airlineSelect, catalog.airlineTiers.map(a => ({
      value: a.tierCode,
      label: `${a.tierName} (${UiFormat.allowanceSummary(a)})`
    })));
  }

  showTrip(trip) {
    this.#destinationSelect.value = trip.destination.code;
    this.#seasonSelect.value = trip.season;
    this.#purposeSelect.value = trip.purpose;
    this.#durationInput.value = trip.durationDays;
    this.#airlineSelect.value = trip.airlinePolicy.tierCode;
  }

  static #populate(select, options) {
    select.innerHTML = options
      .map(o => `<option value="${UiFormat.escapeHtml(o.value)}">${UiFormat.escapeHtml(o.label)}</option>`)
      .join("");
  }
}
