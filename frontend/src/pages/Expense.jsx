import { useState, useEffect } from "react";
import expenseService from "../services/expenseService.js";
import categoryService from "../services/categoryService.js";

function Expense() {
    const [expense, setExpense] = useState([]);
    const [categories, setCategories] = useState([]);

    const [formData, setFormData] = useState({
        amount: "",
        expenseDate: "",
        description: "",
        categoryId: ""
    });

    const [editingId, setEditingId] = useState(null);
    const [error , setError] = useState("");
    const [loading, setLoading] = useState(true);

    // Loading expense records and categories
    const fetchData = async () => {

        try{
            const [expenseData, categoryData] = await Promise.all([
                expenseService.getExpense(),
                categoryService.getCategories()
            ]);

            setExpense(expenseData);
            setCategories(
                categoryData.filter(
                    (category) => category.type === "EXPENSE"
                )
            );
        } catch(error) {
            setError("Unable to load expense records");
            console.error(error);
        } finally {
            setLoading(false);
        }

    };

    useEffect(() => {
        fetchData()
    }, []);

    // Update form values
    const handleChange = async (event) => {
        setFormData({
            ...formData,
            [event.target.name]: event.target.value
        });
};
    // Add and update expense
    const handleSubmit = async (event) => {
        event.preventDefault();
        setError("");

        try {
            const expensedData = {
                ...formData,
                amount: Number (formData.amount),
                categoryId: Number (formData.categoryId)
            };

            if(editingId){
                await expenseService.updateExpense(editingId, expensedData);
            } else {
                await expenseService.createExpense(expensedData);
            }

            resetForm();
            await fetchData();
        } catch (error){
            setError(error.response?.data?.message ||
                "Unable to save expense record");
        }
    };

    // Populate form when editing
    const handleEdit= (record) => {
        setEditingId(record.id);

        setFormData({

            amount: record.amount,
            expenseDate: record.expenseDate,
            description: record.description,
            categoryId: String(record.categoryId || "")

    });

        window.scrollTo({Top: 0, behavior: "smooth"});

    }

    // Delete Expense
    const handleDelete = async(id) => {
        if(!window.confirm("Are you sure want to delete this expense record")){
            return;
        }

        try {
            await expenseService.deleteExpense(id);
            await fetchData();
        } catch(error) {
            setError(error.response?.data?.message ||
            "Unable to delete expense record");
        }
    };

    const resetForm = () => {
        setEditingId(null);

        setFormData({
            amount: "",
            expenseDate: "",
            description: "",
            categoryId: ""
        });
    };

    // Format values to South African currency
    const formatCurrency =  (amount) => {
        return new Intl.NumberFormat("en-ZA", {
            style: "currency",
            currency: "ZAR"
        }).format(amount);
    };

    const totalExpense = expense.reduce(
        (total, record) => total + Number(record.amount),
        0
    );

    if(loading) {
        return <p>Loading expense records... </p>;
    }

    return (
        <div className="page-container">
            <h1>Expense</h1>
            <p>Track and manage your expense</p>

            {error && <p className="error-message">{error}</p>}

            <div className="expense-summary">
                <h2>Total Expense</h2>
                <h1>{formatCurrency(totalExpense)}</h1>
            </div>

            <form onSubmit={handleSubmit} className="data-form">
                <h2>{editingId ? "Edit Expense" : "Add Expense"}</h2>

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


                <label>Expense Date</label>
                <input
                    type="date"
                    name="expenseDate"
                    value={formData.expenseDate}
                    onChange={handleChange}
                    required
                />

                <label>Description</label>
                <input
                    type="text"
                    name="description"
                    value={formData.description}
                    onChange={handleChange}
                    placeholder="e.g. Medical Aid"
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
                    {editingId ? "Update Expense" : "Add Expense"}
                </button>

                {editingId && (
                    <button type="button" onClick={resetForm}>
                        Cancel
                    </button>
                )}

            </form>

            <div className="expense-list">
                <h2>Expense History</h2>

                {expense.length === 0 ? (
                    <p>No expense records yet. Add your expense record first.</p>
                ) : (
                    expense.map((record) => (
                        <div className="expense-item" key={record.id}>
                            <div>
                                <strong>{record.description || "Expense"}</strong>
                                <p>{record.categoryName}</p>
                                <small>{record.expenseDate}</small>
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

export default Expense;