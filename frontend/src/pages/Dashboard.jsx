import authService from "../services/authService.js";
import {useNavigate} from "react-router-dom";
import {useEffect, useState} from "react";

function Dashboard() {

    const navigate = useNavigate();

    const[user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        const fetchUser = async () => {
            try {
                const currentUser = await authService.getCurrentUser();
                setUser(currentUser);
            } catch (error) {
                setError("Unable to load your account. Please log in again.");

                authService.logout();
                navigate("/login", { replace: true});
            } finally {
                setLoading(false);
            }
        };

        fetchUser();
    }, [navigate]);

    const  handleLogout = () => {
        authService.logout();
        navigate("/login", { replace: true });
    };

    if (loading) {
        return <p>Loading your dashboard...</p>;
    }

    if (error) {
        return <p>{error}</p>;
    }

    return (
        <div className="dashboard-container">
            <header>
                <h1>Savesphere</h1>
                <button onClick={handleLogout}>Logout</button>
            </header>

            <main>
                <h2>Welcome, {user.fullName}!</h2>
                <p>{user.email}</p>

                <p>Your personal finance dashboard.</p>
            </main>
        </div>
    );
}

export default Dashboard;