import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { adminApi, applicationApi, interviewApi } from '../services/api';
import StatsCard from '../components/StatsCard';
import ApplicationCard from '../components/ApplicationCard';
import { Empty, Spinner } from '../components/ui';
import { fmtDateTime } from '../utils/format';

const CARDS = {
  STUDENT: [['applied', 'Jobs Applied', '📄'], ['shortlisted', 'Shortlisted', '⭐'], ['interviews', 'Interviews', '🎤'], ['testsCompleted', 'Tests Completed', '📝']],
  RECRUITER: [['jobsPosted', 'Jobs Posted', '💼'], ['applicants', 'Applicants', '👥'], ['shortlisted', 'Shortlisted', '⭐'], ['interviews', 'Interviews', '🎤']],
  ADMIN: [['users', 'Users', '👥'], ['jobs', 'Jobs', '💼'], ['applications', 'Applications', '📄'], ['tests', 'Tests', '📝']],
};

export default function Dashboard() {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [apps, setApps] = useState([]);
  const [interviews, setInterviews] = useState([]);

  useEffect(() => {
    adminApi.dashboard().then(setStats).catch(() => setStats({}));
    if (user.role === 'STUDENT') applicationApi.mine().then((a) => setApps(a.slice(0, 5))).catch(() => {});
    interviewApi.mine().then((i) => setInterviews(i.slice(0, 5))).catch(() => {});
  }, [user.role]);

  if (!stats) return <Spinner />;
  return (
    <div>
      <h2>Welcome, {user.fullName} 👋</h2>
      <div className="stats-grid">
        {CARDS[user.role].map(([key, title, icon]) => <StatsCard key={key} title={title} value={stats[key]} icon={icon} />)}
      </div>

      {user.role === 'STUDENT' && (
        <section>
          <div className="section-head"><h3>Recent Applications</h3><Link to="/applications">View all</Link></div>
          {apps.length ? apps.map((a) => <ApplicationCard key={a.id} app={a} />) : <Empty>No applications yet. <Link to="/jobs">Find jobs</Link></Empty>}
        </section>
      )}

      <section>
        <h3>Upcoming Interviews</h3>
        {interviews.length ? interviews.map((i) => (
          <div key={i.id} className="card app-card">
            <div><h4>{i.jobTitle}</h4><div className="muted">{i.interviewType} · {fmtDateTime(i.scheduledAt)}{user.role !== 'STUDENT' && ` · ${i.studentName}`}</div></div>
            {i.meetingLink && <a className="btn btn-sm" href={i.meetingLink} target="_blank" rel="noreferrer">Join</a>}
          </div>
        )) : <Empty>No interviews scheduled.</Empty>}
      </section>
    </div>
  );
}
