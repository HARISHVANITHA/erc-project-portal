import { useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import StatCard from '../../components/StatCard.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import * as paymentService from '../../services/paymentService.js';

const NAV_ITEMS = [
  { label: 'Project', to: '/accounts/projects' },
  { label: 'Pending Payment', to: '/accounts/pending-payment' },
  { label: 'Complete Payment', to: '/accounts/complete-payment' },
];

export default function AccountsDashboardPage() {
  const [counts, setCounts] = useState(null);

  useEffect(() => {
    Promise.all([paymentService.getIncoming(), paymentService.getPending(), paymentService.getComplete()])
      .then(([incoming, pending, complete]) => {
        setCounts({ incoming: incoming.length, pending: pending.length, complete: complete.length });
      })
      .catch(() => setCounts(null));
  }, []);

  return (
    <DashboardLayout pageTitle="Accounts" navItems={NAV_ITEMS} showNotifications>
      <div className="stat-grid">
        <StatCard label="Projects Received" value={counts ? String(counts.incoming) : undefined} />
        <StatCard label="Pending Payments" value={counts ? String(counts.pending) : undefined} />
        <StatCard label="Completed Payments" value={counts ? String(counts.complete) : undefined} />
      </div>

      <EmptyState
        title="Review incoming projects"
        description="Projects activated by Business Development appear under Project, ready for a Pending or Complete amount decision."
      />
    </DashboardLayout>
  );
}
