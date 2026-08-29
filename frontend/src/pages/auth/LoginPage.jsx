import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext.jsx';
import { ROLE_LABELS, ROLE_DASHBOARD_PATH } from '../../constants/roles.js';
import AuthLayout from './AuthLayout.jsx';
import './LoginPage.css';

// Employee ID + password login (spec section 4). The role in the URL only
// picks which login form is shown / where to redirect on success - it is
// never trusted as an authorization claim. The backend derives the real
// role from the employee record tied to the credentials, and every
// subsequent request is authorized against that, not against this URL param.
export default function LoginPage() {
  const { role } = useParams();
  const navigate = useNavigate();
  const { login } = useAuth();

  const [employeeCode, setEmployeeCode] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const roleLabel = ROLE_LABELS[role] || 'Employee';

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');

    if (!employeeCode.trim() || !password) {
      setError('Employee ID and password are both required.');
      return;
    }

    setLoading(true);
    try {
      const employee = await login(employeeCode.trim(), password);
      const destination = ROLE_DASHBOARD_PATH[employee.role] || '/';
      navigate(destination, { replace: true });
    } catch (err) {
      if (err.response?.status === 401) {
        setError('Invalid Employee ID or password.');
      } else {
        setError('Something went wrong. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  }

  return (
    <AuthLayout eyebrow="Step 2 of 2" title={`${roleLabel} Login`}>
      <form className="login-form" onSubmit={handleSubmit} noValidate>
        <div className="login-form__field">
          <label htmlFor="employeeCode">Employee ID</label>
          <input
            id="employeeCode"
            type="text"
            placeholder="e.g. BD001"
            value={employeeCode}
            onChange={(e) => setEmployeeCode(e.target.value)}
            autoComplete="username"
            disabled={loading}
          />
        </div>

        <div className="login-form__field">
          <label htmlFor="password">Password</label>
          <input
            id="password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            autoComplete="current-password"
            disabled={loading}
          />
        </div>

        {error && (
          <p className="login-form__error" role="alert">
            {error}
          </p>
        )}

        <button type="submit" className="login-form__submit" disabled={loading}>
          {loading ? 'Logging in…' : 'Login'}
        </button>
      </form>
    </AuthLayout>
  );
}
