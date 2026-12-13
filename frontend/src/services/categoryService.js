import api from "./api.js";

const getCategories = async () => {
    const response = await api.get("./api/categories");
    return response.data;
};

const createCategory = async (categoryData) => {
    const response = await api.post("/api/categories", categoryData);
    return response.data;
};

const updateCategory = async (id, categoryData) => {
    const response = await api.put(`/api/categories/${id}`, categoryData);
    return response.data;
}

const deleteCategory = async (id) => {
    return api.delete(`/api/categories/${id}`);
}

export default {
    getCategories,
    createCategory,
    updateCategory,
    deleteCategory
}