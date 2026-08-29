import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import * as technicalService from '../../services/technicalService.js';
import './TechnicalPages.css';

const NAV_ITEMS = [
  { label: 'Project', to: '/technical/projects' },
  { label: 'Sample of the Project', to: '/technical/samples' },
  { label: 'Project Sample Testing', to: '/technical/testing' },
];

export default function SamplesPage() {
  const [samples, setSamples] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    technicalService
      .getVisibleSamples()
      .then(setSamples)
      .catch(() => setError('Could not load samples.'));
  }, []);

  return (
    <DashboardLayout pageTitle="Sample of the Project" navItems={NAV_ITEMS} showNotifications>
      {error && <p className="project-list__error">{error}</p>}

      {samples && samples.length === 0 && (
        <EmptyState
          title="No samples logged yet"
          description="Open a project from the Project tab to log its first sample."
        />
      )}

      {samples && samples.length > 0 && (
        <table className="project-table">
          <thead>
            <tr>
              <th>Sample</th>
              <th>Project</th>
              <th>Client</th>
              <th>Status</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {samples.map((s) => (
              <tr key={s.id}>
                <td className="mono">{s.sampleCode}</td>
                <td className="mono">{s.projectDrecCode}</td>
                <td>{s.clientName}</td>
                <td>
                  <StatusBadge status={s.status} />
                </td>
                <td>
                  <Link className="project-table__link" to={`/technical/testing?sample=${s.id}`}>
                    Manage Tests →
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
