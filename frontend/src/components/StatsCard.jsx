export default function StatsCard({ title, value, icon }) {
  return (
    <div className="stats-card">
      <div className="stats-icon">{icon}</div>
      <div>
        <div className="stats-value">{value ?? 0}</div>
        <div className="stats-title">{title}</div>
      </div>
    </div>
  );
}
