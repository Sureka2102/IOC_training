import { useCallback, useEffect, useMemo, useState } from "react";
import {
  ArrowDownRight, ArrowUpRight, BedDouble, CalendarDays, Check, ChevronDown,
  CircleDollarSign, ClipboardList, DoorOpen, House, LogOut, Menu, Plus,
  Search, Sparkles, Users, X,
} from "lucide-react";

const API_URL = import.meta.env.VITE_API_URL || "http://localhost:8080/api";
const navigation = [
  { id: "Overview", icon: House },
  { id: "Rooms", icon: BedDouble },
  { id: "Bookings", icon: CalendarDays },
  { id: "Guests", icon: Users },
  { id: "Housekeeping", icon: Sparkles },
  { id: "Reports", icon: ClipboardList },
];
const money = (value) => new Intl.NumberFormat("en-US", {
  style: "currency", currency: "USD", maximumFractionDigits: 2,
}).format(value || 0);
const today = () => new Date().toISOString().slice(0, 10);
const tomorrow = () => new Date(Date.now() + 86400000).toISOString().slice(0, 10);

async function api(path, options = {}) {
  const response = await fetch(`${API_URL}${path}`, {
    credentials: "include",
    headers: { "Content-Type": "application/json", ...options.headers },
    ...options,
  });
  if (response.status === 204) return null;
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    const error = new Error(data.error || data.message || "Something went wrong. Please try again.");
    error.status = response.status;
    throw error;
  }
  return data;
}

function App() {
  const [user, setUser] = useState(null);
  const [tab, setTab] = useState("Overview");
  const [rooms, setRooms] = useState([]);
  const [guests, setGuests] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [summary, setSummary] = useState({});
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState("");
  const [query, setQuery] = useState("");
  const [modal, setModal] = useState(null);
  const [menuOpen, setMenuOpen] = useState(false);
  const isAdmin = user?.role === "ADMIN";

  const loadData = useCallback(async () => {
    setBusy(true);
    try {
      const [roomData, guestData, bookingData, report] = await Promise.all([
        api("/rooms"), api("/guests"), api("/bookings"), api("/reports/summary"),
      ]);
      setRooms(roomData);
      setGuests(guestData);
      setBookings(bookingData);
      setSummary(report);
    } catch (error) {
      if (error.status === 401) setUser(null);
      else setNotice(error.message);
    } finally {
      setBusy(false);
    }
  }, []);

  useEffect(() => {
    api("/auth/me").then(setUser).catch(() => setUser(null));
  }, []);
  useEffect(() => {
    if (user) loadData();
  }, [user, loadData]);
  useEffect(() => {
    if (!notice) return undefined;
    const timer = setTimeout(() => setNotice(""), 4200);
    return () => clearTimeout(timer);
  }, [notice]);

  async function login(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      const signedIn = await api("/auth/login", {
        method: "POST",
        body: JSON.stringify({ username: form.get("username"), password: form.get("password") }),
      });
      setUser(signedIn);
    } catch (error) {
      setNotice(error.message);
    }
  }

  async function logout() {
    try {
      await api("/auth/logout", { method: "POST" });
    } finally {
      setUser(null);
      setRooms([]);
      setGuests([]);
      setBookings([]);
    }
  }

  async function perform(action, successMessage) {
    try {
      await action();
      await loadData();
      setModal(null);
      setNotice(successMessage);
    } catch (error) {
      setNotice(error.message);
    }
  }

  async function saveRoom(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const room = {
      number: form.get("number"), type: form.get("type"),
      rate: Number(form.get("rate")), capacity: Number(form.get("capacity")),
    };
    const editing = modal.item;
    await perform(() => api(editing ? `/rooms/${editing.id}` : "/rooms", {
      method: editing ? "PUT" : "POST", body: JSON.stringify(room),
    }), editing ? "Room details updated." : "Room added.");
  }

  async function saveGuest(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const guest = { name: form.get("name"), email: form.get("email"), phone: form.get("phone") };
    const editing = modal.item;
    await perform(() => api(editing ? `/guests/${editing.id}` : "/guests", {
      method: editing ? "PUT" : "POST", body: JSON.stringify(guest),
    }), editing ? "Guest details updated." : "Guest registered.");
  }

  async function saveBooking(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await perform(() => api("/bookings", {
      method: "POST",
      body: JSON.stringify({
        guestId: Number(form.get("guestId")), roomId: Number(form.get("roomId")),
        checkInDate: form.get("checkInDate"), checkOutDate: form.get("checkOutDate"),
      }),
    }), "Booking confirmed.");
  }

  if (!user) return <Login onSubmit={login} notice={notice} />;

  const filteredBookings = bookings.filter((booking) => {
    const text = `${booking.guest?.name} ${booking.room?.number} ${booking.status}`.toLowerCase();
    return text.includes(query.toLowerCase());
  });
  const available = rooms.filter((room) => room.cleaningStatus === "CLEAN").length;
  const arrivals = bookings.filter((booking) =>
    booking.status === "CONFIRMED" && booking.checkInDate === today()).length;

  return (
    <div className="app-shell">
      <aside className={`sidebar ${menuOpen ? "sidebar-open" : ""}`}>
        <a className="brand" href="#" onClick={(event) => event.preventDefault()}>
          <span className="brand-mark"><House size={18} /></span>
          <span className="brand-copy"><strong>haven</strong><small>HOTEL MANAGEMENT</small></span>
        </a>
        <div className="side-label">WORKSPACE</div>
        <nav className="nav-list" aria-label="Main navigation">
          {navigation.map(({ id, icon: Icon }) => (
            <button key={id} className={`nav-item ${tab === id ? "active" : ""}`}
              onClick={() => { setTab(id); setMenuOpen(false); }}>
              <Icon size={18} strokeWidth={1.8} /><span>{id}</span>
              {id === "Bookings" && arrivals > 0 && <span className="nav-count">{arrivals}</span>}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="help-card">
            <div className="help-icon"><Sparkles size={16} /></div>
            <strong>Need a hand?</strong>
            <p>Your front desk, all in one place.</p>
          </div>
          <button className="profile" onClick={logout}>
            <span className="avatar">{user.username.slice(0, 1).toUpperCase()}</span>
            <span className="profile-info"><strong>{user.username}</strong><small>{user.role.toLowerCase()}</small></span>
            <LogOut size={16} className="logout-icon" />
          </button>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <button className="mobile-menu icon-button" onClick={() => setMenuOpen(!menuOpen)} aria-label="Toggle menu">
            <Menu size={19} />
          </button>
          <div className="breadcrumbs"><span>Property</span><span className="crumb-slash">/</span><strong>{tab}</strong></div>
          <div className="topbar-right">
            <span className="today-label"><span className="online-dot" /> Front desk open</span>
            <div className="top-avatar">{user.username.slice(0, 1).toUpperCase()}</div>
          </div>
        </header>

        <div className="page-content">
          <div className="page-heading">
            <div>
              <p className="eyebrow">{new Intl.DateTimeFormat("en", { weekday: "long", month: "long", day: "numeric" }).format(new Date())}</p>
              <h1>{tab === "Overview" ? "Good day, " + user.username : tab}</h1>
              <p className="page-subtitle">{pageSubtitle(tab)}</p>
            </div>
            {["Rooms", "Guests", "Bookings"].includes(tab) && (
              (tab !== "Rooms" || isAdmin) && (
                <button className="button button-primary" onClick={() =>
                  setModal({ type: tab === "Rooms" ? "room" : tab === "Guests" ? "guest" : "booking" })}>
                  <Plus size={17} /> New {tab === "Bookings" ? "booking" : tab === "Guests" ? "guest" : "room"}
                </button>
              )
            )}
          </div>

          {tab === "Overview" && <Overview summary={summary} bookings={bookings} rooms={rooms}
            onNavigate={setTab} onNewBooking={() => setModal({ type: "booking" })} />}
          {tab === "Rooms" && <Rooms rooms={rooms} bookings={bookings} isAdmin={isAdmin} onEdit={(room) => setModal({ type: "room", item: room })}
            onDelete={(room) => window.confirm(`Delete room ${room.number}?`) &&
              perform(() => api(`/rooms/${room.id}`, { method: "DELETE" }), "Room deleted.")}
            onCleaning={(room, status) => perform(() => api(`/rooms/${room.id}/cleaning`, {
              method: "PUT", body: JSON.stringify({ status }),
            }), "Cleaning status updated.")} />}
          {tab === "Housekeeping" && <Housekeeping rooms={rooms} onCleaning={(room, status) =>
            perform(() => api(`/rooms/${room.id}/cleaning`, {
              method: "PUT", body: JSON.stringify({ status }),
            }), "Cleaning status updated.")} />}
          {tab === "Guests" && <Guests guests={guests} isAdmin={isAdmin} query={query} setQuery={setQuery}
            onEdit={(guest) => setModal({ type: "guest", item: guest })}
            onDelete={(guest) => window.confirm(`Delete guest ${guest.name}?`) &&
              perform(() => api(`/guests/${guest.id}`, { method: "DELETE" }), "Guest deleted.")} />}
          {tab === "Bookings" && <Bookings bookings={filteredBookings} query={query} setQuery={setQuery}
            onAction={(booking, action) => perform(() =>
              api(`/bookings/${booking.id}/${action}`, { method: "PUT" }),
            action === "check-in" ? "Guest checked in." : action === "check-out" ? "Guest checked out. Room sent to housekeeping." : "Booking cancelled.")}
            onBill={async (booking) => {
              try {
                const bill = await api(`/payments/${booking.id}/bill`);
                setModal({ type: "bill", item: bill });
              } catch (error) { setNotice(error.message); }
            }} />}
          {tab === "Reports" && <Reports summary={summary} bookings={bookings} />}
          {busy && <div className="sync-label"><span className="spinner" /> Syncing property data…</div>}
        </div>
      </main>

      {notice && <div className="toast" role="status"><span className="toast-check"><Check size={15} /></span>{notice}
        <button onClick={() => setNotice("")} aria-label="Dismiss"><X size={15} /></button></div>}
      {modal && <Modal modal={modal} rooms={rooms} guests={guests} onClose={() => setModal(null)}
        onSave={modal.type === "room" ? saveRoom : modal.type === "guest" ? saveGuest : saveBooking} />}
    </div>
  );
}

function Login({ onSubmit, notice }) {
  return (
    <div className="login-screen">
      <div className="login-decoration"><div className="login-circle circle-one" /><div className="login-circle circle-two" />
        <div className="login-quote"><span className="quote-mark">“</span><p>Hospitality is making your guests feel at home, even when they wish they were.</p><span>— HOTELIER'S HANDBOOK</span></div>
      </div>
      <section className="login-panel">
        <a className="brand login-brand" href="#"><span className="brand-mark"><House size={18} /></span>
          <span className="brand-copy"><strong>haven</strong><small>HOTEL MANAGEMENT</small></span></a>
        <div className="login-content"><p className="eyebrow">WELCOME BACK</p><h1>Your hotel,<br />beautifully in sync.</h1>
          <p className="login-description">Sign in to manage your property and take care of every detail.</p>
          <form onSubmit={onSubmit} className="login-form">
            <label>Username<input name="username" placeholder="Enter your username" autoComplete="username" required /></label>
            <label>Password<input name="password" type="password" placeholder="Enter your password" autoComplete="current-password" required /></label>
            {notice && <p className="form-error">{notice}</p>}
            <button className="button button-primary login-button" type="submit">Sign in <ArrowUpRight size={17} /></button>
          </form>
          <div className="demo-hint"><strong>Demo access</strong><span>Admin: admin / admin123</span><span>Staff: staff / staff123</span></div>
        </div>
        <div className="login-footer">© {new Date().getFullYear()} Haven Hotel · Property management, made simple.</div>
      </section>
    </div>
  );
}

function Overview({ summary, bookings, rooms, onNavigate, onNewBooking }) {
  const latest = [...bookings].sort((a, b) => b.id - a.id).slice(0, 5);
  const occupancy = summary.roomCount ? Math.round((summary.activeBookings / summary.roomCount) * 100) : 0;
  return <>
    <section className="welcome-banner">
      <div><span className="banner-kicker">YOUR PROPERTY AT A GLANCE</span><h2>A lovely day to host.</h2>
        <p>Here’s what’s happening at your hotel today.</p><button className="banner-link" onClick={onNewBooking}>Create a booking <ArrowUpRight size={15} /></button></div>
      <div className="banner-art"><div className="sun" /><div className="hotel-building"><div className="hotel-roof" /><div className="hotel-body"><i /><i /><i /><i /><i /><i /><i /><i /><i /></div><div className="hotel-door" /></div><div className="art-hill" /></div>
      <div className="banner-leaf">✳</div>
    </section>
    <div className="stats-grid">
      <StatCard label="Total rooms" value={summary.roomCount || 0} icon={BedDouble} note={`${availableCount(rooms)} ready to welcome`} tone="sage" />
      <StatCard label="Active bookings" value={summary.activeBookings || 0} icon={CalendarDays} note={`${summary.bookingCount || 0} bookings on record`} tone="peach" />
      <StatCard label="Registered guests" value={summary.guestCount || 0} icon={Users} note="Returning & new guests" tone="blue" />
      <StatCard label="Room revenue" value={money(summary.revenue)} icon={CircleDollarSign} note="Across all reservations" tone="lavender" />
    </div>
    <div className="overview-grid">
      <section className="panel recent-panel">
        <div className="panel-heading"><div><h3>Recent bookings</h3><p>Your latest guest reservations</p></div>
          <button className="text-button" onClick={() => onNavigate("Bookings")}>View all <ArrowUpRight size={15} /></button></div>
        <BookingTable bookings={latest} compact />
      </section>
      <section className="panel occupancy-panel">
        <div className="panel-heading"><div><h3>Room readiness</h3><p>Rooms ready for a new stay</p></div><span className="more-icon"><DoorOpen size={17} /></span></div>
        <div className="occupancy-number">{availableCount(rooms)}<span> / {summary.roomCount || 0}</span></div>
        <div className="progress-track"><div style={{ width: `${occupancy}%` }} /></div>
        <div className="progress-caption"><span>{occupancy}% booked</span><span>{Math.max(0, (summary.roomCount || 0) - availableCount(rooms))} rooms in use or being prepared</span></div>
        <div className="mini-divider" /><div className="ready-row"><span className="ready-dot" /> Clean & ready <strong>{availableCount(rooms)}</strong></div>
        <div className="ready-row"><span className="ready-dot dot-warn" /> Needs attention <strong>{rooms.filter((room) => room.cleaningStatus !== "CLEAN").length}</strong></div>
      </section>
    </div>
  </>;
}

function availableCount(rooms) {
  return rooms.filter((room) => room.cleaningStatus === "CLEAN").length;
}

function StatCard({ label, value, icon: Icon, note, tone }) {
  return <section className="stat-card"><div className="stat-top"><span>{label}</span><span className={`stat-icon ${tone}`}><Icon size={18} /></span></div>
    <div className="stat-value">{value}</div><div className="stat-note"><span className="stat-trend"><ArrowUpRight size={13} /></span>{note}</div></section>;
}

function Rooms({ rooms, bookings, isAdmin, onEdit, onDelete, onCleaning }) {
  const [checkIn, setCheckIn] = useState(today());
  const [checkOut, setCheckOut] = useState(tomorrow());
  const bookedRoomIds = useMemo(() => new Set(bookings.filter((booking) =>
    ["CONFIRMED", "CHECKED_IN"].includes(booking.status)
      && booking.checkInDate < checkOut && booking.checkOutDate > checkIn,
  ).map((booking) => booking.room?.id)), [bookings, checkIn, checkOut]);
  const validDates = checkOut > checkIn;
  return <section className="panel table-panel"><div className="panel-heading"><div><h3>Room directory</h3><p>Room details, rates and readiness</p></div>
    <span className="count-chip">{rooms.length} rooms</span></div>
    <div className="availability-toolbar"><div><strong>Availability</strong><span>Check which rooms are open for your stay</span></div>
      <label>CHECK-IN<input type="date" min={today()} value={checkIn} onChange={(event) => setCheckIn(event.target.value)} /></label>
      <label>CHECK-OUT<input type="date" min={checkIn} value={checkOut} onChange={(event) => setCheckOut(event.target.value)} /></label>
    </div>
    {!validDates && <p className="form-error date-error">Check-out must be after check-in.</p>}
    {rooms.length ? <div className="room-grid">{rooms.map((room) => <article className="room-card" key={room.id}>
      <div className="room-card-top"><span className="room-icon"><BedDouble size={18} /></span><span className="room-number">ROOM {room.number}</span>
        {isAdmin && <button className="icon-button room-menu" title="Edit room" onClick={() => onEdit(room)}><ChevronDown size={16} /></button>}</div>
      <h3>{room.type}</h3><p className="room-meta">Up to {room.capacity} guests <span>·</span> {money(room.rate)} / night</p>
      <div className="room-availability"><span className={`availability-dot ${validDates && room.cleaningStatus === "CLEAN" && !bookedRoomIds.has(room.id) ? "" : "unavailable"}`} />
        {validDates ? room.cleaningStatus !== "CLEAN" ? "Not ready for guests" : bookedRoomIds.has(room.id) ? "Booked for these dates" : "Available for these dates" : "Select valid dates"}
      </div>
      <div className="room-card-footer"><StatusBadge status={room.cleaningStatus} />
        <select aria-label={`Update room ${room.number} cleaning status`} value={room.cleaningStatus}
          onChange={(event) => onCleaning(room, event.target.value)}>
          <option value="CLEAN">Clean</option><option value="NEEDS_CLEANING">Needs cleaning</option><option value="IN_PROGRESS">In progress</option>
        </select>
      </div>
      {isAdmin && <div className="room-admin-actions"><button onClick={() => onEdit(room)}>Edit room</button><button className="danger-text" onClick={() => onDelete(room)}>Delete</button></div>}
    </article>)}</div> : <EmptyState title="No rooms just yet" text="Add your first room to start managing availability." />}</section>;
}

function Housekeeping({ rooms, onCleaning }) {
  const needsWork = rooms.filter((room) => room.cleaningStatus !== "CLEAN");
  return <section className="panel table-panel"><div className="panel-heading"><div><h3>Housekeeping board</h3><p>Keep rooms fresh, ready and welcoming.</p></div>
    <span className="count-chip">{needsWork.length} to prepare</span></div>
    {rooms.length ? <div className="housekeeping-list">{rooms.map((room) => <div className="housekeeping-row" key={room.id}>
      <span className={`housekeeping-icon ${room.cleaningStatus === "CLEAN" ? "is-clean" : ""}`}><Sparkles size={17} /></span>
      <div className="housekeeping-info"><strong>Room {room.number}</strong><span>{room.type}</span></div>
      <StatusBadge status={room.cleaningStatus} />
      <select aria-label={`Update room ${room.number} cleaning status`} value={room.cleaningStatus}
        onChange={(event) => onCleaning(room, event.target.value)}>
        <option value="CLEAN">Clean</option><option value="NEEDS_CLEANING">Needs cleaning</option><option value="IN_PROGRESS">In progress</option>
      </select>
    </div>)}</div> : <EmptyState title="No rooms to show" text="Rooms will appear here once they are added." />}</section>;
}

function Guests({ guests, isAdmin, query, setQuery, onEdit, onDelete }) {
  const visible = guests.filter((guest) => `${guest.name} ${guest.email} ${guest.phone}`.toLowerCase().includes(query.toLowerCase()));
  return <section className="panel table-panel"><div className="panel-heading"><div><h3>Guest directory</h3><p>Guest profiles and contact details</p></div>
    <span className="count-chip">{guests.length} guests</span></div>
    <div className="table-toolbar"><SearchBox query={query} setQuery={setQuery} placeholder="Search guests…" /></div>
    {visible.length ? <div className="table-scroll"><table><thead><tr><th>GUEST</th><th>EMAIL ADDRESS</th><th>PHONE</th><th>PROFILE</th><th /></tr></thead>
      <tbody>{visible.map((guest) => <tr key={guest.id}><td><div className="guest-cell"><span className="guest-avatar">{guest.name.slice(0, 1).toUpperCase()}</span><strong>{guest.name}</strong></div></td>
        <td>{guest.email}</td><td>{guest.phone}</td><td><span className="type-pill">Guest</span></td>
        <td><div className="row-actions"><button onClick={() => onEdit(guest)}>Edit</button>{isAdmin && <button className="danger-text" onClick={() => onDelete(guest)}>Delete</button>}</div></td></tr>)}</tbody></table></div>
      : <EmptyState title={guests.length ? "No guests found" : "No guests yet"} text={guests.length ? "Try a different search." : "Register a guest to get started."} />}</section>;
}

function Bookings({ bookings, query, setQuery, onAction, onBill }) {
  return <section className="panel table-panel"><div className="panel-heading"><div><h3>Booking register</h3><p>Reservations, guest stays and room charges</p></div>
    <span className="count-chip">{bookings.length} bookings</span></div>
    <div className="table-toolbar"><SearchBox query={query} setQuery={setQuery} placeholder="Search bookings…" /></div>
    {bookings.length ? <div className="table-scroll"><table><thead><tr><th>GUEST</th><th>ROOM</th><th>STAY</th><th>AMOUNT</th><th>STATUS</th><th>ACTIONS</th></tr></thead>
      <tbody>{bookings.map((booking) => <tr key={booking.id}><td><div className="guest-cell"><span className="guest-avatar">{booking.guest?.name?.slice(0, 1).toUpperCase()}</span><strong>{booking.guest?.name}</strong></div></td>
        <td><span className="room-tag">Room {booking.room?.number}</span></td>
        <td><span className="stay-dates">{booking.checkInDate}<br /><span>to {booking.checkOutDate}</span></span></td>
        <td><strong className="amount-cell">{money(booking.totalAmount)}</strong></td><td><StatusBadge status={booking.status} /></td>
        <td><div className="row-actions">{booking.status === "CONFIRMED" && <button onClick={() => onAction(booking, "check-in")}>Check in</button>}
          {booking.status === "CHECKED_IN" && <button onClick={() => onAction(booking, "check-out")}>Check out</button>}
          {booking.status === "CONFIRMED" && <button className="danger-text" onClick={() => onAction(booking, "cancel")}>Cancel</button>}
          {booking.status !== "CANCELLED" && <button className="bill-action" onClick={() => onBill(booking)}>Bill</button>}
        </div></td></tr>)}</tbody></table></div>
      : <EmptyState title="No bookings found" text="Try another search or create a booking." />}</section>;
}

function BookingTable({ bookings, compact }) {
  return bookings.length ? <div className={`table-scroll ${compact ? "compact-table" : ""}`}><table><thead><tr><th>GUEST</th><th>ROOM</th><th>CHECK-IN</th><th>STATUS</th></tr></thead>
    <tbody>{bookings.map((booking) => <tr key={booking.id}><td><div className="guest-cell"><span className="guest-avatar">{booking.guest?.name?.slice(0, 1).toUpperCase()}</span><strong>{booking.guest?.name}</strong></div></td>
      <td><span className="room-tag">Room {booking.room?.number}</span></td><td>{booking.checkInDate}</td><td><StatusBadge status={booking.status} /></td></tr>)}</tbody></table></div>
    : <EmptyState title="A little quiet here" text="Your latest bookings will appear here." />;
}

function Reports({ summary, bookings }) {
  const statuses = ["CONFIRMED", "CHECKED_IN", "CHECKED_OUT", "CANCELLED"];
  const max = Math.max(1, ...statuses.map((status) => bookings.filter((booking) => booking.status === status).length));
  return <div className="reports-grid"><section className="panel report-summary"><div className="panel-heading"><div><h3>Property performance</h3><p>A snapshot of your hotel’s activity</p></div><span className="report-icon"><ClipboardList size={18} /></span></div>
    <div className="report-kpis"><div><span>Total bookings</span><strong>{summary.bookingCount || 0}</strong></div><div><span>Active stays</span><strong>{summary.activeBookings || 0}</strong></div>
      <div><span>Guest profiles</span><strong>{summary.guestCount || 0}</strong></div><div><span>Room revenue</span><strong>{money(summary.revenue)}</strong></div></div></section>
    <section className="panel report-chart"><div className="panel-heading"><div><h3>Booking overview</h3><p>Reservations by current status</p></div></div>
      <div className="chart-area">{statuses.map((status) => {
        const count = bookings.filter((booking) => booking.status === status).length;
        return <div className="chart-column" key={status}><span className="chart-count">{count}</span><div className="chart-bar-wrap"><div className={`chart-bar ${status.toLowerCase()}`} style={{ height: `${Math.max(8, (count / max) * 100)}%` }} /></div><span className="chart-label">{status.replace("_", " ").toLowerCase()}</span></div>;
      })}</div></section>
    <section className="panel report-table"><div className="panel-heading"><div><h3>Revenue by booking</h3><p>Room charges for all non-cancelled stays</p></div><strong className="report-total">{money(summary.revenue)}</strong></div>
      {bookings.filter((booking) => booking.status !== "CANCELLED").length
        ? <div className="table-scroll"><table><thead><tr><th>GUEST</th><th>ROOM</th><th>STAY DATES</th><th>STATUS</th><th>CHARGE</th></tr></thead><tbody>
          {bookings.filter((booking) => booking.status !== "CANCELLED").map((booking) => <tr key={booking.id}><td>{booking.guest?.name}</td><td>Room {booking.room?.number}</td><td>{booking.checkInDate} — {booking.checkOutDate}</td><td><StatusBadge status={booking.status} /></td><td><strong>{money(booking.totalAmount)}</strong></td></tr>)}</tbody></table></div>
        : <EmptyState title="No revenue to report" text="Room charges will appear here as bookings are made." />}</section></div>;
}

function SearchBox({ query, setQuery, placeholder }) {
  return <label className="search-box"><Search size={16} /><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder={placeholder} />
    {query && <button onClick={() => setQuery("")} aria-label="Clear search"><X size={14} /></button>}</label>;
}

function StatusBadge({ status }) {
  const labels = { CLEAN: "Clean", NEEDS_CLEANING: "Needs cleaning", IN_PROGRESS: "In progress",
    CONFIRMED: "Confirmed", CHECKED_IN: "Checked in", CHECKED_OUT: "Checked out", CANCELLED: "Cancelled" };
  return <span className={`status-badge status-${status?.toLowerCase().replaceAll("_", "-")}`}><span />{labels[status] || status}</span>;
}

function EmptyState({ title, text }) {
  return <div className="empty-state"><span className="empty-icon"><DoorOpen size={20} /></span><strong>{title}</strong><p>{text}</p></div>;
}

function Modal({ modal, rooms, guests, onClose, onSave }) {
  const editing = modal.item;
  const title = modal.type === "room" ? editing ? "Edit room" : "Add a room"
    : modal.type === "guest" ? editing ? "Edit guest" : "Register a guest"
      : modal.type === "bill" ? "Guest bill" : "Create a booking";
  const [error, setError] = useState("");
  const submit = async (event) => {
    setError("");
    try { await onSave(event); } catch (problem) { setError(problem.message); }
  };
  return <div className="modal-backdrop" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
    <section className="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title">
      <div className="modal-heading"><div><p className="eyebrow">HAVEN HOTEL</p><h2 id="modal-title">{title}</h2></div>
        <button className="icon-button" onClick={onClose} aria-label="Close dialog"><X size={19} /></button></div>
      {modal.type === "bill" ? <div className="bill-content"><div className="bill-brand"><span className="brand-mark"><House size={16} /></span><strong>haven</strong></div>
        <div className="bill-line"><span>Guest</span><strong>{editing.guestName}</strong></div><div className="bill-line"><span>Room</span><strong>{editing.roomNumber}</strong></div>
        <div className="bill-line"><span>Length of stay</span><strong>{editing.nights} {editing.nights === 1 ? "night" : "nights"}</strong></div>
        <div className="bill-line"><span>Rate per night</span><strong>{money(editing.ratePerNight)}</strong></div>
        <div className="bill-total"><span>Total room charges</span><strong>{money(editing.totalAmount)}</strong></div>
        <p className="bill-footnote">Thank you for staying with us.</p><button className="button button-primary full-button" onClick={() => window.print()}>Print bill</button></div>
        : <form onSubmit={submit} className="modal-form">
          {modal.type === "room" && <>
            <div className="form-row"><label>Room number<input name="number" defaultValue={editing?.number} placeholder="e.g. 204" required /></label>
              <label>Room type<input name="type" defaultValue={editing?.type} placeholder="e.g. Deluxe King" required /></label></div>
            <div className="form-row"><label>Rate per night<input name="rate" type="number" min="1" step="0.01" defaultValue={editing?.rate} placeholder="180" required /></label>
              <label>Guest capacity<input name="capacity" type="number" min="1" defaultValue={editing?.capacity || 2} required /></label></div>
          </>}
          {modal.type === "guest" && <>
            <label>Full name<input name="name" defaultValue={editing?.name} placeholder="e.g. Jamie Parker" required /></label>
            <label>Email address<input name="email" type="email" defaultValue={editing?.email} placeholder="jamie@example.com" required /></label>
            <label>Phone number<input name="phone" type="tel" defaultValue={editing?.phone} placeholder="+1 (555) 010-2040" required /></label>
          </>}
          {modal.type === "booking" && <>
            <label>Guest<select name="guestId" required defaultValue=""><option value="" disabled>Select a guest</option>{guests.map((guest) => <option key={guest.id} value={guest.id}>{guest.name} · {guest.email}</option>)}</select></label>
            <label>Room<select name="roomId" required defaultValue=""><option value="" disabled>Select a clean room</option>{rooms.filter((room) => room.cleaningStatus === "CLEAN").map((room) => <option key={room.id} value={room.id}>Room {room.number} · {room.type} · {money(room.rate)}/night</option>)}</select></label>
            <div className="form-row"><label>Check-in<input name="checkInDate" type="date" min={today()} defaultValue={today()} required /></label>
              <label>Check-out<input name="checkOutDate" type="date" min={tomorrow()} defaultValue={tomorrow()} required /></label></div>
            {(!guests.length || !rooms.some((room) => room.cleaningStatus === "CLEAN")) &&
              <p className="inline-hint">Add a guest and ensure at least one room is clean before booking.</p>}
          </>}
          {error && <p className="form-error">{error}</p>}
          <div className="modal-actions"><button type="button" className="button button-secondary" onClick={onClose}>Cancel</button>
            <button className="button button-primary" type="submit">{editing ? "Save changes" : modal.type === "booking" ? "Confirm booking" : modal.type === "guest" ? "Register guest" : "Add room"} <ArrowDownRight size={16} /></button></div>
        </form>}
    </section>
  </div>;
}

function pageSubtitle(tab) {
  return {
    Overview: "Here’s a little look at how things are going.",
    Rooms: "A comfortable stay starts with a room that’s ready.",
    Bookings: "Every stay, handled with care.",
    Guests: "Get to know the people who make your hotel special.",
    Housekeeping: "A little attention to detail goes a long way.",
    Reports: "A clear picture of how your property is doing.",
  }[tab];
}

export default App;
