import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useDispatch, useSelector } from 'react-redux'
import { logout } from '../store/authSlice'
import {
    LayoutDashboard,
    Package,
    BarChart3,
    Bell,
    LogOut,
    Truck,
    ChevronLeft,
    ChevronRight,
} from 'lucide-react'
import { useState } from 'react'

export default function Sidebar() {
    const location = useLocation()
    const navigate = useNavigate()
    const dispatch = useDispatch()
    const { user } = useSelector((state) => state.auth)
    const [collapsed, setCollapsed] = useState(false)

    const handleLogout = () => {
        dispatch(logout())
        navigate('/login')
    }

    const navItems = [
        { path: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
        { path: '/shipments', label: 'Shipments', icon: Package },
        { path: '/analytics', label: 'Analytics', icon: BarChart3 },
        { path: '/alerts', label: 'Alerts', icon: Bell },
    ]

    return (
        <aside className={`fixed left-0 top-0 h-screen bg-surface-900 text-white z-40 
                       flex flex-col transition-all duration-300 
                       ${collapsed ? 'w-20' : 'w-64'}`}>
            {/* Logo */}
            <div className="flex items-center gap-3 px-6 py-6 border-b border-white/10">
                <div className="p-2 rounded-xl bg-gradient-to-br from-primary-500 to-primary-600 shadow-lg shadow-primary-500/25">
                    <Truck className="w-5 h-5" />
                </div>
                {!collapsed && (
                    <div>
                        <h1 className="text-lg font-bold tracking-tight">LogiTrack</h1>
                        <p className="text-xs text-white/40">Shipment Platform</p>
                    </div>
                )}
            </div>

            {/* Navigation */}
            <nav className="flex-1 px-3 py-6 space-y-1">
                {navItems.map((item) => {
                    const isActive = location.pathname === item.path
                    return (
                        <Link
                            key={item.path}
                            to={item.path}
                            className={`flex items-center gap-3 px-4 py-3 rounded-xl text-sm font-medium
                         transition-all duration-200
                         ${isActive
                                    ? 'bg-primary-600 text-white shadow-lg shadow-primary-600/25'
                                    : 'text-white/60 hover:text-white hover:bg-white/5'}`}
                        >
                            <item.icon className="w-5 h-5 flex-shrink-0" />
                            {!collapsed && <span>{item.label}</span>}
                        </Link>
                    )
                })}
            </nav>

            {/* User Info & Logout */}
            <div className="px-3 pb-6 space-y-2">
                {!collapsed && user && (
                    <div className="px-4 py-3 rounded-xl bg-white/5">
                        <p className="text-sm font-medium truncate">{user.fullName}</p>
                        <p className="text-xs text-white/40 capitalize">{user.role?.toLowerCase()}</p>
                    </div>
                )}
                <button
                    onClick={handleLogout}
                    className="flex items-center gap-3 w-full px-4 py-3 rounded-xl text-sm font-medium
                     text-white/60 hover:text-red-400 hover:bg-red-500/10 transition-all duration-200"
                >
                    <LogOut className="w-5 h-5 flex-shrink-0" />
                    {!collapsed && <span>Logout</span>}
                </button>

                <button
                    onClick={() => setCollapsed(!collapsed)}
                    className="flex items-center justify-center w-full py-2 text-white/40 hover:text-white/70 transition-colors"
                >
                    {collapsed ? <ChevronRight className="w-4 h-4" /> : <ChevronLeft className="w-4 h-4" />}
                </button>
            </div>
        </aside>
    )
}
