import { useCallback, useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import * as technicalService from '../../services/technicalService.js';
import * as projectService from '../../services/projectService.js';
import * as documentService from '../../services/documentService.js';
import './TechnicalPages.css';

const NAV_ITEMS = [
  { label: 'Project', to: '/technical/projects' },
  { label: 'Sample of the Project', to: '/technical/samples' },
  { label: 'Project Sample Testing', to: '/technical/testing' },
];

const EMPTY_FORM = { description: '', collectionDate: '', notes: '' };

export default function ProjectSamplesPage() {
  const { id } = useParams();
  const [samples, setSamples] = useState(null);
  const [project, setProject] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const load = useCallback(() => {
    technicalService
      .getSamplesForProject(id)
      .then(setSamples)
      .catch(() => setError('Could not load samples for this project.'));
    projectService.getProjectDetail(id).then(setProject).catch(() => {});
  }, [id]);

  useEffect(() => {
    load();
  }, [load]);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await technicalService.createSample(id, form);
      setForm(EMPTY_FORM);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not create the sample.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <DashboardLayout pageTitle="Sample of the Project" navItems={NAV_ITEMS} showNotifications>
      {project && (
        <div className="sample-form" style={{ marginBottom: 16 }}>
          <div className="sample-card__head">
            <div>
              <span className="sample-card__code">{project.drecCode}</span>
              <span className="sample-card__meta" style={{ marginLeft: 10 }}>
                {project.clientName}
              </span>
            </div>
            {project.documentId && (
              <button className="doc-link" onClick={() => documentService.viewDocument(project.documentId)}>
                View Quotation PDF →
              </button>
            )}
          </div>
        </div>
      )}

      <form className="sample-form" onSubmit={handleSubmit}>
        <h3>Log a new sample</h3>
        <div className="sample-form__row">
          <div className="sample-form__field sample-form__field--grow">
            <label>Description</label>
            <input
              value={form.description}
              onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
              disabled={submitting}
            />
          </div>
          <div className="sample-form__field">
            <label>Collection Date</label>
            <input
              type="date"
              value={form.collectionDate}
              onChange={(e) => setForm((f) => ({ ...f, collectionDate: e.target.value }))}
              disabled={submitting}
            />
          </div>
          <div className="sample-form__field sample-form__field--grow">
            <label>Notes</label>
            <input
              value={form.notes}
              onChange={(e) => setForm((f) => ({ ...f, notes: e.target.value }))}
              disabled={submitting}
            />
          </div>
          <button type="submit" className="sample-form__submit" disabled={submitting}>
            {submitting ? 'Saving…' : 'Add Sample'}
          </button>
        </div>
        {error && <p className="sample-form__error">{error}</p>}
      </form>

      {samples && samples.length === 0 && (
        <EmptyState title="No samples logged yet" description="Samples you add for this project will appear here." />
      )}

      {samples &&
        samples.map((s) => (
          <div className="sample-card" key={s.id}>
            <div className="sample-card__head">
              <span className="sample-card__code">{s.sampleCode}</span>
              <StatusBadge status={s.status} />
            </div>
            <div className="sample-card__meta">
              {s.description || 'No description'} {s.collectionDate ? `· collected ${s.collectionDate}` : ''}
            </div>
          </div>
        ))}
    </DashboardLayout>
  );
}
