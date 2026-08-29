import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import * as paymentService from '../../services/paymentService.js';
import './AccountsPages.css';

const NAV_ITEMS = [
  { label: 'Project', to: '/accounts/projects' },
  { label: 'Pending Payment', to: '/accounts/pending-payment' },
  { label: 'Complete Payment', to: '/accounts/complete-payment' },
];

// Spec section 16: projects handed over from BD, not yet given an amount
// status. Choosing Pending Amount or Complete Amount moves the project into
// the corresponding list.
export default function AccountsProjectsPage() {
  const [projects, setProjects] = useState(null);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);

  async function load() {
    try {
      setProjects(await paymentService.getIncoming());
    } catch {
      setError('Could not load projects received from Business Development.');
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleSetStatus(id, status) {
    const label = status === 'PENDING' ? 'Pending Amount' : 'Complete Amount';
    if (!window.confirm(`Mark this project's payment as ${label}?`)) return;

    setBusyId(id);
    setError('');
    try {
      await paymentService.setPaymentStatus(id, status);
      await load();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not update the payment status.');
    } finally {
      setBusyId(null);
    }
  }

  return (
    <DashboardLayout pageTitle="Project" navItems={NAV_ITEMS} showNotifications>
      {error && <p className="project-list__error">{error}</p>}

      {projects && projects.length === 0 && (
        <EmptyState
          title="No projects waiting on a payment decision"
          description="Projects appear here once Business Development activates them."
        />
      )}

      {projects && projects.length > 0 && (
        <table className="project-table">
          <thead>
            <tr>
              <th>Project ID</th>
              <th>Client</th>
              <th>Contact</th>
              <th>Email</th>
              <th>Amount Status</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {projects.map((p) => (
              <tr key={p.id}>
                <td className="mono">{p.drecCode}</td>
                <td>{p.clientName}</td>
                <td>{p.clientContact}</td>
                <td>{p.clientEmail}</td>
                <td>
                  <div className="amount-actions">
                    <button
                      className="amount-actions__pending"
                      disabled={busyId === p.id}
                      onClick={() => handleSetStatus(p.id, 'PENDING')}
                    >
                      Pending Amount
                    </button>
                    <button
                      className="amount-actions__complete"
                      disabled={busyId === p.id}
                      onClick={() => handleSetStatus(p.id, 'COMPLETE')}
                    >
                      Complete Amount
                    </button>
                  </div>
                </td>
                <td>
                  <Link className="project-table__link" to={`/accounts/projects/${p.id}`}>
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
