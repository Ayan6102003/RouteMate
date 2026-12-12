
import { useState } from "react";
import {
  MapPin,
  Bike,
  Wallet,
  Bell,
  User,
  Search,
  ArrowRight,
  Navigation,
  ShieldCheck,
  Clock,
} from "lucide-react";
import "./App.css";

function Dashboard() {
  const [role, setRole] = useState("PASSENGER");

  return (
    <div className="app">
      <aside className="sidebar">
        <h2 className="logo">Route<span>Mate</span></h2>

        <div className="role-switch">
          <button
            className={role === "PASSENGER" ? "active" : ""}
            onClick={() => setRole("PASSENGER")}
          >
            Passenger
          </button>
          <button
            className={role === "DRIVER" ? "active" : ""}
            onClick={() => setRole("DRIVER")}
          >
            Driver
          </button>
        </div>

        <nav>
          <a className="selected"><MapPin size={19} /> Dashboard</a>
          <a><Bike size={19} /> {role === "DRIVER" ? "My Rides" : "Find Rides"}</a>
          <a><Wallet size={19} /> Wallet</a>
          <a><Bell size={19} /> Notifications</a>
          <a><User size={19} /> Profile</a>
        </nav>

        <div className="sidebar-bottom">
          <ShieldCheck size={19} />
          <span>Safe rides. Better journeys.</span>
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <span className="welcome">Welcome back!</span>
            <h2>{role === "DRIVER" ? "Driver Dashboard" : "Passenger Dashboard"}</h2>
          </div>

          <div className="top-actions">
            <button className="icon-button"><Bell /></button>
            <div className="avatar">A</div>
          </div>
        </header>

        <section className="hero">
          <div>
            <span className="eyebrow">YOUR JOURNEY STARTS HERE</span>
            <h1>
              {role === "DRIVER"
                ? "Ready to drive?"
                : "Where would you like to go?"}
            </h1>
            <p>
              {role === "DRIVER"
                ? "Create a ride and connect with passengers."
                : "Find affordable bike rides and travel smarter."}
            </p>
          </div>
          <div className="hero-icon"><Bike size={75} /></div>
        </section>

        {role === "PASSENGER" ? (
          <section className="search-card">
            <h3>Find your next ride</h3>

            <div className="search-fields">
              <label>
                <MapPin size={19} />
                <input placeholder="Enter starting location" />
              </label>

              <label>
                <Navigation size={19} />
                <input placeholder="Enter destination" />
              </label>

              <button className="primary-button">
                <Search size={18} /> Search Rides
              </button>
            </div>
          </section>
        ) : (
          <section className="search-card">
            <h3>Create a new ride</h3>
            <p>Set your starting point, destination and departure time.</p>
            <button className="primary-button">
              <Bike size={18} /> Create Ride <ArrowRight size={18} />
            </button>
          </section>
        )}

        <section className="stats">
          <div className="stat-card">
            <div className="stat-icon blue"><Bike /></div>
            <span>Total Rides</span>
            <h2>0</h2>
          </div>

          <div className="stat-card">
            <div className="stat-icon green"><Wallet /></div>
            <span>Wallet Balance</span>
            <h2>₹0.00</h2>
          </div>

          <div className="stat-card">
            <div className="stat-icon orange"><Clock /></div>
            <span>Pending Bookings</span>
            <h2>0</h2>
          </div>
        </section>

        <section className="bottom-section">
          <div>
            <h3>
              {role === "DRIVER" ? "Your recent rides" : "Available rides"}
            </h3>
            <p className="muted">Your ride information will appear here.</p>
            <div className="empty-state">
              <Bike size={36} />
              <p>No rides to display yet</p>
            </div>
          </div>
        </section>
      </main>
    </div>
  );
}

export default Dashboard;
