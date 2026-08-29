import './StatusBadge.css';

// Consistent status color/label mapping across the whole app (spec section
// 31). "tone" groups statuses by what they mean, not which exact enum value
// they are, so BD's CONFIRMED and Technical's IN_TESTING can share a look
// where that's semantically right.
const STATUS_CONFIG = {
  FOLLOWING_UP: { label: 'Following Up', tone: 'ochre' },
  CLOSED: { label: 'Closed', tone: 'rust' },
  CONFIRMED: { label: 'Confirmed', tone: 'moss' },
  ACTIVE: { label: 'Active Project', tone: 'moss' },
  PENDING: { label: 'Pending', tone: 'ochre' },
  COMPLETE: { label: 'Complete', tone: 'moss' },
  IN_TESTING: { label: 'In Testing', tone: 'survey' },
  IN_PROGRESS: { label: 'In Progress', tone: 'survey' },
  COMPLETED: { label: 'Completed', tone: 'moss' },
};

export default function StatusBadge({ status }) {
  const config = STATUS_CONFIG[status] || { label: status, tone: 'survey' };
  return <span className={`status-badge status-badge--${config.tone}`}>{config.label}</span>;
}
