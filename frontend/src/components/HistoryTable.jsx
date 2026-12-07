import Avatar from './Avatar';
import StatusBadge from './StatusBadge';
import { formatDate, fullName } from '../utils/format';

/** One row per student. Clicking an organisation opens its placement history. */
export default function HistoryTable({ rows, onSelectOrganisation }) {
  return (
    <div className="table-wrap">
      <table className="data-table">
        <thead>
          <tr>
            <th scope="col">Student</th>
            <th scope="col">Domain</th>
            <th scope="col" className="num">Year</th>
            <th scope="col">Status</th>
            <th scope="col">Organisation</th>
            <th scope="col">Profile</th>
            <th scope="col">Selected on</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((r) => {
            const name = fullName(r.firstName, r.lastName);
            return (
              <tr key={r.studentId}>
                <td>
                  <div className="person">
                    <Avatar name={name} size="sm" />
                    <div>
                      <div className="strong">{name}</div>
                      <div className="sub mono">{r.rollNumber}</div>
                    </div>
                  </div>
                </td>
                <td>{r.program ? `${r.program} ${r.batch}` : '—'}</td>
                <td className="num">{r.graduationYear}</td>
                <td><StatusBadge status={r.status} /></td>
                <td>
                  {r.organisationId ? (
                    <button
                      type="button"
                      className="link-btn"
                      onClick={() => onSelectOrganisation({ id: r.organisationId, name: r.organisationName })}
                    >
                      {r.organisationName}
                    </button>
                  ) : (
                    <span className="muted">—</span>
                  )}
                </td>
                <td>{r.profile ?? <span className="muted">—</span>}</td>
                <td className="nowrap">{formatDate(r.placedOn)}</td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
