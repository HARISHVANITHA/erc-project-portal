import { useCallback, useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import * as projectService from '../../services/projectService.js';
import * as paymentService from '../../services/paymentService.js';
import * as documentService from '../../services/documentService.js';
import * as auditLogService from '../../services/auditLogService.js';
import './AccountsPages.css';
import '../business-development/FollowingProjectDetailPage.css';

const NAV_ITEMS = [
  { label: 'Project', to: '/accounts/projects' },
  { label: 'Pending Payment', to: '/accounts/pending-payment' },
  { label: 'Complete Payment', to: '/accounts/complete-payment' },
];

export default function AccountsProjectDetailPage() {
  const { id } = useParams();
  const [project, setProject] = useState(null);
  const [payment, setPayment] = useState(null);
  const [auditLog, setAuditLog] = useState([]);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    try {
      const detail = await projectService.getProjectDetail(id);
      setProject(detail);
    } catch {
      setError('Could not load this project.');
      return;
    }
    // A payment record may not exist yet (project just arrived from BD) -
    // that's an expected "not found", not an error worth surfacing.
    try {
      setPayment(await paymentService.getPayment(id));
    } catch {
      setPayment(null);
    }
    try {
      setAuditLog(await auditLogService.getAuditLog(id));
    } catch {
      setAuditLog([]);
    }
  }, [id]);

  useEffect(() => {
    load();
  }, [load]);

  async function handleSetStatus(status) {
    const label = status === 'PENDING' ? 'Pending Amount' : 'Complete Amount';
    if (!window.confirm(`Mark this project's payment as ${label}?`)) return;
    setBusy(true);
    setError('');
    try {
      await paymentService.setPaymentStatus(id, status);
      await load();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not update the payment status.');
    } finally {
      setBusy(false);
    }
  }

  if (error && !project) {
    return (
      <DashboardLayout pageTitle="Project" navItems={NAV_ITEMS} showNotifications>
        <p className="project-list__error">{error}</p>
      </DashboardLayout>
    );
  }

  if (!project) {
    return (
      <DashboardLayout pageTitle="Project" navItems={NAV_ITEMS} showNotifications>
        <p>Loading…</p>
      </DashboardLayout>
    );
  }

  const canMarkPending = project.paymentStatus === 'NOT_APPLICABLE';
  const canMarkComplete = project.paymentStatus === 'NOT_APPLICABLE' || project.paymentStatus === 'PENDING';

  return (
    <DashboardLayout pageTitle={project.clientName} navItems={NAV_ITEMS} showNotifications>
      <div className="detail-header">
        <StatusBadge status={project.paymentStatus} />
        <span className="detail-header__meta">
          {project.drecCode} · {project.jobDescriptionLabel}
        </span>
      </div>

      {error && <p className="project-list__error">{error}</p>}

      <div className="detail-grid">
        <section className="detail-card">
          <h3>Client Details</h3>
          <dl>
            <dt>Email</dt>
            <dd>{project.clientEmail}</dd>
            <dt>Contact</dt>
            <dd>{project.clientContact}</dd>
          </dl>
          {project.documentId && (
            <button className="doc-link" onClick={() => documentService.viewDocument(project.documentId)}>
              View Quotation PDF →
            </button>
          )}
        </section>

        <section className="detail-card">
          <h3>Payment</h3>
          {payment ? (
            <dl>
              <dt>Status</dt>
              <dd>
                <StatusBadge status={payment.status} />
              </dd>
              <dt>Recorded By</dt>
              <dd>{payment.updatedByName}</dd>
              <dt>Recorded At</dt>
              <dd>{new Date(payment.updatedAt).toLocaleString()}</dd>
            </dl>
          ) : (
            <p className="detail-card__empty">No payment recorded yet.</p>
          )}

          {(canMarkPending || canMarkComplete) && (
            <div className="amount-actions" style={{ marginTop: 14 }}>
              {canMarkPending && (
                <button
                  className="amount-actions__pending"
                  disabled={busy}
                  onClick={() => handleSetStatus('PENDING')}
                >
                  Pending Amount
                </button>
              )}
              {canMarkComplete && (
                <button
                  className="amount-actions__complete"
                  disabled={busy}
                  onClick={() => handleSetStatus('COMPLETE')}
                >
                  Complete Amount
                </button>
              )}
            </div>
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
    </DashboardLayout>
  );
}
