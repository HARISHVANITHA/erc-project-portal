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

export default function PendingPaymentPage() {
  const [projects, setProjects] = useState(null);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  async function load() {
    try {
      setProjects(await paymentService.getPending());
    } catch {
      setError('Could not load pending payments.');
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleComplete(id) {
    if (!window.confirm('Mark this payment as Complete? Technical will be notified.')) return;
    setBusyId(id);
    setError('');
    try {
      await paymentService.setPaymentStatus(id, 'COMPLETE');
      await load();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not update the payment status.');
    } finally {
      setBusyId(null);
    }
  }

  return (
    <DashboardLayout pageTitle="Pending Payment" navItems={NAV_ITEMS} showNotifications>
      {error && <p className="project-list__error">{error}</p>}

      {projects && projects.length === 0 && (
        <EmptyState title="No pending payments" description="Projects with an unpaid amount will appear here." />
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
                  <button
                    className="amount-actions__complete"
                    disabled={busyId === p.id}
                    onClick={() => handleComplete(p.id)}
                  >
                    Mark Complete
                  </button>
                  <Link className="project-table__link" style={{ marginLeft: 10 }} to={`/accounts/projects/${p.id}`}>
                    View →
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
