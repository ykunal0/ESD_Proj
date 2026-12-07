// Placement / application status. The word is always shown, so colour is never the only cue.
const LABELS = {
  PLACED: 'Placed',
  UNPLACED: 'Unplaced',
  APPLIED: 'Applied',
  SELECTED: 'Selected',
  REJECTED: 'Rejected',
};

export default function StatusBadge({ status }) {
  return (
    <span className={`badge badge-${status.toLowerCase()}`}>
      <span className="badge-dot" aria-hidden="true" />
      {LABELS[status] ?? status}
    </span>
  );
}
