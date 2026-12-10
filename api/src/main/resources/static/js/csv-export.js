const TEXT_TYPES = new Set(["char", "character", "character varying", "varchar", "text", "bpchar", "string"]);

function safeCell(value, type) {
  const text = value === null || value === undefined ? "" : String(value);
  const isText = TEXT_TYPES.has(String(type).toLowerCase());
  const safe = isText && /^[\u0000-\u0020\uFEFF]*[=+\-@]/.test(text) ? `'${text}` : text;
  return `"${safe.replaceAll('"', '""')}"`;
}

export function exportCsv(result) {
  const header = result.columns.map((column) => safeCell(column.label, "text"));
  const rows = result.rows.map((row) =>
    result.columns.map((column) => safeCell(row[column.key], column.type)).join(","),
  );
  const csv = [header.join(","), ...rows].join("\r\n");
  const url = URL.createObjectURL(new Blob(["\uFEFF", csv], { type: "text/csv;charset=utf-8" }));
  const link = document.createElement("a");
  link.href = url;
  link.download = `${result.id}.csv`;
  link.click();
  window.setTimeout(() => URL.revokeObjectURL(url), 1000);
}