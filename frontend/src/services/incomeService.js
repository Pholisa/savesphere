import api from "./api.js";

const getIncome = async () => {
    const response =  await api.get("/api/income");
    console.log("API income data:", response.data);
    return response.data ??[];
};

const createIncome = async (incomeData) => {
    const response = await api.post("/api/income", incomeData);
    return response.data;
};

const updateIncome = async (id, incomeData) => {
    const response = await api.put(`/api/income/${id}`, incomeData);
    return response.data;
};

const deleteIncome = async (id) => {
    return api.delete(`/api/income/${id}`);
};

export default {
    getIncome,
    createIncome,
    updateIncome,
    deleteIncome
}