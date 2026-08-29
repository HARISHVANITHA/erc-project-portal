import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

/**
 * Route guard. This is a UX convenience only (spec section 27) - it hides
 * navigation options from a role that shouldn't see them. It does not grant
 * access: every backend endpoint enforces its own @PreAuthorize role check
 * independently, and the backend is the authoritative boundary regardless
 * of what this component decides.
 */
export default function ProtectedRoute({ allowedRoles, children }) {
  const { employee, isAuthenticated } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(employee.role)) {
    return <Navigate to="/" replace />;
  }

  return children;
}
