const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

/** "2024-11-20" -> "20 Nov 2024"; null -> "—" */
export function formatDate(isoDate) {
  if (!isoDate) return '—';
  const [y, m, d] = String(isoDate).split('-');
  const month = MONTHS[Number(m) - 1];
  return month && d ? `${d.padStart(2, '0')} ${month} ${y}` : isoDate;
}

export function fullName(first, last) {
  return last ? `${first} ${last}` : first;
}

export function formatPercent(value) {
  return `${Number(value ?? 0).toFixed(1)}%`;
}

/** 7 -> "7.00"; null -> "None" (no minimum grade) */
export function formatGrade(value) {
  return value == null ? 'None' : Number(value).toFixed(2);
}

/** "Rohit Verma" -> "RV", "Acme Systems" -> "AS" */
export function initials(name) {
  if (!name) return '?';
  const parts = name.trim().split(/\s+/);
  return ((parts[0]?.[0] ?? '') + (parts.length > 1 ? parts[parts.length - 1][0] : '')).toUpperCase();
}
