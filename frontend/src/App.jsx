import {
  BrowserRouter as Router,
  Routes,
  Route,
  Link,
  Navigate,
} from "react-router-dom";
import { useState } from "react";
import { AuthProvider, useAuth } from "./AuthContext";

import FlatList from "./components/FlatList";
import FlatForm from "./components/FlatForm";
import FlatDetail from "./components/FlatDetail";
import SpecialOps from "./components/SpecialOps";
import ImportHistory from "./components/ImportHistory";
import Login from "./components/Login";
import ImportButton from "./components/ImportButton";

// Компонент для защиты роутов (требует авторизации)
function ProtectedRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading)
    return (
      <div className="min-h-screen flex items-center justify-center">
        Загрузка...
      </div>
    );
  if (!user) return <Navigate to="/login" replace />;
  return children;
}

function AppContent() {
  const { user, logout } = useAuth();
  const [showForm, setShowForm] = useState(false);
  const [editingFlat, setEditingFlat] = useState(null);

  const handleEdit = (flat = null) => {
    setEditingFlat(flat);
    setShowForm(true);
  };

  const handleCloseForm = () => {
    setShowForm(false);
    setEditingFlat(null);
  };

  return (
    <div className="min-h-screen bg-gray-100 font-sans">
      <nav className="bg-blue-800 text-white p-4 flex gap-6 items-center justify-between shadow-md">
        <div className="flex gap-6 font-medium">
          <Link to="/" className="hover:text-blue-200 transition">
            🏢 Квартиры
          </Link>
          <Link to="/special" className="hover:text-blue-200 transition">
            ⚙️ Спец. операции
          </Link>
          <Link to="/history" className="hover:text-blue-200 transition">
            📜 История импортов
          </Link>
        </div>
        <div className="flex items-center gap-4">
          <span className="text-sm bg-blue-700 px-3 py-1 rounded">
            👤 {user?.username}{" "}
            <span className="text-blue-300">({user?.role})</span>
          </span>
          <button
            onClick={logout}
            className="bg-red-600 px-4 py-1.5 rounded hover:bg-red-700 text-sm font-medium transition"
          >
            Выйти
          </button>
        </div>
      </nav>

      <main className="container mx-auto mt-6 bg-white rounded-lg shadow-lg min-h-[600px] p-6">
        <Routes>
          <Route
            path="/"
            element={
              <>
                <ImportButton onSuccess={() => window.location.reload()} />
                <FlatList onEdit={handleEdit} />
                {showForm && (
                  <FlatForm
                    flatToEdit={editingFlat}
                    onClose={handleCloseForm}
                    onSuccess={handleCloseForm}
                  />
                )}
              </>
            }
          />
          <Route path="/flats/:id" element={<FlatDetail />} />
          <Route path="/special" element={<SpecialOps />} />
          <Route path="/history" element={<ImportHistory />} />
        </Routes>
      </main>
    </div>
  );
}

function App() {
  return (
    <Router>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route
            path="/*"
            element={
              <ProtectedRoute>
                <AppContent />
              </ProtectedRoute>
            }
          />
        </Routes>
      </AuthProvider>
    </Router>
  );
}

export default App;
