import { initials } from '../utils/format';

/** Initials in a circle (decorative: the name is always printed next to it). */
export default function Avatar({ name, size = 'md', square = false }) {
  return (
    <span className={`avatar avatar-${size}${square ? ' avatar-square' : ''}`} aria-hidden="true">
      {initials(name)}
    </span>
  );
}
