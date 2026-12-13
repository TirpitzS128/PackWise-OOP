import { UiFormat } from "../ui-format.js";

/**
 * TripSummaryView — the summary bar (destination, season, purpose, days, airline tier),
 * the totals badge (what the traveler plans to bring) and the extra-luggage warning banner.
 */
export class TripSummaryView {
  #factsBox;
  #totalsBadge;
  #overAllowanceBanner;

  constructor() {
    this.#factsBox = document.getElementById("airlineBanner");
    this.#totalsBadge = document.getElementById("totalsBadge");
    this.#overAllowanceBanner = document.getElementById("overAllowanceBanner");
  }

  render(trip) {
    const esc = UiFormat.escapeHtml;
    this.#totalsBadge.textContent =
      `${trip.plannedWeightKg.toFixed(1)} kg · ${trip.plannedVolumeL.toFixed(1)} L`;

    const policy = trip.airlinePolicy;
    this.#factsBox.innerHTML = `
      <dl class="summary-facts">
        <div><dt>Destination</dt><dd>${esc(trip.destination.name)}</dd></div>
        <div><dt>Season</dt><dd>${esc(UiFormat.titleCase(trip.season))}</dd></div>
        <div><dt>Purpose</dt><dd>${esc(UiFormat.titleCase(trip.purpose))}</dd></div>
        <div><dt>Duration</dt><dd>${trip.durationDays} day${trip.durationDays === 1 ? "" : "s"}</dd></div>
        <div class="fact-policy"><dt>${esc(policy.tierName)}</dt><dd>${esc(policy.description)}</dd></div>
      </dl>
    `;

    this.#overAllowanceBanner.classList.toggle("hidden", !trip.aboveAllowedAmount);
    this.#overAllowanceBanner.textContent = trip.aboveAllowedAmount
      ? `Warning: You are carrying above the normally allowed amount for ${policy.tierName} (${UiFormat.allowanceSummary(policy)}). Extra baggage fees may apply.`
      : "";
  }
}
