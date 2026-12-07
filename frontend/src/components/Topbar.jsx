import Avatar from './Avatar';
import { IconChevron, IconLogout } from './Icons';

/** App header: brand + breadcrumb on the left, signed-in user and Log out on the right. */
export default function Topbar({ user, page, onLogout }) {
  return (
    <header className="topbar">
      <div className="topbar-brand">
        <span className="brand-mark" aria-hidden="true">AE</span>
        <div>
          <div className="brand-title">Academic ERP</div>
          <div className="breadcrumb">
            <span>Alumni &amp; Placement</span>
            <IconChevron size={13} />
            <span className="breadcrumb-current">{page}</span>
          </div>
        </div>
      </div>

      <div className="topbar-user">
        <span className={`role-badge role-${user.role.toLowerCase()}`}>
          {user.role === 'ADMIN' ? 'Outreach · Admin' : 'Student'}
        </span>
        <div className="user-info">
          <span className="user-name">{user.name}</span>
          <span className="user-email">{user.email}</span>
        </div>
        <Avatar name={user.name} />
        <button type="button" className="btn btn-small" onClick={onLogout}>
          <IconLogout size={15} /> Log out
        </button>
      </div>
    </header>
  );
}
