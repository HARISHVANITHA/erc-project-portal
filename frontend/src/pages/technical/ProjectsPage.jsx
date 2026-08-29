import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import * as technicalService from '../../services/technicalService.js';
import './TechnicalPages.css';

const NAV_ITEMS = [
  { label: 'Project', to: '/technical/projects' },
  { label: 'Sample of the Project', to: '/technical/samples' },
  { label: 'Project Sample Testing', to: '/technical/testing' },
];

// No payment field is fetched, stored, or rendered anywhere on this page -
// a project simply appears here once Accounts completes payment, per the
// approved access-control requirement.
export default function TechnicalProjectsPage() {
  const [projects, setProjects] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    technicalService
      .getVisibleProjects()
      .then(setProjects)
      .catch(() => setError('Could not load projects.'));
  }, []);

  return (
    <DashboardLayout pageTitle="Project" navItems={NAV_ITEMS} showNotifications>
      {error && <p className="project-list__error">{error}</p>}

      {projects && projects.length === 0 && (
        <EmptyState
          title="No projects available yet"
          description="Projects appear here once Business Development has activated them and Accounts has completed payment."
        />
      )}

      {projects && projects.length > 0 && (
        <table className="project-table">
          <thead>
            <tr>
              <th>Project ID</th>
              <th>Client</th>
              <th>Location</th>
              <th>Job Description</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {projects.map((p) => (
              <tr key={p.id}>
                <td className="mono">{p.drecCode}</td>
                <td>{p.clientName}</td>
                <td>{p.clientLocation}</td>
                <td>{p.jobDescriptionLabel}</td>
                <td>
                  <Link className="project-table__link" to={`/technical/projects/${p.id}`}>
                    Manage Samples →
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
