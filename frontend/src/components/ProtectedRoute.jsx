import { Navigate } from 'react-router-dom'
import { useSelector } from 'react-redux'

export default function ProtectedRoute({ children, roles }) {
    const { user } = useSelector((state) => state.auth)

    if (!user || !user.token) {
        return <Navigate to="/login" replace />
    }

    if (roles && !roles.includes(user.role)) {
        return <Navigate to="/dashboard" replace />
    }

    return children
}
