import { getJson } from "./api.js";
import { exportCsv } from "./csv-export.js";
import { loadReportCatalog, mountReportParameters, renderReport } from "./reports.js";
import { startTableBrowser, tableBrowserElements } from "./table-browser.js";

export async function startDashboard() {
  const reportNavigation = document.querySelector("#report-navigation");
  const reportContent = document.querySelector("#report-content");
  const reportError = document.querySelector("#report-error");
  const reportFilterForm = document.querySelector("#report-filter-form");
  const pageTitle = document.querySelector("#page-title");
  const pageDescription = document.querySelector("#page-description");
  const connection = document.querySelector("#connection-state");
  const exportButton = document.querySelector("#export-button");
  const reportView = document.querySelector("#report-view");
  const tableView = document.querySelector("#table-view");
  const reportsTab = document.querySelector("#reports-tab");
  const tablesTab = document.querySelector("#tables-tab");
  let currentResult = null;

  const showError = (error) => {
    reportError.hidden = !error;
    reportError.textContent = error || "";
    connection.textContent = error ? "Unavailable" : "Connected";
    connection.classList.toggle("is-error", Boolean(error));
  };
  const showReport = async (report) => {
    reportNavigation.querySelectorAll(".report-link").forEach((button) => {
      button.classList.toggle("is-active", button.dataset.reportId === report.id);
    });
    reportError.hidden = true;
    pageTitle.textContent = report.title;
    pageDescription.textContent = report.description;
    const load = async (query = new URLSearchParams()) => {
      try {
        const suffix = query.toString();
        currentResult = await getJson(
          `/reports/${encodeURIComponent(report.id)}${suffix ? `?${suffix}` : ""}`,
        );
        renderReport(reportContent, currentResult);
        exportButton.disabled = false;
        showError("");
      } catch (error) {
        currentResult = null;
        reportContent.replaceChildren();
        exportButton.disabled = true;
        showError(error.message);
      }
    };
    mountReportParameters(reportFilterForm, report, load);
    await load();
  };
  const activate = (tab) => {
    const showTables = tab === "tables";
    reportView.hidden = showTables;
    tableView.hidden = !showTables;
    reportsTab.classList.toggle("is-active", !showTables);
    tablesTab.classList.toggle("is-active", showTables);
    if (showTables) exportButton.disabled = true;
  };
  exportButton.addEventListener("click", () => {
    if (currentResult) exportCsv(currentResult);
  });
  reportsTab.addEventListener("click", () => activate("reports"));
  tablesTab.addEventListener("click", () => activate("tables"));

  try {
    const reports = await loadReportCatalog(reportNavigation, showReport);
    connection.textContent = "Connected";
    const defaultReport = reports.find((report) => report.id === "orders-by-status") ?? reports[0];
    if (defaultReport) await showReport(defaultReport);
  } catch (error) {
    showError(error.message);
    reportContent.replaceChildren();
  }

  try {
    await startTableBrowser({
      ...tableBrowserElements(),
      onResult: (result) => { currentResult = result; },
    });
  } catch (error) {
    const tableError = document.querySelector("#table-error");
    tableError.hidden = false;
    tableError.textContent = error.message;
  }
}