import { useState } from "react";
import authService from "../services/authService.js";
import { useNavigate} from "react-router-dom";

function Register() {

    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        fullName: "",
        email: "",
        password: ""
    });

    const handleChange = (event) => {
        setFormData({
            ...formData,
            [event.target.name]: event.target.value
        });
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        try{
            await authService.register(formData);

            navigate("/login");

        } catch(error) {
            console.error("Registration failed:", error);
        }
    };
    
    return (
        <div className="register-container">
            <div className="register-card">
            <h1>Create your account</h1>
            <p>Start managing your finances with SaveSphere.</p>

                <form onSubmit={handleSubmit}>

                    <label>Full name</label>
                    <input
                        type="text"
                        name="fullName"
                        placeholder="Enter your full name"
                        value={formData.fullName}
                        onChange={handleChange}
                    />

                    <label>Email Address</label>
                    <input
                        type="email"
                        name="email"
                        placeholder="Enter your email"
                        value={formData.email}
                        onChange={handleChange}
                    />

                    <label>Password</label>
                    <input
                        type="password"
                        name="password"
                        placeholder="Create a password"
                        value={formData.password}
                        onChange={handleChange}
                    />

                    <button type="submit">Create Account</button>

                </form>
            </div>
        </div>
    );
}

export default Register;