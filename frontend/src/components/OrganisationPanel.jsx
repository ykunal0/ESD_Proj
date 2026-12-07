import { useEffect, useState } from 'react';
import { fetchOrganisationHistory } from '../api/placementApi';
import { toApiError } from '../api/client';
import { formatDate, formatGrade } from '../utils/format';
import AlumniTable from './AlumniTable';
import Avatar from './Avatar';
import { IconBriefcase, IconCheck, IconClose, IconList, IconPin, IconUsers } from './Icons';
import StatusBadge from './StatusBadge';
import { EmptyState, ErrorBanner, Loading } from './StatusMessage';

/** Side drawer for the selected organisation: its offers, the full application history, and alumni presently working there. */
export default function OrganisationPanel({ organisation, onClose }) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    fetchOrganisationHistory(organisation.id)
      .then((d) => { if (!cancelled) setData(d); })
      .catch((err) => { if (!cancelled) setError(toApiError(err)); })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [organisation.id, reloadKey]);

  // Escape closes the panel
  useEffect(() => {
    const onKey = (e) => { if (e.key === 'Escape') onClose(); };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose]);

  const org = data?.organisation;
  const name = org?.name ?? organisation.name;
  const selected = data ? data.applications.filter((a) => a.acceptance === 'SELECTED').length : 0;

  return (
    <div className="drawer-backdrop" onMouseDown={(e) => { if (e.target === e.currentTarget) onClose(); }}>
      <div className="drawer" role="dialog" aria-modal="true" aria-labelledby="org-panel-title">
        <div className="drawer-head">
          <Avatar name={name} size="lg" square />
          <div className="drawer-title">
            <span className="eyebrow">Organisation</span>
            <h2 id="org-panel-title">{name}</h2>
            {org?.address && <span className="sub with-icon"><IconPin size={14} /> {org.address}</span>}
          </div>
          <button type="button" className="icon-btn icon-btn-light" onClick={onClose} aria-label="Close">
            <IconClose />
          </button>
        </div>

        <div className="drawer-body">
          {loading && !data && <Loading text="Loading placement history…" />}
          <ErrorBanner error={error} onRetry={() => setReloadKey((k) => k + 1)} />

          {data && (
            <>
              <div className="mini-stats">
                <div className="mini-stat"><IconBriefcase size={16} /><strong>{data.offers.length}</strong> offers</div>
                <div className="mini-stat"><IconList size={16} /><strong>{data.applications.length}</strong> applications</div>
                <div className="mini-stat"><IconCheck size={16} /><strong>{selected}</strong> selected</div>
                <div className="mini-stat"><IconUsers size={16} /><strong>{data.currentAlumni.length}</strong> alumni working here</div>
              </div>

              <section className="section">
                <h3>Offers <span className="count">{data.offers.length}</span></h3>
                {data.offers.length === 0 ? (
                  <EmptyState title="No offers yet">This organisation has not made any campus offers.</EmptyState>
                ) : (
                  <div className="table-wrap">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th scope="col">Profile</th>
                          <th scope="col">Description</th>
                          <th scope="col" className="num">Intake</th>
                          <th scope="col" className="num">Min. grade</th>
                          <th scope="col" className="num">Applied</th>
                          <th scope="col" className="num">Selected</th>
                        </tr>
                      </thead>
                      <tbody>
                        {data.offers.map((o) => (
                          <tr key={o.id}>
                            <td className="strong">{o.profile}</td>
                            <td>{o.description ?? '—'}</td>
                            <td className="num">{o.intake ?? '—'}</td>
                            <td className="num">{formatGrade(o.minimumGrade)}</td>
                            <td className="num">{o.applied}</td>
                            <td className="num">{o.selected}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>

              <section className="section">
                <h3>Placement history <span className="count">{data.applications.length}</span></h3>
                {data.applications.length === 0 ? (
                  <EmptyState title="No applications yet" />
                ) : (
                  <div className="table-wrap">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th scope="col">Student</th>
                          <th scope="col">Domain</th>
                          <th scope="col" className="num">Year</th>
                          <th scope="col">Profile</th>
                          <th scope="col">Result</th>
                          <th scope="col">Date</th>
                        </tr>
                      </thead>
                      <tbody>
                        {data.applications.map((a) => (
                          <tr key={a.applicationId}>
                            <td>
                              <div className="person">
                                <Avatar name={a.name} size="sm" />
                                <div>
                                  <div className="strong">{a.name}</div>
                                  <div className="sub mono">{a.rollNumber}</div>
                                </div>
                              </div>
                            </td>
                            <td>{a.domain ?? '—'}</td>
                            <td className="num">{a.graduationYear}</td>
                            <td>{a.profile}</td>
                            <td><StatusBadge status={a.acceptance} /></td>
                            <td className="nowrap">{formatDate(a.date)}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </section>

              <section className="section">
                <h3>Alumni presently working here <span className="count">{data.currentAlumni.length}</span></h3>
                <AlumniTable alumni={data.currentAlumni} showContacts />
              </section>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
