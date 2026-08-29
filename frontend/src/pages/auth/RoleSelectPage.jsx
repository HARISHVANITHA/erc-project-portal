import { useNavigate } from 'react-router-dom';
import AuthLayout from './AuthLayout.jsx';
import CoreSample from '../../components/CoreSample.jsx';
import { ROLES, ROLE_LABELS } from '../../constants/roles.js';
import './RoleSelectPage.css';

const TONES = {
  [ROLES.BUSINESS_DEVELOPMENT]: 'bd',
  [ROLES.ACCOUNTS]: 'accounts',
  [ROLES.TECHNICAL]: 'technical',
};

export default function RoleSelectPage() {
  const navigate = useNavigate();

  return (
    <AuthLayout eyebrow="Step 1 of 2" title="Select your department">
      <div className="role-select__list">
        {Object.values(ROLES).map((role) => (
          <button
            key={role}
            className="role-select__item"
            onClick={() => navigate(`/login/${role}`)}
          >
            <CoreSample tone={TONES[role]} height={32} />
            <span>{ROLE_LABELS[role]}</span>
          </button>
        ))}
      </div>
    </AuthLayout>
  );
}
