import { element } from "./utils.js";

const COLORS = ["#16734f", "#43956e", "#82b99a", "#aacdb8", "#cfdfd4"];

export function renderChart(host, result) {
  if (!result.chart || !["bar", "line"].includes(result.chart.type) || !result.rows.length) return;
  const wrapper = element("div", "chart-wrap");
  const canvas = element("canvas");
  canvas.setAttribute("role", "img");
  canvas.setAttribute("aria-label", `${result.title} chart`);
  wrapper.append(canvas);
  host.append(wrapper);

  const context = canvas.getContext("2d");
  const bounds = canvas.getBoundingClientRect();
  const scale = window.devicePixelRatio || 1;
  canvas.width = Math.max(1, Math.floor(bounds.width * scale));
  canvas.height = Math.max(1, Math.floor(bounds.height * scale));
  context.scale(scale, scale);

  const width = bounds.width;
  const height = bounds.height;
  const padding = { top: 16, right: 18, bottom: 56, left: 54 };
  const chartWidth = width - padding.left - padding.right;
  const chartHeight = height - padding.top - padding.bottom;
  const values = result.rows.map((row) => Number(row[result.chart.y]));
  const max = Math.max(1, ...values.filter(Number.isFinite));
  context.font = "11px system-ui, sans-serif";
  context.strokeStyle = "#e4ebe6";
  context.fillStyle = "#63736a";
  context.textAlign = "right";

  for (let tick = 0; tick <= 4; tick += 1) {
    const y = padding.top + chartHeight * tick / 4;
    context.beginPath();
    context.moveTo(padding.left, y);
    context.lineTo(width - padding.right, y);
    context.stroke();
    context.fillText((max * (4 - tick) / 4).toLocaleString(undefined, { maximumFractionDigits: 1 }), padding.left - 8, y + 4);
  }

  const step = chartWidth / Math.max(1, result.rows.length);
  result.rows.forEach((row, index) => {
    const raw = values[index];
    const value = Number.isFinite(raw) ? Math.max(0, raw) : 0;
    const x = padding.left + step * (index + 0.5);
    const y = padding.top + chartHeight * (1 - value / max);
    if (result.chart.type === "line") {
      if (index > 0) {
        const previousValue = Number.isFinite(values[index - 1]) ? Math.max(0, values[index - 1]) : 0;
        const previousX = padding.left + step * (index - 0.5);
        const previousY = padding.top + chartHeight * (1 - previousValue / max);
        context.strokeStyle = COLORS[0];
        context.lineWidth = 2;
        context.beginPath();
        context.moveTo(previousX, previousY);
        context.lineTo(x, y);
        context.stroke();
      }
      context.fillStyle = COLORS[0];
      context.beginPath();
      context.arc(x, y, 3, 0, Math.PI * 2);
      context.fill();
    } else {
      const barWidth = Math.max(3, Math.min(42, step * 0.62));
      context.fillStyle = COLORS[index % COLORS.length];
      context.fillRect(x - barWidth / 2, y, barWidth, padding.top + chartHeight - y);
    }
    context.save();
    context.translate(x, height - padding.bottom + 12);
    context.rotate(-Math.PI / 5);
    context.textAlign = "right";
    context.fillStyle = "#63736a";
    context.fillText(String(row[result.chart.x] ?? ""), 0, 0, Math.max(45, step * 2));
    context.restore();
  });
}