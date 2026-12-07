import { formatDate } from '../utils/format';
import Avatar from './Avatar';
import { EmptyState } from './StatusMessage';

/** Alumni presently working at an organisation. Contact columns only when the API sent them (admin). */
export default function AlumniTable({ alumni, showContacts }) {
  if (alumni.length === 0) {
    return (
      <EmptyState title="No alumni working here right now">
        Alumni who have left this organisation are not listed.
      </EmptyState>
    );
  }
  return (
    <div className="table-wrap">
      <table className="data-table">
        <thead>
          <tr>
            <th scope="col">Alumnus</th>
            <th scope="col">Batch</th>
            <th scope="col">Position</th>
            <th scope="col">Working since</th>
            {showContacts && <th scope="col">Email</th>}
            {showContacts && <th scope="col">Phone</th>}
          </tr>
        </thead>
        <tbody>
          {alumni.map((a) => (
            <tr key={a.alumniId}>
              <td>
                <div className="person">
                  <Avatar name={a.name} size="sm" />
                  <div>
                    <div className="strong">{a.name}</div>
                    <div className="sub mono">{a.rollNumber}</div>
                  </div>
                </div>
              </td>
              <td>
                <div>{a.domain ?? '—'}</div>
                <div className="sub">Graduated {a.graduationYear}</div>
              </td>
              <td>{a.position}</td>
              <td className="nowrap">{formatDate(a.joiningDate)}</td>
              {showContacts && <td>{a.email ? <a href={`mailto:${a.email}`}>{a.email}</a> : '—'}</td>}
              {showContacts && <td className="mono nowrap">{a.contactNumber ?? '—'}</td>}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
