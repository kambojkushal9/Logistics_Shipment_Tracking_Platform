import { Routes, Route, Navigate } from 'react-router-dom'
import { useSelector } from 'react-redux'
import Sidebar from './components/Sidebar'
import ProtectedRoute from './components/ProtectedRoute'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import DashboardPage from './pages/DashboardPage'
import ShipmentsPage from './pages/ShipmentsPage'
import ShipmentDetailPage from './pages/ShipmentDetailPage'
import AnalyticsPage from './pages/AnalyticsPage'
import AlertsPage from './pages/AlertsPage'

function AppLayout({ children }) {
    return (
        <div className="flex min-h-screen">
            <Sidebar />
            <main className="flex-1 ml-64 p-6 lg:p-8">{children}</main>
        </div>
    )
}

export default function App() {
    const { user } = useSelector((state) => state.auth)

    return (
        <Routes>
            {/* Public Routes */}
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            {/* Protected Routes */}
            <Route path="/dashboard" element={
                <ProtectedRoute><AppLayout><DashboardPage /></AppLayout></ProtectedRoute>
            } />
            <Route path="/shipments" element={
                <ProtectedRoute><AppLayout><ShipmentsPage /></AppLayout></ProtectedRoute>
            } />
            <Route path="/shipments/:id" element={
                <ProtectedRoute><AppLayout><ShipmentDetailPage /></AppLayout></ProtectedRoute>
            } />
            <Route path="/analytics" element={
                <ProtectedRoute><AppLayout><AnalyticsPage /></AppLayout></ProtectedRoute>
            } />
            <Route path="/alerts" element={
                <ProtectedRoute><AppLayout><AlertsPage /></AppLayout></ProtectedRoute>
            } />

            {/* Default Redirect */}
            <Route path="/" element={<Navigate to={user ? '/dashboard' : '/login'} replace />} />
            <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
    )
}
