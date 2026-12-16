import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Register from "./pages/Register.jsx";
import Login from "./pages/Login.jsx"
import Dashboard from "./pages/Dashboard.jsx";
import ProtectedRoute from "./components/ProtectedRoute.jsx";
import Categories from "./pages/Categories.jsx";
import Income from "./pages/Income.jsx";
import Expense from "./pages/Expense.jsx";

function App() {
  return (
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Navigate to="/login" replace />} />

          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route element={<ProtectedRoute />}>
             <Route path="/dashboard" element={<Dashboard />} />
              <Route path="/categories" element={<Categories />}/>
              <Route path="/income" element={<Income />}/>
              <Route path="/expense" element={<Expense />}/>
          </Route>
      </Routes>
      </BrowserRouter>
  );
}

export default App;