import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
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

export default function TestingPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const selectedSampleId = searchParams.get('sample') || '';

  const [samples, setSamples] = useState([]);
  const [testTypes, setTestTypes] = useState([]);
  const [tests, setTests] = useState(null);
  const [testTypeId, setTestTypeId] = useState('');
  const [remarks, setRemarks] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    technicalService.getVisibleSamples().then(setSamples).catch(() => {});
    technicalService.getTestTypes().then(setTestTypes).catch(() => {});
  }, []);

  const loadTests = useCallback(() => {
    if (!selectedSampleId) {
      setTests(null);
      return;
    }
    technicalService
      .getTestsForSample(selectedSampleId)
      .then(setTests)
      .catch(() => setError('Could not load tests for this sample.'));
  }, [selectedSampleId]);

  useEffect(() => {
    loadTests();
  }, [loadTests]);

  async function handleAddTest(e) {
    e.preventDefault();
    setError('');
    if (!testTypeId) {
      setError('Select a test type.');
      return;
    }
    setSubmitting(true);
    try {
      await technicalService.createTest(selectedSampleId, { testTypeId, remarks });
      setRemarks('');
      setTestTypeId('');
      loadTests();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not add the test.');
    } finally {
      setSubmitting(false);
    }
  }

  async function handleUpdateStatus(testId, status) {
    try {
      await technicalService.updateTest(testId, { status });
      loadTests();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not update the test.');
    }
  }

  return (
    <DashboardLayout pageTitle="Project Sample Testing" navItems={NAV_ITEMS} showNotifications>
      <div className="sample-form">
        <h3>Select a sample</h3>
        <select
          className="sample-card__status-select"
          value={selectedSampleId}
          onChange={(e) => setSearchParams(e.target.value ? { sample: e.target.value } : {})}
        >
          <option value="">Choose a sample…</option>
          {samples.map((s) => (
            <option key={s.id} value={s.id}>
              {s.sampleCode} — {s.projectDrecCode} ({s.clientName})
            </option>
          ))}
        </select>
      </div>

      {!selectedSampleId && (
        <EmptyState title="Pick a sample above" description="Select a sample to view or add its tests." />
      )}

      {selectedSampleId && (
        <>
          <form className="sample-form" onSubmit={handleAddTest}>
            <h3>Add a test</h3>
            <div className="sample-form__row">
              <div className="sample-form__field sample-form__field--grow">
                <label>Test Type</label>
                <select value={testTypeId} onChange={(e) => setTestTypeId(e.target.value)} disabled={submitting}>
                  <option value="">Select a test type…</option>
                  {testTypes.map((t) => (
                    <option key={t.id} value={t.id}>
                      {t.label}
                    </option>
                  ))}
                </select>
              </div>
              <div className="sample-form__field sample-form__field--grow">
                <label>Remarks</label>
                <input value={remarks} onChange={(e) => setRemarks(e.target.value)} disabled={submitting} />
              </div>
              <button type="submit" className="sample-form__submit" disabled={submitting}>
                {submitting ? 'Saving…' : 'Add Test'}
              </button>
            </div>
            {error && <p className="sample-form__error">{error}</p>}
          </form>

          {tests && tests.length === 0 && (
            <EmptyState title="No tests logged for this sample yet" description="Add the first test above." />
          )}

          {tests && tests.length > 0 && (
            <div className="sample-card">
              <div className="test-list">
                {tests.map((t) => (
                  <div className="test-row" key={t.id}>
                    <div>
                      <div>{t.testTypeLabel}</div>
                      <div className="test-row__meta">{t.employeeName}</div>
                    </div>
                    <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
                      <StatusBadge status={t.status} />
                      <select
                        className="sample-card__status-select"
                        value={t.status}
                        onChange={(e) => handleUpdateStatus(t.id, e.target.value)}
                      >
                        <option value="PENDING">Pending</option>
                        <option value="IN_PROGRESS">In Progress</option>
                        <option value="COMPLETED">Completed</option>
                      </select>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </>
      )}
    </DashboardLayout>
  );
}
