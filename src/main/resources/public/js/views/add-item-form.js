/**
 * AddItemForm — the "Add custom item" form. Shows only the fields that matter for the
 * chosen item type and reports a submit through the onSubmit callback, which returns
 * true when the item was added (the form then resets).
 */
export class AddItemForm {
  static PLACEHOLDERS = {
    GENERAL: "e.g. Winter Coat, Sneakers",
    LIQUID: "e.g. Cologne 150ml, Shampoo",
    BATTERY: "e.g. Power Bank, Spare Battery",
    FOOD: "e.g. Beef Jerky, Fresh Fruit",
    DOCUMENT: "e.g. Passport, Visa"
  };

  #form;
  #typeSelect;
  #nameInput;
  #weightInput;
  #volumeInput;
  #liquidMlInput;
  #liquidField;
  #batteryMahInput;
  #batteryField;
  #fragileInput;

  constructor(onSubmit) {
    this.#form = document.getElementById("addItemForm");
    this.#typeSelect = document.getElementById("itemTypeSelect");
    this.#nameInput = document.getElementById("itemName");
    this.#weightInput = document.getElementById("itemWeight");
    this.#volumeInput = document.getElementById("itemVolume");
    this.#liquidMlInput = document.getElementById("itemLiquidMl");
    this.#liquidField = document.getElementById("liquidField");
    this.#batteryMahInput = document.getElementById("itemBatteryMah");
    this.#batteryField = document.getElementById("batteryField");
    this.#fragileInput = document.getElementById("itemFragile");

    this.#typeSelect.addEventListener("change", () => this.#syncTypeFields());
    this.#syncTypeFields();

    this.#form.addEventListener("submit", async (e) => {
      e.preventDefault();
      const type = this.#typeSelect.value;
      const added = await onSubmit(
        type,
        this.#nameInput.value,
        parseFloat(this.#weightInput.value) || 0,
        parseFloat(this.#volumeInput.value) || 0,
        type === "LIQUID" ? (parseInt(this.#liquidMlInput.value, 10) || 0) : 0,
        type === "BATTERY" ? (parseInt(this.#batteryMahInput.value, 10) || 0) : 0,
        this.#fragileInput.checked ? ["FRAGILE"] : []
      );
      if (added) this.reset();
    });
  }

  reset() {
    this.#form.reset();
    this.#weightInput.value = "0.5";
    this.#volumeInput.value = "1.0";
    this.#liquidMlInput.value = "150";
    this.#batteryMahInput.value = "20000";
    this.#syncTypeFields();
  }

  #syncTypeFields() {
    const type = this.#typeSelect.value;
    this.#liquidField.classList.toggle("hidden", type !== "LIQUID");
    this.#batteryField.classList.toggle("hidden", type !== "BATTERY");
    this.#nameInput.placeholder = AddItemForm.PLACEHOLDERS[type] || "Item name";
  }
}
