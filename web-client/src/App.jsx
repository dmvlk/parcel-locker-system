import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import AdminRoute from './components/AdminRoute';
import LoginPage from './pages/LoginPage';
import ParcelsPage from './pages/ParcelsPage';
import CellsPage from './pages/CellsPage';
import UsersPage from './pages/UsersPage';
import StatsPage from './pages/StatsPage';

export default function App() {
    return (
        <AuthProvider>
            <BrowserRouter>
                <Routes>
                    <Route path="/login" element={<LoginPage />} />
                    <Route path="/" element={<Navigate to="/parcels" replace />} />
                    <Route path="/parcels" element={<ProtectedRoute><ParcelsPage /></ProtectedRoute>} />
                    <Route path="/cells" element={<AdminRoute><CellsPage /></AdminRoute>} />
                    <Route path="/users" element={<AdminRoute><UsersPage /></AdminRoute>} />
                    <Route path="/stats" element={<AdminRoute><StatsPage /></AdminRoute>} />
                    <Route path="*" element={<Navigate to="/" replace />} />
                </Routes>
            </BrowserRouter>
        </AuthProvider>
    );
}