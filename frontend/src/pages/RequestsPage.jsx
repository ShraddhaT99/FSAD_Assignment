import React from 'react';
import { useEffect, useState } from 'react';
import { Check, PackageCheck, Plus, RotateCcw, X } from 'lucide-react';
import { api } from '../api.js';
import { useAuth } from '../state/AuthContext.jsx';

export default function RequestsPage() {
  const { user } = useAuth();
  const [requests, setRequests] = useState([]);
  const [equipment, setEquipment] = useState([]);
  const [error, setError] = useState('');
  const [form, setForm] = useState({
    equipmentId: '',
    startDate: '',
    endDate: '',
    quantity: 1,
    purpose: '',
  });
  const canManage = user.role === 'ADMIN' || user.role === 'STAFF';

  async function load() {
    const params = canManage ? {} : { borrowerId: user.id };
    const [requestData, equipmentData] = await Promise.all([api.requests(params), api.equipment()]);
    setRequests(requestData);
    setEquipment(equipmentData);
  }

  useEffect(() => {
    load().catch((err) => setError(err.message));
  }, []);

  async function submit(event) {
    event.preventDefault();
    setError('');
    try {
      await api.createRequest({
        ...form,
        borrowerId: user.id,
        equipmentId: Number(form.equipmentId),
        quantity: Number(form.quantity),
      });
      setForm({ equipmentId: '', startDate: '', endDate: '', quantity: 1, purpose: '' });
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function transition(id, action) {
    setError('');
    try {
      await api.transition(id, action);
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="content-stack">
      <div className="section-heading">
        <div>
          <p className="eyebrow">Borrowing</p>
          <h2>{canManage ? 'All requests' : 'My requests'}</h2>
        </div>
      </div>
      {error && <div className="alert">{error}</div>}
      {!canManage && (
        <form className="wide-panel request-form" onSubmit={submit}>
          <select required value={form.equipmentId} onChange={(e) => setForm({ ...form, equipmentId: e.target.value })}>
            <option value="">Select equipment</option>
            {equipment.map((item) => <option key={item.id} value={item.id}>{item.name} ({item.quantity} total)</option>)}
          </select>
          <input required type="date" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} />
          <input required type="date" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} />
          <input min="1" type="number" value={form.quantity} onChange={(e) => setForm({ ...form, quantity: e.target.value })} />
          <input placeholder="Purpose" value={form.purpose} onChange={(e) => setForm({ ...form, purpose: e.target.value })} />
          <button className="primary"><Plus size={18} /> Request</button>
        </form>
      )}
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Equipment</th>
              <th>Borrower</th>
              <th>Dates</th>
              <th>Qty</th>
              <th>Status</th>
              <th>Purpose</th>
              {canManage && <th>Actions</th>}
            </tr>
          </thead>
          <tbody>
            {requests.map((request) => (
              <tr key={request.id}>
                <td>{request.equipment?.name}</td>
                <td>{request.borrower?.name}</td>
                <td>{request.startDate} to {request.endDate}</td>
                <td>{request.quantity}</td>
                <td><span className={`status ${request.status.toLowerCase()}`}>{request.status}</span></td>
                <td>{request.purpose}</td>
                {canManage && (
                  <td>
                    <div className="row-actions tight">
                      {request.status === 'PENDING' && <>
                        <button title="Approve" className="success" onClick={() => transition(request.id, 'approve')}><Check size={16} /></button>
                        <button title="Reject" className="danger" onClick={() => transition(request.id, 'reject')}><X size={16} /></button>
                      </>}
                      {request.status === 'APPROVED' && <button title="Issue" className="success" onClick={() => transition(request.id, 'issue')}><PackageCheck size={16} /></button>}
                      {request.status === 'ISSUED' && <button title="Return" className="ghost" onClick={() => transition(request.id, 'return')}><RotateCcw size={16} /></button>}
                    </div>
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
