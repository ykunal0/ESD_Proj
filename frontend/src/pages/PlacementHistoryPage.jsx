import { useEffect, useState } from 'react';
import { fetchFilterOptions, fetchHistory } from '../api/placementApi';
import { toApiError } from '../api/client';
import { EMPTY_FILTERS, hasActiveFilters, readFiltersFromUrl, writeFiltersToUrl } from '../utils/filters';
import Avatar from '../components/Avatar';
import FilterBar from '../components/FilterBar';
import HistoryTable from '../components/HistoryTable';
import { IconArrowRight, IconPin } from '../components/Icons';
import OrganisationPanel from '../components/OrganisationPanel';
import SummaryCards from '../components/SummaryCards';
import { EmptyState, ErrorBanner, Loading } from '../components/StatusMessage';

/** ADMIN (Outreach employee): history of all placed/unplaced students with filters. */
export default function PlacementHistoryPage() {
  // Dropdown values
  const [options, setOptions] = useState(null);
  const [optionsError, setOptionsError] = useState(null);
  const [optionsReload, setOptionsReload] = useState(0);

  // History list
  const [filters, setFilters] = useState(() => readFiltersFromUrl());
  const [history, setHistory] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  // Organisation panel: { id, name } or null
  const [selectedOrg, setSelectedOrg] = useState(null);

  useEffect(() => {
    let cancelled = false;
    setOptionsError(null);
    fetchFilterOptions()
      .then((data) => { if (!cancelled) setOptions(data); })
      .catch((err) => { if (!cancelled) setOptionsError(toApiError(err)); });
    return () => { cancelled = true; };
  }, [optionsReload]);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    fetchHistory(filters)
      .then((data) => { if (!cancelled) setHistory(data); })
      .catch((err) => {
        if (!cancelled) {
          setHistory(null);
          setError(toApiError(err));
        }
      })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [filters, reloadKey]);

  const applyFilters = (next) => {
    setFilters(next);
    writeFiltersToUrl(next);
  };

  const changeFilter = (key, value) => {
    const next = { ...filters, [key]: value || null };
    if (key === 'status') {
      next.status = value || 'ALL';
      // Unplaced students have no organisation: the two filters cannot be combined.
      if (value === 'UNPLACED') next.organisationId = null;
    }
    applyFilters(next);
  };

  const resetFilters = () => applyFilters(EMPTY_FILTERS);

  const filteredOrg = filters.organisationId
    ? options?.organisations.find((o) => String(o.id) === String(filters.organisationId))
    : null;

  // A 4xx with filters set is almost always a bad filter (e.g. from an edited URL): offer a reset.
  const filterError = error && hasActiveFilters(filters) && error.status >= 400 && error.status < 500;

  return (
    <main className="page">
      <div className="page-head">
        <h1>Placement history</h1>
        <p className="muted">
          All placed and unplaced students. Filter by status, organisation, graduation year or domain, and
          select an organisation to see its full placement history and the alumni working there now.
        </p>
      </div>

      <ErrorBanner
        error={optionsError && { ...optionsError, message: `Could not load the filter options. ${optionsError.message}` }}
        onRetry={() => setOptionsReload((k) => k + 1)}
      />

      <FilterBar filters={filters} options={options} onChange={changeFilter} onReset={resetFilters} />

      <SummaryCards summary={history} />

      <section className="card" id="students">
        <div className="card-head">
          <div>
            <h2>Students {history && <span className="count">{history.total}</span>}</h2>
            <span className="sub">{loading && history ? 'Updating…' : 'One row per student, newest batch first'}</span>
          </div>
          {filteredOrg && (
            <button type="button" className="btn btn-primary" onClick={() => setSelectedOrg(filteredOrg)}>
              View {filteredOrg.name} history &amp; alumni <IconArrowRight size={16} />
            </button>
          )}
        </div>

        <div className="card-body">
          {loading && !history && !error && <Loading text="Loading placement history…" />}

          {error && (
            <ErrorBanner
              error={error}
              onRetry={filterError ? resetFilters : () => setReloadKey((k) => k + 1)}
              retryLabel={filterError ? 'Reset filters' : 'Retry'}
            />
          )}

          {history && history.rows.length === 0 && (
            <EmptyState title="No students match these filters">
              Try another combination, or reset the filters.
            </EmptyState>
          )}

          {history && history.rows.length > 0 && (
            <div className={loading ? 'is-updating' : undefined}>
              <HistoryTable rows={history.rows} onSelectOrganisation={setSelectedOrg} />
            </div>
          )}
        </div>
      </section>

      {options && (
        <section className="org-section" id="organisations">
          <div className="section-head">
            <h2>Organisations <span className="count">{options.organisations.length}</span></h2>
            <span className="sub">Select one to see all its placement history and the alumni presently working there.</span>
          </div>
          <div className="org-grid">
            {options.organisations.map((o) => (
              <button key={o.id} type="button" className="org-card" onClick={() => setSelectedOrg(o)}>
                <Avatar name={o.name} size="md" square />
                <span className="org-card-text">
                  <span className="strong">{o.name}</span>
                  {o.address && <span className="sub with-icon"><IconPin size={13} /> {o.address}</span>}
                </span>
                <span className="org-card-arrow"><IconArrowRight size={16} /></span>
              </button>
            ))}
          </div>
        </section>
      )}

      {selectedOrg && <OrganisationPanel organisation={selectedOrg} onClose={() => setSelectedOrg(null)} />}
    </main>
  );
}
