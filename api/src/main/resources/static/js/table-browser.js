import { getJson } from "./api.js";
import { mountFilters } from "./filters.js";
import { renderReport } from "./reports.js";
import { element } from "./utils.js";

export async function startTableBrowser(elements) {
  const tables = await getJson("/tables");
  elements.tableSelect.replaceChildren();
  tables.forEach((table) => {
    const option = element("option", "", table.title);
    option.value = table.id;
    elements.tableSelect.append(option);
  });

  let page = 0;
  let currentTable = tables[0];
  let filters = [];
  let latestResult = null;
  const setError = (error) => {
    elements.error.hidden = !error;
    elements.error.textContent = error || "";
  };
  const populateSort = () => {
    elements.sort.replaceChildren();
    currentTable.columns.forEach((column) => {
      const option = element("option", "", column.label);
      option.value = column.key;
      elements.sort.append(option);
    });
  };
  const refresh = async () => {
    setError("");
    const query = new URLSearchParams({
      page: String(page),
      size: "25",
      sort: elements.sort.value,
      direction: elements.direction.value,
    });
    filters.forEach((filter) => query.append("filter", filter));
    try {
      latestResult = await getJson(`/tables/${encodeURIComponent(currentTable.id)}?${query}`);
      renderReport(elements.content, latestResult);
      elements.pageLabel.textContent = `Page ${page + 1}`;
      elements.previous.disabled = page === 0;
      elements.next.disabled = !latestResult.meta.truncated;
      elements.exportButton.disabled = false;
      elements.onResult(latestResult);
    } catch (error) {
      latestResult = null;
      elements.content.replaceChildren();
      elements.exportButton.disabled = true;
      setError(error.message);
    }
  };

  const configureTable = () => {
    currentTable = tables.find((table) => table.id === elements.tableSelect.value);
    page = 0;
    filters = [];
    populateSort();
    mountFilters(elements.filterForm, currentTable, (nextFilters) => {
      filters = nextFilters;
      page = 0;
      refresh();
    });
    refresh();
  };
  elements.tableSelect.addEventListener("change", configureTable);
  elements.sort.addEventListener("change", () => { page = 0; refresh(); });
  elements.direction.addEventListener("change", () => { page = 0; refresh(); });
  elements.previous.addEventListener("click", () => { page = Math.max(0, page - 1); refresh(); });
  elements.next.addEventListener("click", () => { page += 1; refresh(); });
  configureTable();
}

export function tableBrowserElements() {
  return {
    tableSelect: document.querySelector("#table-select"),
    sort: document.querySelector("#table-sort"),
    direction: document.querySelector("#table-direction"),
    filterForm: document.querySelector("#filter-form"),
    error: document.querySelector("#table-error"),
    content: document.querySelector("#table-content"),
    previous: document.querySelector("#previous-page"),
    next: document.querySelector("#next-page"),
    pageLabel: document.querySelector("#page-label"),
    exportButton: document.querySelector("#export-button"),
  };
}