import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import * as paymentService from '../../services/paymentService.js';
import './AccountsPages.css';

const NAV_ITEMS = [
  { label: 'Project', to: '/accounts/projects' },
  { label: 'Pending Payment', to: '/accounts/pending-payment' },
  { label: 'Complete Payment', to: '/accounts/complete-payment' },
];

export default function CompletePaymentPage() {
  const [projects, setProjects] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    paymentService
      .getComplete()
      .then(setProjects)
      .catch(() => setError('Could not load completed payments.'));
  }, []);

  return (
    <DashboardLayout pageTitle="Complete Payment" navItems={NAV_ITEMS} showNotifications>
      {error && <p className="project-list__error">{error}</p>}

      {projects && projects.length === 0 && (
        <EmptyState title="No completed payments yet" description="Fully paid projects will appear here." />
      )}

      {projects && projects.length > 0 && (
        <table className="project-table">
          <thead>
            <tr>
              <th>Project ID</th>
              <th>Client</th>
              <th>Status</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {projects.map((p) => (
              <tr key={p.id}>
                <td className="mono">{p.drecCode}</td>
                <td>{p.clientName}</td>
                <td>
                  <StatusBadge status={p.paymentStatus} />
                </td>
                <td>
                  <Link className="project-table__link" to={`/accounts/projects/${p.id}`}>
                    View payment details →
                  </Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </DashboardLayout>
  );
}

