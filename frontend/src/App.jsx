import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import ProtectedRoute from './routes/ProtectedRoute';
import Layout from './components/Layout';
import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import Jobs from './pages/Jobs';
import JobDetails from './pages/JobDetails';
import Applications from './pages/Applications';
import Profile from './pages/Profile';
import Tests from './pages/Tests';
import TakeTest from './pages/TakeTest';
import Notifications from './pages/Notifications';
import Interviews from './pages/Interviews';
import RecruiterJobs from './pages/RecruiterJobs';
import Applicants from './pages/Applicants';
import AdminUsers from './pages/AdminUsers';
import ManageTests from './pages/ManageTests';

export default function App() {
  const { user } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to="/" replace /> : <Login />} />
      <Route path="/register" element={user ? <Navigate to="/" replace /> : <Register />} />

      <Route element={<ProtectedRoute />}>
        <Route element={<Layout />}>
          <Route path="/" element={<Dashboard />} />
          <Route path="/jobs" element={<Jobs />} />
          <Route path="/jobs/:id" element={<JobDetails />} />
          <Route path="/notifications" element={<Notifications />} />
          <Route path="/interviews" element={<Interviews />} />
          <Route path="/profile" element={<Profile />} />

          <Route element={<ProtectedRoute roles={['STUDENT']} />}>
            <Route path="/applications" element={<Applications />} />
            <Route path="/tests" element={<Tests />} />
            <Route path="/tests/:id/take" element={<TakeTest />} />
          </Route>

          <Route element={<ProtectedRoute roles={['RECRUITER', 'ADMIN']} />}>
            <Route path="/recruiter/jobs" element={<RecruiterJobs />} />
            <Route path="/recruiter/jobs/:id/applicants" element={<Applicants />} />
            <Route path="/manage/tests" element={<ManageTests />} />
          </Route>

          <Route element={<ProtectedRoute roles={['ADMIN']} />}>
            <Route path="/admin/users" element={<AdminUsers />} />
          </Route>
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
