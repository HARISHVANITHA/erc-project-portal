import { useNavigate } from 'react-router-dom';
import Logo from '../components/Logo.jsx';
import CoreSample from '../components/CoreSample.jsx';
import { ROLES } from '../constants/roles.js';
import './LandingPage.css';

const ROLE_CARDS = [
  {
    role: ROLES.BUSINESS_DEVELOPMENT,
    tone: 'bd',
    title: 'Business Development',
    description:
      'Log client contacts, issue quotations, track follow-ups through to confirmation.',
  },
  {
    role: ROLES.ACCOUNTS,
    tone: 'accounts',
    title: 'Accounts',
    description: 'Process payments on confirmed projects and release work to Technical.',
  },
  {
    role: ROLES.TECHNICAL,
    tone: 'technical',
    title: 'Technical',
    description: 'Manage site samples and run the test schedule against each project.',
  },
];

export default function LandingPage() {
  const navigate = useNavigate();

  return (
    <div className="landing">
      <header className="landing__topbar">
        <Logo />
        <button className="landing__login-btn" onClick={() => navigate('/login')}>
          Login
        </button>
      </header>

      <main className="landing__main">
        <p className="landing__eyebrow">Project Management &amp; Job Portal</p>
        <h1 className="landing__heading">
          One record, from first site call
          <br />
          to the final test result.
        </h1>
        <p className="landing__sub">
          Internal access for X10THINK / Dynamiq Engineering Research Centre staff.
          Select your department to continue.
        </p>

        <div className="landing__cards">
          {ROLE_CARDS.map((card) => (
            <button
              key={card.role}
              className="role-card"
              onClick={() => navigate(`/login/${card.role}`)}
            >
              <CoreSample tone={card.tone} height={56} />
              <div className="role-card__body">
                <h2 className="role-card__title">{card.title}</h2>
                <p className="role-card__desc">{card.description}</p>
                <span className="role-card__cta">Enter →</span>
              </div>
            </button>
          ))}
        </div>
      </main>

      <footer className="landing__footer">
        <span>X10THINK / Dynamiq Engineering Research Centre — internal system</span>
      </footer>
    </div>
  );
}
