// History filters <-> URL query string, so a filtered view survives a refresh and can be shared.
// Values are kept as strings (that is what <select> and the URL give us).

export const STATUS_OPTIONS = [
  { value: 'ALL', label: 'All students' },
  { value: 'PLACED', label: 'Placed' },
  { value: 'UNPLACED', label: 'Unplaced' },
];

const KEYS = ['status', 'organisationId', 'year', 'domainId'];

export const EMPTY_FILTERS = { status: 'ALL', organisationId: null, year: null, domainId: null };

export function readFiltersFromUrl() {
  const params = new URLSearchParams(window.location.search);
  const filters = { ...EMPTY_FILTERS };
  for (const key of KEYS) {
    const value = params.get(key);
    if (value) filters[key] = value;
  }
  return filters;
}

/** Skips empty values and the default status, e.g. {status:'PLACED', year:'2025'} -> "status=PLACED&year=2025". */
export function toQuery(filters) {
  const params = new URLSearchParams();
  for (const key of KEYS) {
    const value = filters[key];
    if (value && !(key === 'status' && value === 'ALL')) params.set(key, value);
  }
  return params.toString();
}

export function writeFiltersToUrl(filters) {
  const query = toQuery(filters);
  window.history.replaceState(null, '', query ? `/?${query}` : '/');
}

export function hasActiveFilters(filters) {
  return toQuery(filters) !== '';
}
