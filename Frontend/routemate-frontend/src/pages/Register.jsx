
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import axios from "axios";
import {
  Bike,
  User,
  Mail,
  Phone,
  Lock,
  ArrowRight,
} from "lucide-react";
import "./Register.css";

function Register() {
  const [role, setRole] = useState("PASSENGER");
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handleRegister = async (e) => {
    e.preventDefault();

    setError("");
    setSuccess("");

    // Validate mobile number
    if (!/^[0-9]{10}$/.test(phone)) {
      setError("Please enter a valid 10-digit mobile number.");
      return;
    }

    setLoading(true);

    try {
      await axios.post(
        "http://localhost:8081/api/auth/register",
        {
          name,
          email,
          phone,
          password,
          role,
        }
      );

      setSuccess("Account created successfully! Redirecting to login...");

      setTimeout(() => {
        navigate("/login");
      }, 1500);

    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data?.error ||
        "Registration failed. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-page">
      <div className="register-card">

        <div className="register-logo">
          <Bike size={35} />
          <h2>Route<span>Mate</span></h2>
        </div>

        <h1>Create Account</h1>

        <p className="register-subtitle">
          Join RouteMate and start your journey.
        </p>

        <div className="register-role">
          <button
            type="button"
            className={role === "PASSENGER" ? "active" : ""}
            onClick={() => setRole("PASSENGER")}
          >
            Passenger
          </button>

          <button
            type="button"
            className={role === "DRIVER" ? "active" : ""}
            onClick={() => setRole("DRIVER")}
          >
            Driver
          </button>
        </div>

        <form onSubmit={handleRegister}>

          <label>Full Name</label>
          <div className="register-input">
            <User size={18} />
            <input
              type="text"
              placeholder="Enter your full name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />
          </div>

          <label>Email Address</label>
          <div className="register-input">
            <Mail size={18} />
            <input
              type="email"
              placeholder="Enter your email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <label>Phone Number</label>
          <div className="register-input">
            <Phone size={18} />
            <input
              type="tel"
              inputMode="numeric"
              maxLength={10}
              placeholder="Enter your 10-digit phone number"
              value={phone}
              onChange={(e) =>
                setPhone(e.target.value.replace(/\D/g, "").slice(0, 10))
              }
              required
            />
          </div>

          <label>Password</label>
          <div className="register-input">
            <Lock size={18} />
            <input
              type="password"
              placeholder="Create a password (minimum 8 characters)"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              minLength={8}
              required
            />
          </div>

          {error && (
            <p className="register-error">{error}</p>
          )}

          {success && (
            <p className="register-success">{success}</p>
          )}

          <button
            type="submit"
            className="register-button"
            disabled={loading}
          >
            {loading ? "Creating account..." : "Create Account"}
            {!loading && <ArrowRight size={18} />}
          </button>

        </form>

        <p className="register-login">
          Already have an account? <Link to="/login">Sign in</Link>
        </p>

      </div>
    </div>
  );
}

export default Register;
