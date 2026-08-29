import { useCallback, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import * as projectService from '../../services/projectService.js';
import * as documentService from '../../services/documentService.js';
import * as auditLogService from '../../services/auditLogService.js';
import './FollowingProjectDetailPage.css';

const NAV_ITEMS = [
  { label: 'Quotation', to: '/bd/quotation' },
  { label: 'Following Project', to: '/bd/following-projects' },
  { label: 'Project', to: '/bd/projects' },
];

export default function FollowingProjectDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [project, setProject] = useState(null);
  const [followUps, setFollowUps] = useState([]);
  const [auditLog, setAuditLog] = useState([]);
  const [loadError, setLoadError] = useState('');

  const [followUpDate, setFollowUpDate] = useState('');
  const [reason, setReason] = useState('');
  const [formError, setFormError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [actionError, setActionError] = useState('');

  const load = useCallback(async () => {
    try {
      const [detail, history, activity] = await Promise.all([
        projectService.getProjectDetail(id),
        projectService.getFollowUps(id),
        auditLogService.getAuditLog(id),
      ]);
      setProject(detail);
      setFollowUps(history);
      setAuditLog(activity);
    } catch {
      setLoadError('Could not load this project.');
    }
  }, [id]);

  useEffect(() => {
    load();
  }, [load]);

  async function handleAddFollowUp(e) {
    e.preventDefault();
    setFormError('');
    if (!followUpDate || !reason.trim()) {
      setFormError('Both a follow-up date and a reason are required.');
      return;
    }

    setSubmitting(true);
    try {
      const updated = await projectService.addFollowUp(id, followUpDate, reason.trim());
      setFollowUps(updated);
      setFollowUpDate('');
      setReason('');
    } catch (err) {
      setFormError(err.response?.data?.message || 'Could not save the follow-up.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleStatusChange(status) {
    setActionError('');
    const confirmMessage =
      status === 'CLOSED'
        ? 'Mark this project as Closed? It will move out of Following Project.'
        : 'Confirm this project? A DREC project ID will be generated and it will move to Project.';
    if (!window.confirm(confirmMessage)) return;

    try {
      await projectService.changeStatus(id, status);
      navigate(status === 'CLOSED' ? '/bd/following-projects' : '/bd/projects');
    } catch (err) {
      setActionError(err.response?.data?.message || 'Could not update the project status.');
    }
  }

  if (loadError) {
    return (
      <DashboardLayout pageTitle="Following Project" navItems={NAV_ITEMS} showNotifications={false}>
        <p className="project-list__error">{loadError}</p>
      </DashboardLayout>
    );
  }

  if (!project) {
    return (
      <DashboardLayout pageTitle="Following Project" navItems={NAV_ITEMS} showNotifications={false}>
        <p>Loading…</p>
      </DashboardLayout>
    );
  }

  const isFollowingUp = project.status === 'FOLLOWING_UP';

  return (
    <DashboardLayout pageTitle={project.clientName} navItems={NAV_ITEMS} showNotifications={false}>
      <div className="detail-header">
        <StatusBadge status={project.status} />
        <span className="detail-header__meta">
          {project.clientLocation} · {project.jobDescriptionLabel}
        </span>
      </div>

      <div className="detail-grid">
        <section className="detail-card">
          <h3>Client Details</h3>
          <dl>
            <dt>Email</dt>
            <dd>{project.clientEmail}</dd>
            <dt>Contact</dt>
            <dd>{project.clientContact}</dd>
            <dt>Job Description</dt>
            <dd>{project.jobDescriptionLabel}</dd>
          </dl>
          {project.documentId && (
            <button
              className="doc-link"
              onClick={() => documentService.viewDocument(project.documentId)}
            >
              View Quotation PDF →
            </button>
          )}
        </section>

        <section className="detail-card">
          <h3>Follow-up History</h3>
          {followUps.length === 0 && <p className="detail-card__empty">No follow-ups recorded yet.</p>}
          <ul className="followup-list">
            {followUps.map((f) => (
              <li key={f.id}>
                <div className="followup-list__date">{f.followUpDate}</div>
                <div className="followup-list__reason">{f.reason}</div>
                <div className="followup-list__meta">{f.employeeName}</div>
              </li>
            ))}
          </ul>

          {isFollowingUp && (
            <form className="followup-form" onSubmit={handleAddFollowUp}>
              <div className="followup-form__row">
                <input
                  type="date"
                  value={followUpDate}
                  onChange={(e) => setFollowUpDate(e.target.value)}
                  disabled={submitting}
                />
                <input
                  type="text"
                  placeholder="Follow-up reason / note"
                  value={reason}
                  onChange={(e) => setReason(e.target.value)}
                  disabled={submitting}
                />
                <button type="submit" disabled={submitting}>
                  {submitting ? 'Saving…' : 'Add Follow-up'}
                </button>
              </div>
              {formError && <p className="followup-form__error">{formError}</p>}
            </form>
          )}
        </section>
      </div>

      {auditLog.length > 0 && (
        <section className="detail-card" style={{ marginTop: 20 }}>
          <h3>Activity History</h3>
          <ul className="followup-list">
            {auditLog.map((a) => (
              <li key={a.id}>
                <div className="followup-list__date">{new Date(a.createdAt).toLocaleString()}</div>
                <div className="followup-list__reason">{auditLogService.formatAuditEntry(a)}</div>
                <div className="followup-list__meta">{a.employeeName}</div>
              </li>
            ))}
          </ul>
        </section>
      )}

      {isFollowingUp && (
        <div className="detail-actions">
          {actionError && <p className="followup-form__error">{actionError}</p>}
          <button className="detail-actions__close" onClick={() => handleStatusChange('CLOSED')}>
            Mark as Closed
          </button>
          <button className="detail-actions__confirm" onClick={() => handleStatusChange('CONFIRMED')}>
            Confirm Project
          </button>
        </div>
      )}
    </DashboardLayout>
  );
}
