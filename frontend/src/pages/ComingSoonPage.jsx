import { Link } from 'react-router-dom';

// Placeholder for routes that exist in the nav (matching the approved route
// structure) but whose page is built in a later phase (5-7). Avoids a blank
// screen when someone clicks a not-yet-built nav item.
export default function ComingSoonPage() {
  return (
    <div style={{ padding: 40 }}>
      <h2>This page is coming in a later phase</h2>
      <p>
        <Link to="/">Back to home</Link>
      </p>
    </div>
  );
}
