import { useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import StatCard from '../../components/StatCard.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import * as projectService from '../../services/projectService.js';

const NAV_ITEMS = [
  { label: 'Quotation', to: '/bd/quotation' },
  { label: 'Following Project', to: '/bd/following-projects' },
  { label: 'Project', to: '/bd/projects' },
];

export default function BusinessDevelopmentDashboardPage() {
  const [counts, setCounts] = useState(null);

  useEffect(() => {
    Promise.all([
      projectService.getFollowing(),
      projectService.getForConfirmation(),
      projectService.getCurrent(),
    ])
      .then(([following, forConfirmation, current]) => {
        setCounts({
          following: following.length,
          forConfirmation: forConfirmation.length,
          current: current.length,
        });
      })
      .catch(() => setCounts(null));
  }, []);

  return (
    <DashboardLayout pageTitle="Business Development" navItems={NAV_ITEMS} showNotifications={false}>
      <div className="stat-grid">
        <StatCard label="Following Projects" value={counts ? String(counts.following) : undefined} />
        <StatCard label="Awaiting Confirmation Review" value={counts ? String(counts.forConfirmation) : undefined} />
        <StatCard label="Active Projects" value={counts ? String(counts.current) : undefined} />
      </div>

      <EmptyState
        title="Start with a new quotation"
        description="Every quotation you submit appears automatically in Following Project with a Following Up status."
      />
    </DashboardLayout>
  );
}
