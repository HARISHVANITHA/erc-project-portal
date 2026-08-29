import Logo from '../../components/Logo.jsx';
import './AuthLayout.css';

export default function AuthLayout({ eyebrow, title, children }) {
  return (
    <div className="auth-layout">
      <div className="auth-layout__topbar">
        <Logo />
      </div>
      <div className="auth-layout__panel">
        {eyebrow && <p className="auth-layout__eyebrow">{eyebrow}</p>}
        <h1 className="auth-layout__title">{title}</h1>
        {children}
      </div>
    </div>
  );
}
