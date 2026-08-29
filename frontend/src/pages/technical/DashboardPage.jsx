import { useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import StatCard from '../../components/StatCard.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import * as technicalService from '../../services/technicalService.js';

const NAV_ITEMS = [
  { label: 'Project', to: '/technical/projects' },
  { label: 'Sample of the Project', to: '/technical/samples' },
  { label: 'Project Sample Testing', to: '/technical/testing' },
];

export default function TechnicalDashboardPage() {
  const [counts, setCounts] = useState(null);

  useEffect(() => {
    Promise.all([technicalService.getVisibleProjects(), technicalService.getVisibleSamples()])
      .then(([projects, samples]) => {
        setCounts({
          projects: projects.length,
          samples: samples.length,
          pending: samples.filter((s) => s.status !== 'COMPLETED').length,
        });
      })
      .catch(() => setCounts(null));
  }, []);

  return (
    <DashboardLayout pageTitle="Technical" navItems={NAV_ITEMS} showNotifications>
      <div className="stat-grid">
        <StatCard label="Projects Received" value={counts ? String(counts.projects) : undefined} />
        <StatCard label="Samples" value={counts ? String(counts.samples) : undefined} />
        <StatCard label="Samples Pending Testing" value={counts ? String(counts.pending) : undefined} />
      </div>

      <EmptyState
        title="Log samples once a project's payment is complete"
        description="Projects, their samples, and per-sample tests are managed from the tabs on the left."
      />
    </DashboardLayout>
  );
}
