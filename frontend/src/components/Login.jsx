import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../AuthContext";

export default function Login() {
  const [username, setUsername] = useState("");
  const [isRegister, setIsRegister] = useState(false);
  const [role, setRole] = useState("USER");
  const [error, setError] = useState("");
  const { login, register } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      if (isRegister) {
        await register(username, role);
        alert("Регистрация успешна! Теперь войдите.");
        setIsRegister(false);
      } else {
        await login(username);
        navigate("/");
      }
    } catch (err) {
      setError(
        err.response?.data?.error ||
          "Ошибка авторизации. Проверьте имя пользователя.",
      );
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-100">
      <form
        onSubmit={handleSubmit}
        className="bg-white p-8 rounded shadow-md w-96"
      >
        <h2 className="text-2xl font-bold mb-4 text-center">
          {isRegister ? "Регистрация" : "Вход в систему"}
        </h2>
        {error && (
          <p className="text-red-500 mb-4 text-sm text-center">{error}</p>
        )}

        <input
          type="text"
          placeholder="Имя пользователя"
          className="w-full p-2 border rounded mb-4 focus:ring-2 focus:ring-blue-500 outline-none"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          required
        />

        {isRegister && (
          <select
            className="w-full p-2 border rounded mb-4 focus:ring-2 focus:ring-blue-500 outline-none"
            value={role}
            onChange={(e) => setRole(e.target.value)}
          >
            <option value="USER">USER</option>
            <option value="ADMIN">ADMIN</option>
          </select>
        )}

        <button
          type="submit"
          className="w-full bg-blue-600 text-white p-2 rounded hover:bg-blue-700 transition"
        >
          {isRegister ? "Зарегистрироваться" : "Войти"}
        </button>

        <p
          className="mt-4 text-center text-sm text-gray-600 cursor-pointer hover:underline hover:text-blue-600"
          onClick={() => {
            setIsRegister(!isRegister);
            setError("");
          }}
        >
          {isRegister
            ? "Уже есть аккаунт? Войти"
            : "Нет аккаунта? Зарегистрироваться"}
        </p>
      </form>
    </div>
  );
}
