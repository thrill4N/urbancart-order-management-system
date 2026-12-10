const API_ROOT = "/api/v1";

export async function getJson(path) {
  const response = await fetch(`${API_ROOT}${path}`, {
    headers: { Accept: "application/json" },
    credentials: "same-origin",
  });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const problem = await response.json();
      if (typeof problem.detail === "string") message = problem.detail;
    } catch {
      // Keep the status-only message when the server does not return problem JSON.
    }
    throw new Error(message);
  }
  return response.json();
}