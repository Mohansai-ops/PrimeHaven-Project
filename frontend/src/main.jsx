import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

const API = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
const cash = value => '₹' + Number(value || 0).toLocaleString('en-IN');
const photo = property => property.imageUrl
  || `https://placehold.co/800x500/155c50/ffffff?text=${encodeURIComponent(property.type || 'PrimeHaven')}`;

function readSession() {
  try {
    const saved = JSON.parse(localStorage.getItem('primehaven-user') || 'null');
    return saved?.token && saved?.user ? saved : null;
  } catch {
    return null;
  }
}

function App() {
  const [session, setSession] = useState(readSession);
  const user = session?.user;
  const [page, setPage] = useState('home');
  const [properties, setProperties] = useState([]);
  const [inquiries, setInquiries] = useState([]);
  const [selected, setSelected] = useState(null);
  const [editing, setEditing] = useState(null);
  const [notice, setNotice] = useState('');
  const [search, setSearch] = useState('');

  const api = async (path, options = {}) => {
    const headers = { ...options.headers };
    if (session?.token) {
      headers.Authorization = `Bearer ${session.token}`;
    }

    const response = await fetch(`${API}${path}`, { ...options, headers });
    const text = response.status === 204 ? '' : await response.text();
    let data = null;
    if (text) {
      try {
        data = JSON.parse(text);
      } catch {
        data = { message: text };
      }
    }

    if (response.status === 401 && !path.startsWith('/api/auth/')) {
      localStorage.removeItem('primehaven-user');
      setSession(null);
      setPage('home');
    }
    if (!response.ok) {
      throw new Error(data?.message || `Request failed (${response.status})`);
    }
    return data;
  };

  const load = async () => {
    try {
      setProperties(await api('/api/properties'));
      if (user?.role === 'ADMIN') {
        setInquiries(await api('/api/inquiries'));
      } else {
        setInquiries([]);
      }
    } catch (error) {
      setNotice(error.message || 'Cannot reach the API. Start PrimeHaven services, then refresh.');
    }
  };

  useEffect(() => {
    load();
  }, [session?.token, user?.role]);

  const authenticate = async event => {
    event.preventDefault();
    const form = event.currentTarget;
    const details = Object.fromEntries(new FormData(form));
    const registering = page === 'register';
    const endpoint = registering ? '/api/auth/register' : '/api/auth/login';
    const body = registering
      ? { name: details.name, email: details.email, password: details.password }
      : { email: details.email, password: details.password };

    try {
      const authenticated = await api(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
      });
      localStorage.setItem('primehaven-user', JSON.stringify(authenticated));
      setSession(authenticated);
      setPage(authenticated.user.role === 'ADMIN' ? 'admin' : 'home');
      setNotice(`Welcome, ${authenticated.user.name}.`);
    } catch (error) {
      setNotice(error.message || 'Authentication failed.');
    }
  };

  const logout = () => {
    localStorage.removeItem('primehaven-user');
    setSession(null);
    setPage('home');
    setNotice('You have signed out.');
  };

  const submitInquiry = async event => {
    event.preventDefault();
    if (!session) {
      setPage('signin');
      setNotice('Sign in to send an inquiry.');
      return;
    }

    const form = event.currentTarget;
    const details = Object.fromEntries(new FormData(form));
    try {
      await api('/api/inquiries', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ...details, propertyId: selected.id })
      });
      form.reset();
      setSelected(null);
      setNotice('Inquiry sent. An agent will contact you soon.');
    } catch (error) {
      setNotice(error.message || 'Could not send inquiry.');
    }
  };

  const saveProperty = async event => {
    event.preventDefault();
    const details = Object.fromEntries(new FormData(event.currentTarget));
    const property = {
      ...editing,
      ...details,
      price: Number(details.price),
      bedrooms: Number(details.bedrooms),
      bathrooms: Number(details.bathrooms),
      areaSqFt: Number(details.areaSqFt),
      status: details.status || 'AVAILABLE',
      ownerId: editing?.ownerId || 1
    };
    const id = editing?.id;

    try {
      await api(`/api/properties${id ? `/${id}` : ''}`, {
        method: id ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(property)
      });
      setEditing(null);
      setNotice(id ? 'Property updated.' : 'Property published.');
      await load();
    } catch (error) {
      setNotice(error.message || 'Could not save this property.');
    }
  };

  const removeProperty = async property => {
    if (!window.confirm(`Delete "${property.title}"? This cannot be undone.`)) {
      return;
    }
    try {
      await api(`/api/properties/${property.id}`, { method: 'DELETE' });
      setNotice('Property deleted.');
      await load();
    } catch (error) {
      setNotice(error.message || 'Could not delete this property.');
    }
  };

  const homes = properties.filter(property =>
    `${property.title} ${property.city} ${property.type}`.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <>
      <nav>
        <button className="logo" onClick={() => setPage('home')}>Prime<span>Haven</span></button>
        <div>
          <button onClick={() => setPage('home')}>Explore</button>
          {user?.role === 'ADMIN' && <button onClick={() => setPage('admin')}>Admin dashboard</button>}
          {user
            ? <><b>Hi, {user.name}</b><button className="outline" onClick={logout}>Sign out</button></>
            : <>
              <button onClick={() => setPage('signin')}>Sign in</button>
              <button className="primary" onClick={() => setPage('register')}>Register</button>
            </>}
        </div>
      </nav>
      {notice && <div className="notice">{notice}<button onClick={() => setNotice('')}>×</button></div>}
      {page === 'signin' && (
        <Auth title="Sign in to PrimeHaven" submit={authenticate} change={() => setPage('register')} />
      )}
      {page === 'register' && (
        <Auth register title="Create your customer account" submit={authenticate} change={() => setPage('signin')} />
      )}
      {page === 'admin' && user?.role === 'ADMIN' && (
        <Admin
          homes={properties}
          leads={inquiries}
          save={saveProperty}
          edit={setEditing}
          remove={removeProperty}
          editing={editing}
          cancel={() => setEditing(null)}
        />
      )}
      {page === 'home' && (
        <main>
          <section className="hero">
            <div>
              <p className="kicker">FIND YOUR NEXT ADDRESS</p>
              <h1>Homes picked for the life you want.</h1>
              <p>Discover verified apartments, villas and spaces across India.</p>
              <button className="primary" onClick={() => document.querySelector('.catalog').scrollIntoView({ behavior: 'smooth' })}>
                Browse homes →
              </button>
            </div>
            <aside><b>★ Trusted local experts</b><p>Simple tours. Clear choices. No pressure.</p></aside>
          </section>
          <section className="catalog">
            <input
              placeholder="Search city, home or property type"
              value={search}
              onChange={event => setSearch(event.target.value)}
            />
            <button className="outline" onClick={() => setSearch('')}>Clear search</button>
          </section>
          <header className="section-title">
            <div><p className="kicker">CURATED FOR YOU</p><h2>Featured properties</h2></div>
            <span>{homes.length} homes found</span>
          </header>
          <section className="cards">
            {homes.map(property => (
              <article key={property.id}>
                <div className="photo">
                  <img src={photo(property)} alt={property.title} />
                  <em>{property.status || 'AVAILABLE'}</em>
                </div>
                <div className="card-body">
                  <small>{property.type}</small>
                  <h3>{property.title}</h3>
                  <p>⌖ {property.city} · {property.bedrooms || 0} bed · {property.bathrooms || 0} bath</p>
                  <footer>
                    <strong>{cash(property.price)}</strong>
                    <button onClick={() => setSelected(property)}>View details</button>
                  </footer>
                </div>
              </article>
            ))}
          </section>
          {!homes.length && <p className="empty">No homes match your search.</p>}
        </main>
      )}
      {selected && (
        <Modal
          property={selected}
          user={user}
          close={() => setSelected(null)}
          submit={submitInquiry}
        />
      )}
    </>
  );
}

function Auth({ title, submit, change, register }) {
  return (
    <section className="auth">
      <form onSubmit={submit}>
        <p className="kicker">WELCOME TO PRIMEHAVEN</p>
        <h1>{title}</h1>
        {register && <input name="name" autoComplete="name" required maxLength="120" placeholder="Full name" />}
        <input name="email" type="email" autoComplete="email" required maxLength="254" placeholder="Email address" />
        <input
          name="password"
          type="password"
          autoComplete={register ? 'new-password' : 'current-password'}
          required
          minLength={register ? 8 : 1}
          maxLength="72"
          placeholder="Password"
        />
        <button className="primary">{register ? 'Create account' : 'Sign in'}</button>
        <p>
          {register ? 'Already registered?' : 'New here?'}{' '}
          <button type="button" onClick={change}>{register ? 'Sign in' : 'Create account'}</button>
        </p>
        {!register && <small>Administrator accounts are provisioned by the system administrator.</small>}
      </form>
    </section>
  );
}

function Modal({ property, user, close, submit }) {
  return (
    <div className="overlay" onMouseDown={close}>
      <section className="modal" onMouseDown={event => event.stopPropagation()}>
        <button className="x" onClick={close}>×</button>
        <img src={photo(property)} alt="" />
        <div>
          <small>{property.type} · {property.city}</small>
          <h2>{property.title}</h2>
          <h3>{cash(property.price)}</h3>
          <p>{property.description || 'A carefully selected home, ready for its next chapter.'}</p>
          <p className="facts">
            {property.bedrooms || 0} bedrooms · {property.bathrooms || 0} bathrooms · {property.areaSqFt || '—'} sq ft
          </p>
          <form onSubmit={submit}>
            <h3>Talk to an expert</h3>
            <input name="customerName" defaultValue={user?.name} required placeholder="Your name" />
            <input name="customerEmail" type="email" defaultValue={user?.email} required placeholder="Email" />
            <input name="customerPhone" placeholder="Phone number" />
            <textarea name="message" required defaultValue={`I am interested in ${property.title}. Please contact me.`} />
            <button className="primary">{user ? 'Send inquiry' : 'Sign in to inquire'}</button>
          </form>
        </div>
      </section>
    </div>
  );
}

function Admin({ homes, leads, save, edit, remove, editing, cancel }) {
  const property = editing || {};
  return (
    <main className="admin">
      <p className="kicker">ADMIN CONTROL CENTER</p>
      <h1>Manage your marketplace.</h1>
      <section className="stats">
        <div><b>{homes.length}</b><span>Live properties</span></div>
        <div><b>{leads.filter(inquiry => inquiry.status === 'NEW').length}</b><span>New inquiries</span></div>
        <div><b>{leads.length}</b><span>Total leads</span></div>
      </section>
      <section className="admin-grid">
        <div className="panel listings">
          <h2>Manage properties</h2>
          {homes.length
            ? homes.map(home => (
              <div className="manage-row" key={home.id}>
                <div><b>{home.title}</b><span>{home.city} · {cash(home.price)}</span></div>
                <div>
                  <button className="edit" onClick={() => edit(home)}>Edit</button>
                  <button className="delete" onClick={() => remove(home)}>Delete</button>
                </div>
              </div>
            ))
            : <p>No properties yet.</p>}
        </div>
        <form className="panel form" key={property.id || 'new'} onSubmit={save}>
          <h2>{editing ? 'Edit property' : 'Publish a property'}</h2>
          <input name="title" required defaultValue={property.title} placeholder="Property title" />
          <input name="city" required defaultValue={property.city} placeholder="City" />
          <select name="type" defaultValue={property.type || 'APARTMENT'}>
            <option>APARTMENT</option><option>VILLA</option><option>STUDIO</option><option>PLOT</option>
          </select>
          <select name="status" defaultValue={property.status || 'AVAILABLE'}>
            <option>AVAILABLE</option><option>SOLD</option><option>RENTED</option>
          </select>
          <input name="price" type="number" min="1" required defaultValue={property.price} placeholder="Price in rupees" />
          <input name="bedrooms" type="number" min="0" required defaultValue={property.bedrooms ?? 0} placeholder="Bedrooms" />
          <input name="bathrooms" type="number" min="0" required defaultValue={property.bathrooms ?? 0} placeholder="Bathrooms" />
          <input name="areaSqFt" type="number" min="0" required defaultValue={property.areaSqFt ?? 0} placeholder="Area in sq ft" />
          <input name="address" required defaultValue={property.address} placeholder="Full address" />
          <input name="imageUrl" defaultValue={property.imageUrl} placeholder="Image URL (optional)" />
          <textarea name="description" defaultValue={property.description} placeholder="Description" />
          <button className="primary">{editing ? 'Save changes' : 'Publish property'}</button>
          {editing && <button className="outline cancel" type="button" onClick={cancel}>Cancel editing</button>}
        </form>
        <div className="panel leads">
          <h2>Recent inquiries</h2>
          {leads.length
            ? leads.slice(0, 8).map(inquiry => (
              <p className="lead" key={inquiry.id}>
                <b>{inquiry.customerName}</b>
                <span>{inquiry.customerEmail}</span>
                <em>{inquiry.status || 'NEW'}</em>
              </p>
            ))
            : <p>No inquiries yet.</p>}
        </div>
      </section>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
