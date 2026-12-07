import { formatPercent } from '../utils/format';

/** KPI row for the current filters: total | placed | unplaced | placement rate. Coloured top border = tile identity. */
export default function SummaryCards({ summary }) {
  const percent = summary?.placementPercent ?? 0;
  const value = (v) => (summary ? v : '–');
  return (
    <section className="kpi-row" aria-label="Summary for the current filters">
      <div className="kpi kpi-total">
        <span className="kpi-label">Students</span>
        <span className="kpi-value">{value(summary?.total)}</span>
        <span className="kpi-foot">Matching the filters</span>
      </div>
      <div className="kpi kpi-placed">
        <span className="kpi-label">Placed</span>
        <span className="kpi-value">{value(summary?.placed)}</span>
        <span className="kpi-foot">With a final offer</span>
      </div>
      <div className="kpi kpi-unplaced">
        <span className="kpi-label">Unplaced</span>
        <span className="kpi-value">{value(summary?.unplaced)}</span>
        <span className="kpi-foot">No offer accepted yet</span>
      </div>
      <div className="kpi kpi-rate">
        <span className="kpi-label">Placement rate</span>
        <span className="kpi-value">{summary ? formatPercent(percent) : '–'}</span>
        <div
          className="meter"
          role="meter"
          aria-label="Placement rate"
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={percent}
        >
          <span className="meter-fill" style={{ width: `${Math.min(100, Math.max(0, percent))}%` }} />
        </div>
      </div>
    </section>
  );
}
