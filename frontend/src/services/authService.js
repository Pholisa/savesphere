import api from "./api";

const register = async (userData) => {
    return api.post("/api/auth/register", userData);
};

const login = async (credentials) => {
    const response = await api.post("/api/auth/login", credentials);

    const { accessToken, tokenType } = response.data;

    localStorage.setItem("accessToken", accessToken);
    localStorage.setItem("tokenType", tokenType);

    return response.data;
};

const getCurrentUser = async () => {
    const response = await api.get("api/auth/me");
    return response.data;
};

const logout = () => {
    localStorage.removeItem("accessToken");
    localStorage.removeItem("tokenType");
};

export default {
    register,
    login,
    getCurrentUser,
    logout
};