import React from 'react';
import { useEffect, useMemo, useState } from 'react';
import { Edit3, Plus, Search, Trash2, X } from 'lucide-react';
import { api } from '../api.js';
import { useAuth } from '../state/AuthContext.jsx';

const emptyForm = {
  name: '',
  category: '',
  condition: 'GOOD',
  quantity: 1,
  location: '',
  description: '',
};

export default function EquipmentPage() {
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [query, setQuery] = useState('');
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [message, setMessage] = useState('');
  const isAdmin = user.role === 'ADMIN';

  const categories = useMemo(() => [...new Set(items.map((item) => item.category))], [items]);

  async function load() {
    setItems(await api.equipment(query));
  }

  useEffect(() => {
    load().catch(console.error);
  }, []);

  async function handleSearch(event) {
    event.preventDefault();
    await load();
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const payload = { ...form, quantity: Number(form.quantity) };
    if (editingId) {
      await api.updateEquipment(editingId, payload);
      setMessage('Equipment updated');
    } else {
      await api.createEquipment(payload);
      setMessage('Equipment added');
    }
    setForm(emptyForm);
    setEditingId(null);
    await load();
  }

  async function remove(id) {
    await api.deleteEquipment(id);
    setMessage('Equipment removed');
    await load();
  }

  function edit(item) {
    setEditingId(item.id);
    setForm(item);
  }

  return (
    <section className="content-stack">
      <div className="section-heading">
        <div>
          <p className="eyebrow">Catalog</p>
          <h2>Equipment inventory</h2>
        </div>
        <form className="search" onSubmit={handleSearch}>
          <Search size={18} />
          <input placeholder="Search name or category" value={query} onChange={(e) => setQuery(e.target.value)} />
        </form>
      </div>
      {message && <div className="notice">{message}</div>}
      {isAdmin && (
        <form className="wide-panel form-grid" onSubmit={handleSubmit}>
          <input required placeholder="Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
          <input required placeholder="Category" list="categories" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })} />
          <datalist id="categories">{categories.map((category) => <option key={category} value={category} />)}</datalist>
          <select value={form.condition} onChange={(e) => setForm({ ...form, condition: e.target.value })}>
            <option>EXCELLENT</option><option>GOOD</option><option>FAIR</option><option>NEEDS_REPAIR</option>
          </select>
          <input min="1" type="number" value={form.quantity} onChange={(e) => setForm({ ...form, quantity: e.target.value })} />
          <input placeholder="Location" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} />
          <textarea placeholder="Description" value={form.description || ''} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          <div className="form-actions">
            <button className="primary"><Plus size={18} /> {editingId ? 'Update' : 'Add'}</button>
            {editingId && <button type="button" className="ghost" onClick={() => { setEditingId(null); setForm(emptyForm); }}><X size={18} /> Cancel</button>}
          </div>
        </form>
      )}
      <div className="equipment-grid">
        {items.map((item) => (
          <article className="item-card" key={item.id}>
            <div className="item-head">
              <span>{item.category}</span>
              <strong>{item.condition.replace('_', ' ')}</strong>
            </div>
            <h3>{item.name}</h3>
            <p>{item.description}</p>
            <dl>
              <div><dt>Quantity</dt><dd>{item.quantity}</dd></div>
              <div><dt>Location</dt><dd>{item.location}</dd></div>
            </dl>
            {isAdmin && (
              <div className="row-actions">
                <button className="ghost icon-text" onClick={() => edit(item)}><Edit3 size={16} /> Edit</button>
                <button className="danger icon-text" onClick={() => remove(item.id)}><Trash2 size={16} /> Delete</button>
              </div>
            )}
          </article>
        ))}
      </div>
    </section>
  );
}
