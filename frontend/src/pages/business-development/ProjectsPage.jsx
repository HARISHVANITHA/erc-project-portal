import { useEffect, useState } from 'react';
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

export default function ProjectsPage() {
  const [forConfirmation, setForConfirmation] = useState(null);
  const [current, setCurrent] = useState(null);
  const [error, setError] = useState('');
  const [activatingId, setActivatingId] = useState(null);

  async function load() {
    try {
      const [pending, active] = await Promise.all([
        projectService.getForConfirmation(),
        projectService.getCurrent(),
      ]);
      setForConfirmation(pending);
      setCurrent(active);
    } catch {
      setError('Could not load projects.');
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleActivate(id) {
    if (!window.confirm('Submit this project to Accounts and Technical?')) return;
    setActivatingId(id);
    try {
      await projectService.activateProject(id);
      await load();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not activate this project.');
    } finally {
      setActivatingId(null);
    }
  }

  return (
    <DashboardLayout pageTitle="Project" navItems={NAV_ITEMS} showNotifications={false}>
      {error && <p className="project-list__error">{error}</p>}

      <section className="project-section">
        <h2 className="project-section__title">For Confirmation</h2>
        {forConfirmation && forConfirmation.length === 0 && (
          <EmptyState
            title="Nothing awaiting final review"
            description="Projects appear here once confirmed from Following Project, before being handed to Accounts and Technical."
          />
        )}
        {forConfirmation && forConfirmation.length > 0 && (
          <table className="project-table">
            <thead>
              <tr>
                <th>Project ID</th>
                <th>Client</th>
                <th>Job Description</th>
                <th>Status</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {forConfirmation.map((p) => (
                <tr key={p.id}>
                  <td className="mono">{p.drecCode}</td>
                  <td>{p.clientName}</td>
                  <td>{p.jobDescriptionLabel}</td>
                  <td>
                    <StatusBadge status={p.status} />
                  </td>
                  <td>
                    <button
                      className="project-table__submit"
                      onClick={() => handleActivate(p.id)}
                      disabled={activatingId === p.id}
                    >
                      {activatingId === p.id ? 'Submitting…' : 'Submit'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <section className="project-section">
        <h2 className="project-section__title">Current Project</h2>
        {current && current.length === 0 && (
          <EmptyState
            title="No active projects yet"
            description="Once submitted for confirmation, projects move here and become visible to Accounts and Technical."
          />
        )}
        {current && current.length > 0 && (
          <table className="project-table">
            <thead>
              <tr>
                <th>Project ID</th>
                <th>Client</th>
                <th>Job Description</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {current.map((p) => (
                <tr key={p.id}>
                  <td className="mono">{p.drecCode}</td>
                  <td>{p.clientName}</td>
                  <td>{p.jobDescriptionLabel}</td>
                  <td>
                    <StatusBadge status={p.status} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </DashboardLayout>
  );
}
