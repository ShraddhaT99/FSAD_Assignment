import React from 'react';
import { useEffect, useState } from 'react';
import { CheckCircle2, Clock3, PackageCheck, PackageOpen, RotateCcw } from 'lucide-react';
import { api } from '../api.js';

export default function Dashboard() {
  const [stats, setStats] = useState(null);

  useEffect(() => {
    api.stats().then(setStats).catch(console.error);
  }, []);

  const cards = [
    ['Equipment', stats?.equipmentCount ?? 0, PackageOpen],
    ['Pending', stats?.pendingRequests ?? 0, Clock3],
    ['Approved', stats?.approvedRequests ?? 0, CheckCircle2],
    ['Issued', stats?.issuedRequests ?? 0, PackageCheck],
    ['Returned', stats?.returnedRequests ?? 0, RotateCcw],
  ];

  return (
    <section className="content-stack">
      <div className="section-heading">
        <div>
          <p className="eyebrow">Live overview</p>
          <h2>Borrowing operations</h2>
        </div>
      </div>
      <div className="metric-grid">
        {cards.map(([label, value, Icon]) => (
          <article className="metric" key={label}>
            <Icon size={22} />
            <span>{label}</span>
            <strong>{value}</strong>
          </article>
        ))}
      </div>
      <div className="wide-panel">
        <h3>Workflow</h3>
        <div className="timeline">
          <span>Student creates request</span>
          <span>Staff/admin approves</span>
          <span>Item is issued</span>
          <span>Return is marked</span>
        </div>
      </div>
    </section>
  );
}
