import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./context/AuthContext";
import { Spinner } from "./components/ui";
import Layout from "./components/Layout";

import Landing from "./pages/Landing";
import Login from "./pages/Login";
import Signup from "./pages/Signup";

import AdminHome from "./pages/admin/AdminHome";
import AdminAnimals from "./pages/admin/Animals";
import AdminUsers from "./pages/admin/Users";
import AdminAdoptions from "./pages/admin/Adoptions";
import AdminDonations from "./pages/admin/Donations";
import AdminEvents from "./pages/admin/Events";
import AdminLookups from "./pages/admin/Lookups";
import AdminCommunication from "./pages/admin/Communication";
import AdminReports from "./pages/admin/Reports";

import AdopterBrowse from "./pages/adopter/Browse";
import AdoptWizard from "./pages/adopter/AdoptWizard";
import MyRequests from "./pages/adopter/MyRequests";

import DonorHome from "./pages/donor/Donate";
import MyDonations from "./pages/donor/MyDonations";

import VolunteerHome from "./pages/volunteer/VolunteerHome";
import VolunteerAnimals from "./pages/volunteer/VolunteerAnimals";
import VolunteerHours from "./pages/volunteer/VolunteerHours";

import Profile from "./pages/shared/Profile";
import Notifications from "./pages/shared/Notifications";

// Route guard: only the given roles may pass.
function RequireRole({ roles, children }) {
  const { user, loading } = useAuth();
  if (loading) return <Spinner label="Checking your session…" />;
  if (!user) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user.role)) return <Navigate to="/" replace />;
  return children;
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Landing />} />
      <Route path="/login" element={<Login />} />
      <Route path="/signup" element={<Signup />} />

      <Route element={<RequireRole><Layout /></RequireRole>}>
        {/* Admin */}
        <Route path="/admin" element={<RequireRole roles={["Admin"]}><AdminHome /></RequireRole>} />
        <Route path="/admin/animals" element={<RequireRole roles={["Admin"]}><AdminAnimals /></RequireRole>} />
        <Route path="/admin/users" element={<RequireRole roles={["Admin"]}><AdminUsers /></RequireRole>} />
        <Route path="/admin/adoptions" element={<RequireRole roles={["Admin"]}><AdminAdoptions /></RequireRole>} />
        <Route path="/admin/donations" element={<RequireRole roles={["Admin"]}><AdminDonations /></RequireRole>} />
        <Route path="/admin/events" element={<RequireRole roles={["Admin"]}><AdminEvents /></RequireRole>} />
        <Route path="/admin/lookups" element={<RequireRole roles={["Admin"]}><AdminLookups /></RequireRole>} />
        <Route path="/admin/communication" element={<RequireRole roles={["Admin"]}><AdminCommunication /></RequireRole>} />
        <Route path="/admin/reports" element={<RequireRole roles={["Admin"]}><AdminReports /></RequireRole>} />

        {/* Adopter */}
        <Route path="/adopter" element={<RequireRole roles={["Adopter"]}><AdopterBrowse /></RequireRole>} />
        <Route path="/adopter/adopt/:animalId" element={<RequireRole roles={["Adopter"]}><AdoptWizard /></RequireRole>} />
        <Route path="/adopter/requests" element={<RequireRole roles={["Adopter"]}><MyRequests /></RequireRole>} />

        {/* Donor */}
        <Route path="/donor" element={<RequireRole roles={["Donor"]}><DonorHome /></RequireRole>} />
        <Route path="/donor/donations" element={<RequireRole roles={["Donor"]}><MyDonations /></RequireRole>} />

        {/* Volunteer */}
        <Route path="/volunteer" element={<RequireRole roles={["Volunteer"]}><VolunteerHome /></RequireRole>} />
        <Route path="/volunteer/animals" element={<RequireRole roles={["Volunteer"]}><VolunteerAnimals /></RequireRole>} />
        <Route path="/volunteer/hours" element={<RequireRole roles={["Volunteer"]}><VolunteerHours /></RequireRole>} />

        {/* Shared */}
        <Route path="/profile" element={<Profile />} />
        <Route path="/notifications" element={<Notifications />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
