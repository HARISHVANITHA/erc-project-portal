import CoreSample from './CoreSample.jsx';
import './Logo.css';

export default function Logo({ variant = 'light' }) {
  return (
    <div className={`logo logo--${variant}`}>
      <CoreSample height={28} />
      <div className="logo__text">
        <span className="logo__primary">X10THINK</span>
        <span className="logo__secondary">Dynamiq ERC</span>
      </div>
    </div>
  );
}
