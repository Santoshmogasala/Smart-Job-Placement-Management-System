import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import Navbar from './Navbar';
import Sidebar from './Sidebar';

export default function Layout() {
  const [open, setOpen] = useState(false);
  return (
    <div className="app-shell">
      <Navbar onMenu={() => setOpen((o) => !o)} />
      <div className="body">
        <Sidebar open={open} onNavigate={() => setOpen(false)} />
        <main className="content"><Outlet /></main>
      </div>
    </div>
  );
}
