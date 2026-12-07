import { STATUS_OPTIONS, hasActiveFilters } from '../utils/filters';
import { IconFilter, IconReset } from './Icons';

/** status | organisation | year | domain + Reset. Organisation is disabled for "Unplaced". */
export default function FilterBar({ filters, options, onChange, onReset }) {
  const unplaced = filters.status === 'UNPLACED';
  return (
    <section className="toolbar" aria-label="Filters">
      <span className="toolbar-title"><IconFilter size={16} /> Filters</span>

      <label className="field">
        <span className="field-label">Status</span>
        <select className="select" value={filters.status} onChange={(e) => onChange('status', e.target.value)}>
          {STATUS_OPTIONS.map((o) => (
            <option key={o.value} value={o.value}>{o.label}</option>
          ))}
        </select>
      </label>

      <label className="field">
        <span className="field-label">Organisation</span>
        <select
          className="select"
          value={filters.organisationId ?? ''}
          disabled={unplaced || !options}
          title={unplaced ? 'Unplaced students have no organisation' : undefined}
          onChange={(e) => onChange('organisationId', e.target.value)}
        >
          <option value="">All organisations</option>
          {options?.organisations.map((o) => (
            <option key={o.id} value={o.id}>{o.name}</option>
          ))}
        </select>
      </label>

      <label className="field">
        <span className="field-label">Graduation year</span>
        <select
          className="select"
          value={filters.year ?? ''}
          disabled={!options}
          onChange={(e) => onChange('year', e.target.value)}
        >
          <option value="">All years</option>
          {options?.years.map((y) => (
            <option key={y} value={y}>{y}</option>
          ))}
        </select>
      </label>

      <label className="field">
        <span className="field-label">Domain</span>
        <select
          className="select"
          value={filters.domainId ?? ''}
          disabled={!options}
          onChange={(e) => onChange('domainId', e.target.value)}
        >
          <option value="">All domains</option>
          {options?.domains.map((d) => (
            <option key={d.domainId} value={d.domainId}>{d.name}</option>
          ))}
        </select>
      </label>

      <button type="button" className="btn btn-outline" onClick={onReset} disabled={!hasActiveFilters(filters)}>
        <IconReset size={16} /> Reset
      </button>
    </section>
  );
}
