import { useEffect, useState } from 'react'
import { useSelector } from 'react-redux'
import api from '../api/axios'
import KpiCard from '../components/KpiCard'
import { Package, Truck, Clock, CheckCircle, AlertTriangle, BarChart3 } from 'lucide-react'
import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip } from 'recharts'

export default function DashboardPage() {
    const { user } = useSelector((state) => state.auth)
    const [analytics, setAnalytics] = useState(null)
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        const fetchAnalytics = async () => {
            try {
                const endpoint = user?.companyId ? `/analytics/company/${user.companyId}` : '/analytics'
                const response = await api.get(endpoint)
                setAnalytics(response.data)
            } catch (err) {
                console.error('Failed to load analytics', err)
            } finally {
                setLoading(false)
            }
        }
        fetchAnalytics()
        const interval = setInterval(fetchAnalytics, 30000) // Poll every 30s
        return () => clearInterval(interval)
    }, [user])

    if (loading) {
        return (
            <div className="flex items-center justify-center h-64">
                <div className="w-8 h-8 border-3 border-primary-200 border-t-primary-600 rounded-full animate-spin" />
            </div>
        )
    }

    const pieData = analytics ? [
        { name: 'Delivered', value: analytics.deliveredShipments, color: '#10b981' },
        { name: 'In Transit', value: analytics.inTransitShipments, color: '#f59e0b' },
        { name: 'Delayed', value: analytics.delayedShipments, color: '#ef4444' },
        { name: 'Created', value: analytics.createdShipments, color: '#94a3b8' },
        { name: 'Picked Up', value: analytics.pickedUpShipments, color: '#3b82f6' },
    ].filter(d => d.value > 0) : []

    return (
        <div className="page-enter space-y-8">
            {/* Header */}
            <div>
                <h1 className="text-2xl font-bold text-surface-900">Dashboard</h1>
                <p className="text-surface-700/60 mt-1">
                    Welcome back, {user?.fullName}. Here's your logistics overview.
                </p>
            </div>

            {/* KPI Grid */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4">
                <KpiCard title="Total Shipments" value={analytics?.totalShipments || 0} icon={Package} color="primary" />
                <KpiCard title="Delivered" value={analytics?.deliveredShipments || 0} icon={CheckCircle} color="green" />
                <KpiCard title="In Transit" value={analytics?.inTransitShipments || 0} icon={Truck} color="amber" />
                <KpiCard title="Delayed" value={analytics?.delayedShipments || 0} icon={AlertTriangle} color="red" />
                <KpiCard title="On-Time %" value={`${analytics?.onTimePercentage || 0}%`} icon={Clock} color="blue" />
                <KpiCard title="Avg Delivery" value={analytics?.averageDeliveryTimeHours ? `${Math.round(analytics.averageDeliveryTimeHours)}h` : 'N/A'} icon={BarChart3} color="purple" />
            </div>

            {/* Charts Row */}
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                {/* Shipment Distribution */}
                <div className="glass-card p-6">
                    <h3 className="text-lg font-semibold text-surface-900 mb-4">Shipment Distribution</h3>
                    {pieData.length > 0 ? (
                        <div className="flex items-center gap-6">
                            <ResponsiveContainer width="50%" height={200}>
                                <PieChart>
                                    <Pie data={pieData} cx="50%" cy="50%" innerRadius={50} outerRadius={80}
                                        paddingAngle={4} dataKey="value" strokeWidth={0}>
                                        {pieData.map((entry, index) => (
                                            <Cell key={index} fill={entry.color} />
                                        ))}
                                    </Pie>
                                    <Tooltip
                                        contentStyle={{
                                            background: '#1e293b', border: 'none', borderRadius: '12px',
                                            color: '#f1f5f9', fontSize: '13px'
                                        }}
                                    />
                                </PieChart>
                            </ResponsiveContainer>
                            <div className="space-y-3">
                                {pieData.map((entry) => (
                                    <div key={entry.name} className="flex items-center gap-3">
                                        <div className="w-3 h-3 rounded-full" style={{ backgroundColor: entry.color }} />
                                        <span className="text-sm text-surface-700">{entry.name}</span>
                                        <span className="text-sm font-semibold text-surface-900">{entry.value}</span>
                                    </div>
                                ))}
                            </div>
                        </div>
                    ) : (
                        <p className="text-center text-surface-700/50 py-12">No shipment data yet</p>
                    )}
                </div>

                {/* Alerts Summary */}
                <div className="glass-card p-6">
                    <h3 className="text-lg font-semibold text-surface-900 mb-4">Alert Summary</h3>
                    <div className="grid grid-cols-2 gap-4">
                        <div className="p-4 rounded-xl bg-red-50 border border-red-100">
                            <p className="text-3xl font-bold text-red-600">{analytics?.unresolvedAlerts || 0}</p>
                            <p className="text-sm text-red-600/70 mt-1">Unresolved Alerts</p>
                        </div>
                        <div className="p-4 rounded-xl bg-emerald-50 border border-emerald-100">
                            <p className="text-3xl font-bold text-emerald-600">
                                {(analytics?.totalAlerts || 0) - (analytics?.unresolvedAlerts || 0)}
                            </p>
                            <p className="text-sm text-emerald-600/70 mt-1">Resolved Alerts</p>
                        </div>
                    </div>
                    <div className="mt-4 p-4 rounded-xl bg-surface-50 border border-surface-200">
                        <div className="flex items-center justify-between">
                            <span className="text-sm text-surface-700">Delayed Shipments Rate</span>
                            <span className="text-sm font-bold text-surface-900">{analytics?.delayedPercentage || 0}%</span>
                        </div>
                        <div className="mt-2 h-2 rounded-full bg-surface-200 overflow-hidden">
                            <div className="h-full rounded-full bg-gradient-to-r from-red-400 to-red-500 transition-all duration-500"
                                style={{ width: `${Math.min(analytics?.delayedPercentage || 0, 100)}%` }} />
                        </div>
                    </div>
                </div>
            </div>
        </div>
    )
}
