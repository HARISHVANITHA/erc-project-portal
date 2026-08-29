import './StatCard.css';

// value is a string on purpose - "—" until the real query exists (Phase 5-7),
// rather than a fabricated number (spec section 50: no mock data).
export default function StatCard({ label, value = '—' }) {
  return (
    <div className="stat-card">
      <div className="stat-card__value">{value}</div>
      <div className="stat-card__label">{label}</div>
    </div>
  );
}
