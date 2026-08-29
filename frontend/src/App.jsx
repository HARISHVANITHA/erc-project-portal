import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext.jsx';

import LandingPage from './pages/LandingPage.jsx';
import RoleSelectPage from './pages/auth/RoleSelectPage.jsx';
import LoginPage from './pages/auth/LoginPage.jsx';

import BusinessDevelopmentDashboardPage from './pages/business-development/DashboardPage.jsx';
import QuotationPage from './pages/business-development/QuotationPage.jsx';
import FollowingProjectsPage from './pages/business-development/FollowingProjectsPage.jsx';
import FollowingProjectDetailPage from './pages/business-development/FollowingProjectDetailPage.jsx';
import ProjectsPage from './pages/business-development/ProjectsPage.jsx';

import AccountsDashboardPage from './pages/accounts/DashboardPage.jsx';
import AccountsProjectsPage from './pages/accounts/ProjectsPage.jsx';
import AccountsProjectDetailPage from './pages/accounts/AccountsProjectDetailPage.jsx';
import PendingPaymentPage from './pages/accounts/PendingPaymentPage.jsx';
import CompletePaymentPage from './pages/accounts/CompletePaymentPage.jsx';

import TechnicalDashboardPage from './pages/technical/DashboardPage.jsx';
import TechnicalProjectsPage from './pages/technical/ProjectsPage.jsx';
import ProjectSamplesPage from './pages/technical/ProjectSamplesPage.jsx';
import SamplesPage from './pages/technical/SamplesPage.jsx';
import TestingPage from './pages/technical/TestingPage.jsx';

import ComingSoonPage from './pages/ComingSoonPage.jsx';
import ProtectedRoute from './routes/ProtectedRoute.jsx';
import { ROLES } from './constants/roles.js';

function bdRoute(children) {
  return <ProtectedRoute allowedRoles={[ROLES.BUSINESS_DEVELOPMENT]}>{children}</ProtectedRoute>;
}
function accountsRoute(children) {
  return <ProtectedRoute allowedRoles={[ROLES.ACCOUNTS]}>{children}</ProtectedRoute>;
}
function technicalRoute(children) {
  return <ProtectedRoute allowedRoles={[ROLES.TECHNICAL]}>{children}</ProtectedRoute>;
}

// Route tree matches the approved Phase 0 frontend route structure. All
// three department workflows (Phases 5-7) are now fully wired.
export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/login" element={<RoleSelectPage />} />
          <Route path="/login/:role" element={<LoginPage />} />

          <Route path="/bd/dashboard" element={bdRoute(<BusinessDevelopmentDashboardPage />)} />
          <Route path="/bd/quotation" element={bdRoute(<QuotationPage />)} />
          <Route path="/bd/following-projects" element={bdRoute(<FollowingProjectsPage />)} />
          <Route path="/bd/following-projects/:id" element={bdRoute(<FollowingProjectDetailPage />)} />
          <Route path="/bd/projects" element={bdRoute(<ProjectsPage />)} />
          <Route path="/bd/*" element={bdRoute(<ComingSoonPage />)} />

          <Route path="/accounts/dashboard" element={accountsRoute(<AccountsDashboardPage />)} />
          <Route path="/accounts/projects" element={accountsRoute(<AccountsProjectsPage />)} />
          <Route path="/accounts/projects/:id" element={accountsRoute(<AccountsProjectDetailPage />)} />
          <Route path="/accounts/pending-payment" element={accountsRoute(<PendingPaymentPage />)} />
          <Route path="/accounts/complete-payment" element={accountsRoute(<CompletePaymentPage />)} />
          <Route path="/accounts/*" element={accountsRoute(<ComingSoonPage />)} />

          <Route path="/technical/dashboard" element={technicalRoute(<TechnicalDashboardPage />)} />
          <Route path="/technical/projects" element={technicalRoute(<TechnicalProjectsPage />)} />
          <Route path="/technical/projects/:id" element={technicalRoute(<ProjectSamplesPage />)} />
          <Route path="/technical/samples" element={technicalRoute(<SamplesPage />)} />
          <Route path="/technical/testing" element={technicalRoute(<TestingPage />)} />
          <Route path="/technical/*" element={technicalRoute(<ComingSoonPage />)} />

          <Route path="*" element={<ComingSoonPage />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
