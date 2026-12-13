
import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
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
  LogOut,
} from "lucide-react";
import axios from "axios";
import "./App.css";

function getUserRole() {
  const storedRole = localStorage.getItem("role");

  if (storedRole) {
    const normalized = storedRole.toUpperCase().replace("ROLE_", "");

    if (normalized === "DRIVER" || normalized === "PASSENGER") {
      return normalized;
    }
  }

  const token =
    localStorage.getItem("token") ||
    localStorage.getItem("accessToken") ||
    localStorage.getItem("jwt");

  if (token && token.split(".").length === 3) {
    try {
      const payload = JSON.parse(atob(token.split(".")[1]));

      const jwtRole = (payload.role || payload.roles?.[0] || "")
        .toString()
        .toUpperCase()
        .replace("ROLE_", "");

      if (jwtRole === "DRIVER" || jwtRole === "PASSENGER") {
        return jwtRole;
      }
    } catch {
      // Fallback below
    }
  }

  return "PASSENGER";
}

function Dashboard() {
  const role = getUserRole();

  const storedUser = JSON.parse(
    localStorage.getItem("user") || "{}"
  );

  const driverId = storedUser.id;

  const [activeTab, setActiveTab] = useState("dashboard");
  const [rides, setRides] = useState([]);
  const [ridesLoading, setRidesLoading] = useState(false);
  const [ridesError, setRidesError] = useState("");
  const [refreshTrigger, setRefreshTrigger] = useState(0);

  const [sourceSearch, setSourceSearch] = useState("");
  const [destinationSearch, setDestinationSearch] = useState("");

  const navigate = useNavigate();

  // Fetch rides when Passenger or Driver opens the Rides tab
  useEffect(() => {
    if (activeTab !== "rides") {
      return;
    }

    if (role === "DRIVER" && !driverId) {
      setRidesError("Unable to identify your driver account. Please log in again.");
      return;
    }

    const fetchRides = async () => {
      setRidesLoading(true);
      setRidesError("");

      try {
        const token =
          localStorage.getItem("token") ||
          localStorage.getItem("accessToken") ||
          localStorage.getItem("jwt");

        const endpoint =
          role === "DRIVER"
            ? `http://localhost:8081/api/rides/driver/${driverId}`
            : "http://localhost:8081/api/rides/available";

        const response = await axios.get(endpoint, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        });

        setRides(response.data);
      } catch (error) {
        setRidesError(
          error.response?.data?.message ||
          "Unable to load rides."
        );
      } finally {
        setRidesLoading(false);
      }
    };

    fetchRides();
  }, [activeTab, role, driverId, refreshTrigger]);

  const handleNavClick = (e, tab) => {
    e.preventDefault();
    setActiveTab(tab);
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("accessToken");
    localStorage.removeItem("jwt");
    localStorage.removeItem("role");
    localStorage.removeItem("user");

    navigate("/login", { replace: true });
  };

  const ridesLabel = role === "DRIVER" ? "My Rides" : "Find Rides";

  const pageTitle = {
    dashboard: role === "DRIVER" ? "Driver Dashboard" : "Passenger Dashboard",
    rides: ridesLabel,
    wallet: "Wallet",
    notifications: "Notifications",
    profile: "Profile",
  }[activeTab];

  return (
    <div className="app">
      <aside className="sidebar">
        <h2 className="logo">
          Route<span>Mate</span>
        </h2>

        <div className="role-switch" title={`Logged in as ${role}`}>
          <button
            type="button"
            className={role === "PASSENGER" ? "active" : "locked"}
            disabled={role !== "PASSENGER"}
          >
            Passenger
          </button>

          <button
            type="button"
            className={role === "DRIVER" ? "active" : "locked"}
            disabled={role !== "DRIVER"}
          >
            Driver
          </button>
        </div>

        <nav>
          <a
            href="#dashboard"
            className={activeTab === "dashboard" ? "selected" : ""}
            onClick={(e) => handleNavClick(e, "dashboard")}
          >
            <MapPin size={19} /> Dashboard
          </a>

          <a
            href="#rides"
            className={activeTab === "rides" ? "selected" : ""}
            onClick={(e) => handleNavClick(e, "rides")}
          >
            <Bike size={19} /> {ridesLabel}
          </a>

          <a
            href="#wallet"
            className={activeTab === "wallet" ? "selected" : ""}
            onClick={(e) => handleNavClick(e, "wallet")}
          >
            <Wallet size={19} /> Wallet
          </a>

          <a
            href="#notifications"
            className={activeTab === "notifications" ? "selected" : ""}
            onClick={(e) => handleNavClick(e, "notifications")}
          >
            <Bell size={19} /> Notifications
          </a>

          <a
            href="#profile"
            className={activeTab === "profile" ? "selected" : ""}
            onClick={(e) => handleNavClick(e, "profile")}
          >
            <User size={19} /> Profile
          </a>
        </nav>

        <button
          type="button"
          className="logout-button"
          onClick={handleLogout}
        >
          <LogOut size={17} /> Logout
        </button>

        <div className="sidebar-bottom">
          <ShieldCheck size={19} />
          <span>Safe rides. Better journeys.</span>
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <span className="welcome">Welcome back!</span>
            <h2>{pageTitle}</h2>
          </div>

          <div className="top-actions">
            <button
              type="button"
              className="icon-button"
              onClick={() => setActiveTab("notifications")}
              aria-label="Notifications"
            >
              <Bell />
            </button>

            <button
              type="button"
              className="avatar"
              onClick={() => setActiveTab("profile")}
              aria-label="Profile"
            >
              A
            </button>
          </div>
        </header>

        {activeTab === "dashboard" && (
          <>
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

              <div className="hero-icon">
                <Bike size={75} />
              </div>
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

                  <button
                    type="button"
                    className="primary-button"
                    onClick={() => setActiveTab("rides")}
                  >
                    <Search size={18} /> Search Rides
                  </button>
                </div>
              </section>
            ) : (
              <section className="search-card">
                <h3>Create a new ride</h3>

                <p>
                  Set your starting point, destination and departure time.
                </p>

                <button
                  type="button"
                  className="primary-button"
                  onClick={() => setActiveTab("createRide")}
                >
                  <Bike size={18} /> Create Ride <ArrowRight size={18} />
                </button>
              </section>
            )}

            <section className="stats">
              <div className="stat-card">
                <div className="stat-icon blue">
                  <Bike />
                </div>
                <span>Total Rides</span>
                <h2>0</h2>
              </div>

              <div className="stat-card">
                <div className="stat-icon green">
                  <Wallet />
                </div>
                <span>Wallet Balance</span>
                <h2>₹0.00</h2>
              </div>

              <div className="stat-card">
                <div className="stat-icon orange">
                  <Clock />
                </div>
                <span>Pending Bookings</span>
                <h2>0</h2>
              </div>
            </section>

            <section className="bottom-section">
              <div>
                <h3>
                  {role === "DRIVER" ? "Your recent rides" : "Available rides"}
                </h3>

                <p className="muted">
                  Your ride information will appear here.
                </p>

                <div className="empty-state">
                  <Bike size={36} />
                  <p>No rides to display yet</p>
                </div>
              </div>
            </section>
          </>
        )}

        {activeTab === "rides" && (
          <section className="bottom-section">
            <div className="rides-heading">
              <h3>{ridesLabel}</h3>

              <button
                className="refresh-rides-btn"
                onClick={() => setRefreshTrigger((prev) => prev + 1)}
                type="button"
              >
                Refresh
              </button>
            </div>

            <p className="muted">
              {role === "DRIVER"
                ? "Rides you have created and their booking status."
                : "Available rides matching your journey."}
            </p>

            {role === "PASSENGER" && (
              <div className="ride-search">
                <div className="search-input-group">
                  <label>From</label>

                  <input
                    type="text"
                    placeholder="Enter source location"
                    value={sourceSearch}
                    onChange={(e) => setSourceSearch(e.target.value)}
                  />
                </div>

                <div className="search-input-group">
                  <label>To</label>

                  <input
                    type="text"
                    placeholder="Enter destination location"
                    value={destinationSearch}
                    onChange={(e) => setDestinationSearch(e.target.value)}
                  />
                </div>
              </div>
            )}

            {ridesLoading && (
              <div className="empty-state">
                <p>Loading rides...</p>
              </div>
            )}

            {!ridesLoading && ridesError && (
              <div className="empty-state">
                <p>{ridesError}</p>
              </div>
            )}

            {!ridesLoading && !ridesError && rides.length === 0 && (
              <div className="empty-state">
                <Bike size={36} />

                <p>
                  {role === "DRIVER"
                    ? "You haven't created any rides yet."
                    : "No available rides at the moment."}
                </p>
              </div>
            )}

            {!ridesLoading && !ridesError && rides.length > 0 && (
              <div className="rides-list">
                {rides
                  .filter((ride) => {
                    const sourceMatches = ride.source
                      ?.toLowerCase()
                      .includes(sourceSearch.trim().toLowerCase());

                    const destinationMatches = ride.destination
                      ?.toLowerCase()
                      .includes(destinationSearch.trim().toLowerCase());

                    return sourceMatches && destinationMatches;
                  })
                  .map((ride) => (
                    <div className="ride-card" key={ride.id}>
                      <div className="ride-card-header">
                        <h4>
                          {ride.source} <ArrowRight size={16} /> {ride.destination}
                        </h4>

                        <span>{ride.status}</span>
                      </div>

                      <p>
                        <User size={16} /> {ride.driver?.name || "Driver"}
                      </p>

                      <p>
                        <Clock size={16} />{" "}
                        {new Date(ride.departureTime).toLocaleString()}
                      </p>

                      <div className="ride-card-details">
                        <span>Distance: {ride.distanceKm} km</span>
                        <span>Fare: ₹{ride.baseFare}</span>
                        <span>Seats: {ride.availableSeats}</span>
                      </div>
                    </div>
                  ))}

                {rides.filter((ride) => {
                  const sourceMatches = ride.source
                    ?.toLowerCase()
                    .includes(sourceSearch.trim().toLowerCase());

                  const destinationMatches = ride.destination
                    ?.toLowerCase()
                    .includes(destinationSearch.trim().toLowerCase());

                  return sourceMatches && destinationMatches;
                }).length === 0 && (
                  <div className="empty-state">
                    <p>No rides match your search.</p>
                  </div>
                )}
              </div>
            )}
          </section>
        )}

        {activeTab === "wallet" && (
          <>
            <section className="stats">
              <div className="stat-card">
                <div className="stat-icon green">
                  <Wallet />
                </div>
                <span>Available Balance</span>
                <h2>₹0.00</h2>
              </div>

              <div className="stat-card">
                <div className="stat-icon blue">
                  <Bike />
                </div>
                <span>Total Spent / Earned</span>
                <h2>₹0.00</h2>
              </div>

              <div className="stat-card">
                <div className="stat-icon orange">
                  <Clock />
                </div>
                <span>Pending Settlements</span>
                <h2>₹0.00</h2>
              </div>
            </section>

            <section className="bottom-section">
              <h3>Recent Transactions</h3>

              <p className="muted">
                Your wallet activity will appear here.
              </p>

              <div className="empty-state">
                <Wallet size={36} />
                <p>No wallet transactions yet</p>
              </div>
            </section>
          </>
        )}

        {activeTab === "notifications" && (
          <section className="bottom-section">
            <h3>Notifications</h3>

            <p className="muted">
              Ride updates and booking alerts.
            </p>

            <div className="empty-state">
              <Bell size={36} />
              <p>No notifications yet</p>
            </div>
          </section>
        )}

        {activeTab === "profile" && (
          <section className="search-card">
            <h3>Account Profile</h3>

            <p>
              Active mode: {role === "DRIVER" ? "Driver" : "Passenger"}
            </p>

            <button
              type="button"
              className="primary-button"
              onClick={() => setActiveTab("dashboard")}
            >
              Back to Dashboard
            </button>
          </section>
        )}
      </main>
    </div>
  );
}

export default Dashboard;
