/**
 * Toast — a short message at the bottom of the page that hides itself.
 */
export class Toast {
  static DISPLAY_MS = 3200;

  #element;
  #timer = null;

  constructor(element) {
    this.#element = element;
  }

  show(message) {
    this.#element.textContent = message;
    this.#element.classList.remove("hidden");
    clearTimeout(this.#timer);
    this.#timer = setTimeout(() => this.#element.classList.add("hidden"), Toast.DISPLAY_MS);
  }
}
