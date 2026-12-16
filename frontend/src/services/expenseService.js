import api from "./api.js";

const getExpense = async () => {
    const response = await api.get("/api/expense");
    return response.data;
};

const createExpense = async (expenseData) => {
    const response = await api.post("/api/expense", expenseData);
    return response.data;
};

const updateExpense = async (id ,expenseData) => {
    const response = await api.put(`/api/expense/${id}`, expenseData);

    return response.data;
};

const deleteExpense = async (id) => {
    return api.delete(`/api/expense/${id}`);
};

export default {
    getExpense,
    createExpense,
    updateExpense,
    deleteExpense
}

