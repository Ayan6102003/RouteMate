
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import axios from "axios";
import { Bike, Mail, Lock, ArrowRight } from "lucide-react";
import "./Login.css";

function Login() {
  const [role, setRole] = useState("PASSENGER");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const response = await axios.post(
        "http://localhost:8081/api/auth/login",
        {
          email,
          password,
        }
      );

      const user = response.data;

      if (user.role !== role) {
        setError(`This account is registered as ${user.role}. Please select the correct role.`);
        setLoading(false);
        return;
      }

      localStorage.setItem("token", user.token);
      localStorage.setItem("user", JSON.stringify(user));

      navigate("/dashboard");
    } catch (err) {
      setError(
        err.response?.data?.message || "Login failed. Please check your credentials."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-logo">
          <Bike size={35} />
          <h2>Route<span>Mate</span></h2>
        </div>

        <h1>Welcome back!</h1>
        <p className="login-subtitle">
          Sign in to continue your journey.
        </p>

        <div className="login-role">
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

        <form onSubmit={handleLogin}>
          <label>Email address</label>
          <div className="login-input">
            <Mail size={19} />
            <input
              type="email"
              placeholder="Enter your email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <label>Password</label>
          <div className="login-input">
            <Lock size={19} />
            <input
              type="password"
              placeholder="Enter your password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          {error && <p className="login-error">{error}</p>}

          <div className="login-options">
            <label className="remember">
              <input type="checkbox" /> Remember me
            </label>
            <a href="#">Forgot password?</a>
          </div>

          <button
            type="submit"
            className="login-button"
            disabled={loading}
          >
            {loading ? "Signing in..." : "Sign In"}
            {!loading && <ArrowRight size={18} />}
          </button>
        </form>

        <p className="register-link">
          Don't have an account? <Link to="/register">Create account</Link>
        </p>
      </div>
    </div>
  );
}

export default Login;
