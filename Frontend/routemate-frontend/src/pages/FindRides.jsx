
import { Link } from "react-router-dom";
import { Bike, ArrowLeft } from "lucide-react";

function FindRides() {
  return (
    <div style={{ padding: "40px", fontFamily: "Arial, sans-serif" }}>
      <Link to="/dashboard" style={{ textDecoration: "none" }}>
        <ArrowLeft size={18} /> Back to Dashboard
      </Link>

      <h1>Find Rides</h1>
      <p>Search for available bike rides on RouteMate.</p>

      <div style={{ marginTop: "40px", textAlign: "center" }}>
        <Bike size={45} />
        <h3>Ride search coming next!</h3>
        <p>We'll connect this page to your backend.</p>
      </div>
    </div>
  );
}

export default FindRides;
