import { apiGet, apiPost } from './client';
import { toQuery } from '../utils/filters';

export const fetchMe = () => apiGet('/me');

export const fetchFilterOptions = () => apiGet('/placement-history/filters');

/** Empty filters are left out, so "All" sends no parameter at all. */
export const fetchHistory = (filters) => {
  const query = toQuery(filters);
  return apiGet(`/placement-history${query ? `?${query}` : ''}`);
};

export const fetchOrganisations = () => apiGet('/organisations');

export const fetchOrganisationHistory = (id) =>
  apiGet(`/organisations/${encodeURIComponent(id)}/history`);

export const fetchOrganisationAlumni = (id) =>
  apiGet(`/organisations/${encodeURIComponent(id)}/alumni`);

export const fetchMyPlacement = () => apiGet('/me/placement');

export const logout = () => apiPost('/logout');
