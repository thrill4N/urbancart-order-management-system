import { element } from "./utils.js";

const OPERATORS = [
  ["eq", "Equals"],
  ["contains", "Contains"],
  ["gt", "Greater than"],
  ["gte", "At least"],
  ["lt", "Less than"],
  ["lte", "At most"],
  ["in", "One of"],
];

export function mountFilters(form, table, onApply) {
  const columnField = field("Column");
  const operatorField = field("Match");
  const valueField = field("Value");
  const active = element("div", "active-filters");
  const addButton = element("button", "button button-secondary", "Add filter");
  const submitButton = element("button", "button button-primary", "Apply");
  addButton.type = "button";
  submitButton.type = "submit";

  for (const column of table.columns) {
    const option = element("option", "", column.label);
    option.value = column.key;
    columnField.control.append(option);
  }
  for (const [value, label] of OPERATORS) {
    const option = element("option", "", label);
    option.value = value;
    operatorField.control.append(option);
  }

  const filters = [];
  const redraw = () => {
    active.replaceChildren();
    filters.forEach((filter, index) => {
      const chip = element("span", "filter-chip", `${filter.column} ${filter.operator} ${filter.value}`);
      chip.title = "Activate the filter remove button to remove this condition.";
      const remove = element("button", "button button-secondary", "Remove");
      remove.type = "button";
      remove.setAttribute("aria-label", `Remove filter ${filter.column}`);
      remove.addEventListener("click", () => {
        filters.splice(index, 1);
        redraw();
      });
      chip.append(remove);
      active.append(chip);
    });
  };

  addButton.addEventListener("click", () => {
    const value = valueField.control.value;
    if (!value.trim()) return;
    filters.push({
      column: columnField.control.value,
      operator: operatorField.control.value,
      value,
    });
    valueField.control.value = "";
    redraw();
  });
  form.onsubmit = (event) => {
    event.preventDefault();
    onApply(filters.map((filter) => `${filter.column}:${filter.operator}:${filter.value}`));
  };

  form.replaceChildren(columnField.wrapper, operatorField.wrapper, valueField.wrapper, addButton, submitButton, active);
}

function field(label) {
  const wrapper = element("div", "field");
  const caption = element("label", "", label);
  const control = label === "Value" ? element("input") : element("select");
  if (label === "Value") control.type = "text";
  caption.htmlFor = `filter-${label.toLowerCase()}`;
  control.id = caption.htmlFor;
  wrapper.append(caption, control);
  return { wrapper, control };
}