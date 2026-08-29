import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout.jsx';
import * as quotationService from '../../services/quotationService.js';
import './QuotationPage.css';

const NAV_ITEMS = [
  { label: 'Quotation', to: '/bd/quotation' },
  { label: 'Following Project', to: '/bd/following-projects' },
  { label: 'Project', to: '/bd/projects' },
];

const EMPTY_FORM = {
  clientName: '',
  clientEmail: '',
  clientLocation: '',
  clientContact: '',
  jobDescriptionId: '',
};

export default function QuotationPage() {
  const navigate = useNavigate();
  const [jobDescriptions, setJobDescriptions] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [file, setFile] = useState(null);
  const [errors, setErrors] = useState({});
  const [submitError, setSubmitError] = useState('');
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(null);

  useEffect(() => {
    quotationService.getJobDescriptions().then(setJobDescriptions).catch(() => {});
  }, []);

  function updateField(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  function handleFileChange(e) {
    const selected = e.target.files?.[0] || null;
    if (selected && selected.type !== 'application/pdf') {
      setErrors((er) => ({ ...er, file: 'Only PDF files are accepted.' }));
      setFile(null);
      return;
    }
    setErrors((er) => ({ ...er, file: undefined }));
    setFile(selected);
  }

  function validate() {
    const next = {};
    if (!form.clientName.trim()) next.clientName = 'Client name is required.';
    if (!/^\S+@\S+\.\S+$/.test(form.clientEmail)) next.clientEmail = 'Enter a valid email address.';
    if (!form.clientLocation.trim()) next.clientLocation = 'Location is required.';
    if (!/^[+]?[0-9 ()-]{7,20}$/.test(form.clientContact)) next.clientContact = 'Enter a valid contact number.';
    if (!form.jobDescriptionId) next.jobDescriptionId = 'Select a job description.';
    if (!file) next.file = 'A quotation PDF is required.';
    setErrors(next);
    return Object.keys(next).length === 0;
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSubmitError('');
    setSuccess(null);
    if (!validate()) return;

    setLoading(true);
    try {
      const result = await quotationService.createQuotation(form, file);
      setSuccess(result);
      setForm(EMPTY_FORM);
      setFile(null);
      e.target.reset();
    } catch (err) {
      const apiMessage = err.response?.data?.message;
      setSubmitError(apiMessage || 'Could not submit the quotation. Please try again.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <DashboardLayout pageTitle="Quotation" navItems={NAV_ITEMS} showNotifications={false}>
      <form className="quotation-form" onSubmit={handleSubmit} noValidate>
        <div className="quotation-form__grid">
          <Field label="Client Name" error={errors.clientName}>
            <input
              value={form.clientName}
              onChange={(e) => updateField('clientName', e.target.value)}
              disabled={loading}
            />
          </Field>

          <Field label="Client Email ID" error={errors.clientEmail}>
            <input
              type="email"
              value={form.clientEmail}
              onChange={(e) => updateField('clientEmail', e.target.value)}
              disabled={loading}
            />
          </Field>

          <Field label="Location" error={errors.clientLocation}>
            <input
              value={form.clientLocation}
              onChange={(e) => updateField('clientLocation', e.target.value)}
              disabled={loading}
            />
          </Field>

          <Field label="Client Contact Number" error={errors.clientContact}>
            <input
              value={form.clientContact}
              onChange={(e) => updateField('clientContact', e.target.value)}
              placeholder="+91 98765 43210"
              disabled={loading}
            />
          </Field>

          <Field label="Job Description" error={errors.jobDescriptionId} full>
            <select
              value={form.jobDescriptionId}
              onChange={(e) => updateField('jobDescriptionId', e.target.value)}
              disabled={loading}
            >
              <option value="">Select a test type…</option>
              {jobDescriptions.map((jd) => (
                <option key={jd.id} value={jd.id}>
                  {jd.label}
                </option>
              ))}
            </select>
          </Field>

          <Field label="Upload Quotation (PDF only)" error={errors.file} full>
            <input type="file" accept="application/pdf" onChange={handleFileChange} disabled={loading} />
            {file && <span className="quotation-form__filename">{file.name}</span>}
          </Field>
        </div>

        {submitError && <p className="quotation-form__banner quotation-form__banner--error">{submitError}</p>}
        {success && (
          <p className="quotation-form__banner quotation-form__banner--success">
            Quotation submitted for {success.clientName}. It now appears in Following Project.{' '}
            <button
              type="button"
              className="quotation-form__link"
              onClick={() => navigate('/bd/following-projects')}
            >
              View Following Project →
            </button>
          </p>
        )}

        <button type="submit" className="quotation-form__submit" disabled={loading}>
          {loading ? 'Submitting…' : 'Submit'}
        </button>
      </form>
    </DashboardLayout>
  );
}

function Field({ label, error, full, children }) {
  return (
    <div className={`quotation-form__field${full ? ' quotation-form__field--full' : ''}`}>
      <label>{label}</label>
      {children}
      {error && <span className="quotation-form__error">{error}</span>}
    </div>
  );
}
