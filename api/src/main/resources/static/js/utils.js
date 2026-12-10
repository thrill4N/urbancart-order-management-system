export function formatValue(value, type) {
  if (value === null || value === undefined) return "—";
  if (type === "number" || type === "integer") {
    const number = Number(value);
    return Number.isFinite(number)
      ? new Intl.NumberFormat(undefined, { maximumFractionDigits: 2 }).format(number)
      : String(value);
  }
  if (type === "date" || type === "datetime") {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return String(value);
    return type === "date" ? date.toLocaleDateString() : date.toLocaleString();
  }
  return String(value);
}

export function element(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}