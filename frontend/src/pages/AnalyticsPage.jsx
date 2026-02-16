import { useEffect, useState } from 'react'
import { useSelector } from 'react-redux'
import api from '../api/axios'
import {
    BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
    PieChart, Pie, Cell, Legend, AreaChart, Area,
} from 'recharts'
import { BarChart3 } from 'lucide-react'

export default function AnalyticsPage() {
    const { user } = useSelector((state) => state.auth)
    const [analytics, setAnalytics] = useState(null)
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        const fetch = async () => {
            try {
                const endpoint = user?.companyId ? `/analytics/company/${user.companyId}` : '/analytics'
                const res = await api.get(endpoint)
                setAnalytics(res.data)
            } catch (err) {
                console.error(err)
            } finally {
                setLoading(false)
            }
        }
        fetch()
    }, [user])

    if (loading) {
        return (
            <div className="flex items-center justify-center h-64">
                <div className="w-8 h-8 border-3 border-primary-200 border-t-primary-600 rounded-full animate-spin" />
            </div>
        )
    }

    if (!analytics) {
        return <div className="text-center py-20 text-surface-700/50">Failed to load analytics</div>
    }

    const statusData = [
        { name: 'Created', value: analytics.createdShipments, fill: '#94a3b8' },
        { name: 'Picked Up', value: analytics.pickedUpShipments, fill: '#3b82f6' },
        { name: 'In Transit', value: analytics.inTransitShipments, fill: '#f59e0b' },
        { name: 'Delayed', value: analytics.delayedShipments, fill: '#ef4444' },
        { name: 'Delivered', value: analytics.deliveredShipments, fill: '#10b981' },
    ]

    const performanceData = [
        { name: 'On Time', value: analytics.onTimePercentage },
        { name: 'Delayed', value: analytics.delayedPercentage },
        { name: 'Other', value: Math.max(0, 100 - analytics.onTimePercentage - analytics.delayedPercentage) },
    ]
    const perfColors = ['#10b981', '#ef4444', '#94a3b8']

    const chartStyle = {
        background: '#1e293b', border: 'none', borderRadius: '12px',
        color: '#f1f5f9', fontSize: '13px', padding: '8px 12px',
    }

    return (
        <div className="page-enter space-y-8">
            <div>
                <h1 className="text-2xl font-bold text-surface-900">Analytics</h1>
                <p className="text-surface-700/60 mt-1">Performance metrics and shipment insights</p>
            </div>

            {/* Summary Cards */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                <div className="glass-card p-5">
                    <p className="text-sm text-surface-700/60">Total Shipments</p>
                    <p className="text-3xl font-bold text-surface-900 mt-1">{analytics.totalShipments}</p>
                </div>
                <div className="glass-card p-5">
                    <p className="text-sm text-surface-700/60">On-Time Rate</p>
                    <p className="text-3xl font-bold text-emerald-600 mt-1">{analytics.onTimePercentage}%</p>
                </div>
                <div className="glass-card p-5">
                    <p className="text-sm text-surface-700/60">Avg Delivery Time</p>
                    <p className="text-3xl font-bold text-primary-600 mt-1">
                        {analytics.averageDeliveryTimeHours ? `${Math.round(analytics.averageDeliveryTimeHours)}h` : 'N/A'}
                    </p>
                </div>
                <div className="glass-card p-5">
                    <p className="text-sm text-surface-700/60">Active Alerts</p>
                    <p className="text-3xl font-bold text-red-600 mt-1">{analytics.unresolvedAlerts}</p>
                </div>
            </div>

            {/* Charts */}
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                {/* Bar Chart */}
                <div className="glass-card p-6">
                    <h3 className="text-lg font-semibold text-surface-900 mb-4">Shipments by Status</h3>
                    <ResponsiveContainer width="100%" height={300}>
                        <BarChart data={statusData} barSize={36}>
                            <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                            <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#64748b' }} />
                            <YAxis tick={{ fontSize: 12, fill: '#64748b' }} />
                            <Tooltip contentStyle={chartStyle} />
                            <Bar dataKey="value" radius={[8, 8, 0, 0]}>
                                {statusData.map((entry, i) => <Cell key={i} fill={entry.fill} />)}
                            </Bar>
                        </BarChart>
                    </ResponsiveContainer>
                </div>

                {/* Pie Chart */}
                <div className="glass-card p-6">
                    <h3 className="text-lg font-semibold text-surface-900 mb-4">Performance Breakdown</h3>
                    <ResponsiveContainer width="100%" height={300}>
                        <PieChart>
                            <Pie data={performanceData} cx="50%" cy="50%" innerRadius={60} outerRadius={100}
                                paddingAngle={4} dataKey="value" strokeWidth={0}>
                                {performanceData.map((_, i) => <Cell key={i} fill={perfColors[i]} />)}
                            </Pie>
                            <Tooltip contentStyle={chartStyle} />
                            <Legend
                                iconType="circle"
                                wrapperStyle={{ fontSize: '13px', color: '#64748b' }}
                            />
                        </PieChart>
                    </ResponsiveContainer>
                </div>
            </div>

            {/* Alert Metrics */}
            <div className="glass-card p-6">
                <h3 className="text-lg font-semibold text-surface-900 mb-4">Alert Overview</h3>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                    <div className="p-4 rounded-xl bg-surface-50 border border-surface-200 text-center">
                        <p className="text-3xl font-bold text-surface-900">{analytics.totalAlerts}</p>
                        <p className="text-sm text-surface-700/60 mt-1">Total Alerts</p>
                    </div>
                    <div className="p-4 rounded-xl bg-red-50 border border-red-100 text-center">
                        <p className="text-3xl font-bold text-red-600">{analytics.unresolvedAlerts}</p>
                        <p className="text-sm text-red-600/70 mt-1">Unresolved</p>
                    </div>
                    <div className="p-4 rounded-xl bg-emerald-50 border border-emerald-100 text-center">
                        <p className="text-3xl font-bold text-emerald-600">{analytics.totalAlerts - analytics.unresolvedAlerts}</p>
                        <p className="text-sm text-emerald-600/70 mt-1">Resolved</p>
                    </div>
                </div>
            </div>
        </div>
    )
}
