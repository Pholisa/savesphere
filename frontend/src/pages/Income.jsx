import { useState, useEffect } from "react";
import incomeService from "../services/incomeService.js";
import categoryService from "../services/categoryService.js";


function Income() {
    const [ income, setIncome] = useState([]);
    const [categories, setCategories] = useState([]);

    const [formData, setFormData] = useState({
        amount: "",
        incomeDate: "",
        description: "",
        categoryId: ""
    });

    const [editingId, setEditingId] = useState(null);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);

    //Loading income records and categories
    const fetchData = async () => {

        try {
            const [incomeData, categoryData] = await Promise.all([
                incomeService.getIncome(),
                categoryService.getCategories()
            ]);

            console.log("Income response:", incomeData);
            console.log("Category response:", categoryData);

            setIncome(Array.isArray(incomeData) ? incomeData : []);
            setCategories(
                categoryData.filter(
                    (category) => category.type === "INCOME"
                )
            );
        } catch(error) {
            setError("Unable to load income records.")
            console.error(error);
        } finally {
            setLoading(false);
        }

    };

    useEffect(() => {
        fetchData();
    }, []);

    // Update form values
    const handleChange = (event) => {
        setFormData({
            ...formData,
            [event.target.name]: event.target.value
        });
    };

    // Add or update income
    const handleSubmit = async (event) => {
        event.preventDefault();
        console.log("Income form submitted:", formData);
        setError("");

        try {
            const incomeData = {
                ...formData,
                amount: Number (formData.amount),
                categoryId: Number(formData.categoryId)
            };

            if (editingId) {
                await incomeService.updateIncome(editingId, incomeData);
            } else {
                await incomeService.createIncome(incomeData);
            }

            resetForm();
            await fetchData();
        } catch(error) {
            setError(
                error.response?.data?.message ||
                "Unable to save income record."
            );
        }
    };

    // Populate from when editing
    const handleEdit = (record) => {
        setEditingId(record.id);

        setFormData({
            amount: record.amount,
            incomeDate: record.incomeDate,
            description: record.description,
            categoryId: String(record.categoryId || "")
        });

        window.scrollTo({top: 0, behavior: "smooth"});
    };

    // Delete income
    const handleDelete = async (id) => {
        if(!window.confirm("Are you sure you want to delete this income record?")) {
            return;
        }

        try {
            await incomeService.deleteIncome(id);
            await fetchData();
        } catch (error) {
            setError(
                error.response?.data?.message ||
                "Unable to delete income record."
            );
        }
    };

    const resetForm = () => {
        setEditingId(null);

        setFormData({
            amount: "",
            incomeDate: "",
            description: "",
            categoryId: ""
        });
    };

    // Format values as South African rand
    const formatCurrency = (amount) => {
        return new Intl.NumberFormat("en-ZA", {
            style: "currency",
            currency: "ZAR"
        }).format(amount);
    };

    const totalIncome = income.reduce(
        (total, record) => total + Number(record.amount),
        0
    );

    if(loading) {
        return <p>Loading income records...</p>;
    }

    return (
        <div className="page-container">
            <h1>Income</h1>
            <p>Track and manage your income.</p>

            {error && <p className="error-message">{error}</p>}

            <div className="income-summary">
                <h2>Total Income</h2>
                <h1>{formatCurrency(totalIncome)}</h1>
            </div>

            <form onSubmit={handleSubmit} className="data-form">
                <h2>{editingId ? "Edit Income" : "Add Income"}</h2>

                <label>Amount (R)</label>
                <input
                    type="number"
                    name="amount"
                    value={formData.amount}
                    onChange={handleChange}
                    placeholder="Enter amount"
                    min="0.01"
                    step="0.01"
                    required
                />

                <label>Date</label>
                <input
                    type="date"
                    name="incomeDate"
                    value={formData.incomeDate}
                    onChange={handleChange}
                    required
                />

                <label>Description</label>
                <input
                    type="text"
                    name="description"
                    value={formData.description}
                    onChange={handleChange}
                    placeholder="e.g. Monthly salary"
                />

                <label>Category</label>
                <select
                    name="categoryId"
                    value={formData.categoryId}
                    onChange={handleChange}
                    required
                >
                    <option value="">Select a category</option>

                    {categories.map((category) => (
                        <option key={category.id} value={category.id}>
                            {category.categoryName}
                        </option>
                    ))}
                </select>

                <button type="submit">
                    {editingId ? "Update Income" : "Add Income"}
                </button>

                {editingId && (
                    <button type="button" onClick={resetForm}>
                        Cancel
                    </button>
                )}
            </form>

            <div className="income-list">
                <h2>Income History</h2>

                {income.length === 0 ? (
                    <p>No income records yet. Add your first income record.</p>
                ) : (
                    income.map((record) => (
                        <div className="income-item" key={record.id}>
                            <div>
                                <strong>{record.description || "Income"}</strong>
                                <p>{record.categoryName}</p>
                                <small>{record.incomeDate}</small>
                            </div>

                            <div>
                                <strong>
                                    {formatCurrency(record.amount)}
                                </strong>

                                <div>
                                    <button onClick={() => handleEdit(record)}>
                                        Edit
                                    </button>

                                    <button onClick={() => handleDelete(record.id)}>
                                        Delete
                                    </button>
                                </div>
                            </div>
                        </div>
                    ))
                )}
            </div>
        </div>
    );
}

export default Income;