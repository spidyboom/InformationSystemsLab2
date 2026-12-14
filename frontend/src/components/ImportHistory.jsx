import { useEffect, useState } from "react";
import api from "../api";

export default function ImportHistory() {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api
      .get("/import-history")
      .then((res) => setHistory(res.data))
      .catch((err) => console.error(err))
      .finally(() => setLoading(false));
  }, []);

  const getStatusColor = (status) => {
    switch (status) {
      case "SUCCESS":
        return "text-green-600 bg-green-50";
      case "FAILED":
        return "text-red-600 bg-red-50";
      case "IN_PROGRESS":
        return "text-yellow-600 bg-yellow-50";
      default:
        return "text-gray-600 bg-gray-50";
    }
  };

  if (loading) return <p className="p-4 text-gray-500">Загрузка истории...</p>;

  return (
    <div className="p-2">
      <h2 className="text-2xl font-bold mb-4">📜 История операций импорта</h2>
      {history.length === 0 ? (
        <p className="text-gray-500">История пуста.</p>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full border-collapse border border-gray-300 text-sm">
            <thead>
              <tr className="bg-gray-100">
                <th className="border border-gray-300 p-3 text-left">ID</th>
                <th className="border border-gray-300 p-3 text-left">
                  Пользователь
                </th>
                <th className="border border-gray-300 p-3 text-left">Статус</th>
                <th className="border border-gray-300 p-3 text-left">
                  Объектов
                </th>
                <th className="border border-gray-300 p-3 text-left">Начало</th>
                <th className="border border-gray-300 p-3 text-left">
                  Окончание
                </th>
              </tr>
            </thead>
            <tbody>
              {history.map((h) => (
                <tr key={h.id} className="hover:bg-gray-50">
                  <td className="border border-gray-300 p-3">{h.id}</td>
                  <td className="border border-gray-300 p-3 font-medium">
                    {h.username}
                  </td>
                  <td className="border border-gray-300 p-3">
                    <span
                      className={`px-2 py-1 rounded text-xs font-bold ${getStatusColor(h.status)}`}
                    >
                      {h.status}
                    </span>
                  </td>
                  <td className="border border-gray-300 p-3">
                    {h.objectsCount ?? "-"}
                  </td>
                  <td className="border border-gray-300 p-3">
                    {new Date(h.startedAt).toLocaleString("ru-RU")}
                  </td>
                  <td className="border border-gray-300 p-3">
                    {h.finishedAt
                      ? new Date(h.finishedAt).toLocaleString("ru-RU")
                      : "-"}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
