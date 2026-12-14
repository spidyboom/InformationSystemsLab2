import { useState } from 'react';
import api from '../api';

// ВАЖНО: здесь должно быть именно "export default function"
export default function ImportButton({ onSuccess }) {
    const [file, setFile] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const handleUpload = async () => {
        if (!file) return;
        setLoading(true);
        setError('');
        
        const formData = new FormData();
        formData.append('file', file);

        try {
            const res = await api.post('/import', formData, {
                headers: { 'Content-Type': 'multipart/form-data' }
            });
            alert(res.data.message);
            setFile(null);
            if (onSuccess) onSuccess();
        } catch (err) {
            setError(err.response?.data?.error || 'Ошибка импорта. Проверьте формат файла.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="mb-6 p-4 bg-blue-50 rounded-lg border border-blue-200">
            <h3 className="font-semibold mb-2 text-blue-900">📥 Массовый импорт из TXT</h3>
            <p className="text-sm text-gray-600 mb-2">Формат: name;area;price;balcony;timeToMetro;rooms;floor;furnish;transport;coordX;coordY;houseName;houseYear;houseFlats</p>
            <div className="flex gap-2 items-center">
                <input 
                    type="file" 
                    accept=".txt" 
                    onChange={(e) => setFile(e.target.files[0])} 
                    className="text-sm"
                />
                <button 
                    onClick={handleUpload} 
                    disabled={!file || loading}
                    className="bg-green-600 text-white px-4 py-2 rounded hover:bg-green-700 disabled:bg-gray-400 disabled:cursor-not-allowed transition"
                >
                    {loading ? 'Загрузка...' : 'Импортировать'}
                </button>
            </div>
            {error && <p className="text-red-600 mt-2 text-sm font-medium">❌ {error}</p>}
        </div>
    );
}