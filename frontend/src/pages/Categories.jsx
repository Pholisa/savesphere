import { useState, useEffect } from "react";
import categoryService from "../services/categoryService.js";

function Categories() {
    const [categories, setCategories] = useState([]);
    const [formData, setFormData] = useState({
        categoryName: "",
        type: "EXPENSE"
    });

    const [editingId, setEditingId] = useState(null);
    const [error, setError] = useState("");

    const fetchCategories = async () => {
        try {
            const data = await categoryService.getCategories();
            setCategories(data);
        } catch(error) {
            setError("Unable to load categories.");
            console.error(error);
        }
    };

    useEffect(() => {
        fetchCategories();
    }, []);

    const handleChange = (event) => {
        setFormData({
            ...formData,
            [event.target.name]: event.target.value
        });
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError("");

        try {
            if (editingId) {
                await categoryService.updateCategory(editingId, formData);
            } else {
                await categoryService.createCategory(formData);
            }

            setFormData({
                categoryName: "",
                type: "EXPENSE"
            });

            setEditingId(null);
            fetchCategories();
        } catch (error) {
            setError(
                error.reponse?.data?.message ||
                "Unable to save category."
            );
        }
    };

    const handleEdit = (category) => {
        setEditingId(category.id);

        setFormData({
            categoryName: category.categoryName,
            type: category.type
        });
    };

    const handleDelete = async (id) => {
        if (!window.confirm("Are you sure you want to delete this category?")) {
            return;
        }

        try {
            await categoryService.deleteCategory(id);
            fetchCategories();
        } catch (error) {
            setError(
                error.response?.data?.message ||
                "Unable to delete category."
            );
        }
    };

    const cancelEdit = () => {
        setEditingId(null);
        setFormData({
            categoryName: "",
            type: "EXPENSE"
        });
    };

    return (
        <div className="page-container">
            <h1>Categories</h1>
            <p>Manage your income and expense categories.</p>

            {error && <p className="error-message">{error}</p>}

            <form onSubmit={handleSubmit} className="data-form">
                <h2>{editingId ? "Edit Category" : "Add Category"}</h2>

                <label>Category name</label>
                <input
                    type="text"
                    name="categoryName"
                    value={formData.categoryName}
                    onChange={handleChange}
                    placeholder="Please enter category name"
                    required
                />

                <label>Category type</label>
                <select
                    name="type"
                    value={formData.type}
                    onChange={handleChange}
                    >
                <option value="INCOME">Income</option>
                <option value="EXPENSE">Expense</option>
                </select>

                <button type="submit">
                    {editingId ? "Update Category" : "Add Category"}
                </button>

                {editingId && (
                    <button type = "button" onClick={cancelEdit}>
                        Cancel
                    </button>
                )}
            </form>

            <div className="category-list">
                <h2>Your Categories</h2>

                {categories.map((category) => (
                    <div className="category-item" key={category.id}>
                        <div>
                            <strong>{category.categoryName}</strong>
                            <p>{category.type}</p>
                            {category.systemCategory && (
                                <small>System category</small>
                                )}
                        </div>

                        {!category.systemCategory && (
                            <div>
                                <button onClick={() => handleEdit(category)}>
                                    Edit
                                </button>

                                <button onClick={() => handleDelete(category.id)}>
                                    Delete
                                </button>
                            </div>
                        )}
                    </div>
                ))}


            </div>
        </div>
    );
}

export default Categories;