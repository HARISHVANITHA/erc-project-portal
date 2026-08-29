import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import * as projectService from '../../services/projectService.js';
import './ProjectListPage.css';

const NAV_ITEMS = [
  { label: 'Quotation', to: '/bd/quotation' },
  { label: 'Following Project', to: '/bd/following-projects' },
  { label: 'Project', to: '/bd/projects' },
];

export default function FollowingProjectsPage() {
  const [projects, setProjects] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    projectService
      .getFollowing()
      .then(setProjects)
      .catch(() => setError('Could not load Following Project records.'));
  }, []);

  return (
    <DashboardLayout pageTitle="Following Project" navItems={NAV_ITEMS} showNotifications={false}>
      {error && <p className="project-list__error">{error}</p>}

      {projects && projects.length === 0 && (
        <EmptyState
          title="No projects are currently being followed up"
          description="New quotations appear here automatically with a Following Up status."
        />
      )}

      {projects && projects.length > 0 && (
        <table className="project-table">
          <thead>
            <tr>
              <th>Client</th>
              <th>Location</th>
              <th>Job Description</th>
              <th>Status</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {projects.map((p) => (
              <tr key={p.id}>
                <td>{p.clientName}</td>
                <td>{p.clientLocation}</td>
                <td>{p.jobDescriptionLabel}</td>
                <td>
                  <StatusBadge status={p.status} />
                </td>
                <td>
                  <Link className="project-table__link" to={`/bd/following-projects/${p.id}`}>
                    Open →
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
