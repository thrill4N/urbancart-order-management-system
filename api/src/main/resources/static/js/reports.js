import { getJson } from "./api.js";
import { renderChart } from "./charts.js";
import { element, formatValue } from "./utils.js";

export async function loadReportCatalog(host, onSelect) {
  const reports = await getJson("/reports");
  host.replaceChildren();
  for (const report of reports) {
    const button = element("button", "report-link", report.title);
    button.type = "button";
    button.dataset.reportId = report.id;
    button.addEventListener("click", () => onSelect(report));
    host.append(button);
  }
  return reports;
}

export function mountReportParameters(form, report, onApply) {
  const parameters = report.params ?? [];
  form.hidden = parameters.length === 0;
  form.replaceChildren();
  if (!parameters.length) return;

  for (const parameter of parameters) {
    const wrapper = element("div", "field");
    const label = element("label", "", parameter.label);
    const input = element("input");
    input.id = `report-param-${parameter.key}`;
    input.name = parameter.key;
    input.type = parameter.type === "number" ? "number" : parameter.type === "date" ? "date" : "text";
    input.required = Boolean(parameter.required);
    label.htmlFor = input.id;
    wrapper.append(label, input);
    form.append(wrapper);
  }
  const submit = element("button", "button button-primary", "Apply filters");
  submit.type = "submit";
  form.append(submit);
  form.onsubmit = (event) => {
    event.preventDefault();
    onApply(new URLSearchParams(new FormData(form)));
  };
}

export function renderReport(host, result) {
  const header = element("div", "report-header");
  header.append(element("h2", "", result.title));
  header.append(element("p", "", result.description));
  host.replaceChildren(header);

  if (result.chart?.type !== "table") renderChart(host, result);
  const summary = element(
    "div",
    "report-meta",
    `${result.meta.rowCount} rows${result.meta.truncated ? " (showing the first 500)" : ""}`,
  );
  host.append(summary);

  if (!result.rows.length) {
    host.append(element("div", "empty-state", "No records match this report."));
    return;
  }
  const wrapper = element("div", "table-wrap");
  const table = element("table");
  const thead = element("thead");
  const headingRow = element("tr");
  for (const column of result.columns) headingRow.append(element("th", "", column.label));
  thead.append(headingRow);
  table.append(thead);

  const tbody = element("tbody");
  for (const row of result.rows) {
    const tr = element("tr");
    for (const column of result.columns) {
      tr.append(element("td", "", formatValue(row[column.key], column.type)));
    }
    tbody.append(tr);
  }
  table.append(tbody);
  wrapper.append(table);
  host.append(wrapper);
}