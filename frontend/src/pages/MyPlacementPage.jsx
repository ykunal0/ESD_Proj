import { useEffect, useState } from 'react';
import { fetchMyPlacement, fetchOrganisationAlumni, fetchOrganisations } from '../api/placementApi';
import { toApiError } from '../api/client';
import { formatDate } from '../utils/format';
import AlumniTable from '../components/AlumniTable';
import Avatar from '../components/Avatar';
import { IconBriefcase, IconBuilding, IconClock } from '../components/Icons';
import StatusBadge from '../components/StatusBadge';
import { EmptyState, ErrorBanner, Loading } from '../components/StatusMessage';

/** USER (student): own placement status + applications, and alumni working at an organisation (no contacts). */
export default function MyPlacementPage() {
  const [mine, setMine] = useState(null);
  const [mineError, setMineError] = useState(null);
  const [mineReload, setMineReload] = useState(0);

  const [organisations, setOrganisations] = useState(null);
  const [orgsError, setOrgsError] = useState(null);
  const [orgsReload, setOrgsReload] = useState(0);

  const [orgId, setOrgId] = useState('');
  const [alumni, setAlumni] = useState(null);
  const [alumniLoading, setAlumniLoading] = useState(false);
  const [alumniError, setAlumniError] = useState(null);
  const [alumniReload, setAlumniReload] = useState(0);

  useEffect(() => {
    let cancelled = false;
    setMineError(null);
    fetchMyPlacement()
      .then((d) => { if (!cancelled) setMine(d); })
      .catch((err) => { if (!cancelled) setMineError(toApiError(err)); });
    return () => { cancelled = true; };
  }, [mineReload]);

  useEffect(() => {
    let cancelled = false;
    setOrgsError(null);
    fetchOrganisations()
      .then((d) => { if (!cancelled) setOrganisations(d); })
      .catch((err) => { if (!cancelled) setOrgsError(toApiError(err)); });
    return () => { cancelled = true; };
  }, [orgsReload]);

  useEffect(() => {
    if (!orgId) return undefined;
    let cancelled = false;
    setAlumniLoading(true);
    setAlumniError(null);
    fetchOrganisationAlumni(orgId)
      .then((d) => { if (!cancelled) setAlumni(d); })
      .catch((err) => { if (!cancelled) setAlumniError(toApiError(err)); })
      .finally(() => { if (!cancelled) setAlumniLoading(false); });
    return () => { cancelled = true; };
  }, [orgId, alumniReload]);

  const selectOrganisation = (value) => {
    setAlumni(null);
    setAlumniError(null);
    setOrgId(value);
  };

  return (
    <main className="page">
      <div className="page-head">
        <h1>My placement</h1>
        <p className="muted">Your placement status and applications, and the alumni working at each organisation.</p>
      </div>

      <ErrorBanner error={mineError} onRetry={() => setMineReload((k) => k + 1)} />
      {!mine && !mineError && <Loading text="Loading your placement…" />}

      {mine && (
        <section className="card profile-card" id="my-placement">
          <div className="profile-head">
            <Avatar name={mine.name} size="xl" />
            <div className="profile-text">
              <h2>{mine.name}</h2>
              <span className="sub">
                <span className="mono">{mine.rollNumber}</span> · {mine.domain ?? 'No domain'} · Graduating {mine.graduationYear}
              </span>
            </div>
            <StatusBadge status={mine.status} />
          </div>
          {mine.status === 'PLACED' ? (
            <div className="info-tiles">
              <div className="info-tile">
                <span className="info-icon"><IconBuilding /></span>
                <div><span className="info-label">Organisation</span><span className="info-value">{mine.organisationName}</span></div>
              </div>
              <div className="info-tile">
                <span className="info-icon"><IconBriefcase /></span>
                <div><span className="info-label">Profile</span><span className="info-value">{mine.profile}</span></div>
              </div>
              <div className="info-tile">
                <span className="info-icon"><IconClock /></span>
                <div><span className="info-label">Selected on</span><span className="info-value">{formatDate(mine.placedOn)}</span></div>
              </div>
            </div>
          ) : (
            <p className="profile-note">You have not been placed yet. Your applications and their results are listed below.</p>
          )}
        </section>
      )}

      {mine && (
        <section className="card" id="applications">
          <div className="card-head">
            <h2>My applications <span className="count">{mine.applications.length}</span></h2>
          </div>
          <div className="card-body">
            {mine.applications.length === 0 ? (
              <EmptyState title="You have not applied to any offer yet" />
            ) : (
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th scope="col">Organisation</th>
                      <th scope="col">Profile</th>
                      <th scope="col">Result</th>
                      <th scope="col">Applied on</th>
                    </tr>
                  </thead>
                  <tbody>
                    {mine.applications.map((a) => (
                      <tr key={a.applicationId}>
                        <td>
                          <div className="person">
                            <Avatar name={a.organisationName} size="sm" square />
                            <span className="strong">{a.organisationName}</span>
                          </div>
                        </td>
                        <td>{a.profile}</td>
                        <td><StatusBadge status={a.acceptance} /></td>
                        <td className="nowrap">{formatDate(a.date)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </section>
      )}

      <section className="card" id="alumni">
        <div className="card-head">
          <div>
            <h2>Alumni at an organisation</h2>
            <span className="sub">Alumni presently working there. Contact details are visible to the Outreach office only.</span>
          </div>
          <label className="field field-inline">
            <span className="field-label">Organisation</span>
            <select
              className="select"
              value={orgId}
              disabled={!organisations}
              onChange={(e) => selectOrganisation(e.target.value)}
            >
              <option value="">Select an organisation</option>
              {organisations?.map((o) => (
                <option key={o.id} value={o.id}>{o.name}</option>
              ))}
            </select>
          </label>
        </div>
        <div className="card-body">
          <ErrorBanner error={orgsError} onRetry={() => setOrgsReload((k) => k + 1)} />
          {!orgId && !orgsError && <EmptyState title="Choose an organisation to see its alumni" />}
          {orgId && alumniLoading && !alumni && <Loading text="Loading alumni…" />}
          <ErrorBanner error={alumniError} onRetry={() => setAlumniReload((k) => k + 1)} />
          {orgId && alumni && <AlumniTable alumni={alumni} showContacts={false} />}
        </div>
      </section>
    </main>
  );
}
