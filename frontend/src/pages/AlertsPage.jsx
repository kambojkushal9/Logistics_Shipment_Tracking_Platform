import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { fetchAlerts, resolveAlert } from '../store/alertSlice'
import { Bell, CheckCircle, AlertTriangle, Clock } from 'lucide-react'
import toast from 'react-hot-toast'

export default function AlertsPage() {
    const dispatch = useDispatch()
    const { user } = useSelector((state) => state.auth)
    const { list, pagination, loading } = useSelector((state) => state.alerts)
    const canResolve = user?.role === 'ADMIN' || user?.role === 'OPERATIONS'

    useEffect(() => {
        dispatch(fetchAlerts({ page: 0 }))
    }, [dispatch])

    const handleResolve = async (alertId) => {
        try {
            await dispatch(resolveAlert(alertId)).unwrap()
            toast.success('Alert resolved!')
        } catch (err) {
            toast.error(err || 'Failed to resolve alert')
        }
    }

    return (
        <div className="page-enter space-y-6">
            <div>
                <h1 className="text-2xl font-bold text-surface-900">Delay Alerts</h1>
                <p className="text-surface-700/60 mt-1">{pagination.totalElements} total alerts</p>
            </div>

            {loading ? (
                <div className="flex items-center justify-center py-20">
                    <div className="w-8 h-8 border-3 border-primary-200 border-t-primary-600 rounded-full animate-spin" />
                </div>
            ) : list.length === 0 ? (
                <div className="glass-card text-center py-20">
                    <Bell className="w-12 h-12 mx-auto text-surface-700/30 mb-3" />
                    <p className="text-surface-700/50">No alerts found</p>
                    <p className="text-xs text-surface-700/30 mt-1">Alerts appear when shipments are delayed</p>
                </div>
            ) : (
                <div className="space-y-3">
                    {list.map((alert) => (
                        <div key={alert.id}
                            className={`glass-card p-5 flex flex-col sm:flex-row sm:items-center gap-4 transition-all duration-200
                         ${alert.resolved ? 'opacity-60' : 'border-l-4 border-l-red-500'}`}>
                            <div className={`p-2.5 rounded-xl flex-shrink-0 ${alert.resolved ? 'bg-emerald-100' : 'bg-red-100'}`}>
                                {alert.resolved
                                    ? <CheckCircle className="w-5 h-5 text-emerald-600" />
                                    : <AlertTriangle className="w-5 h-5 text-red-600" />}
                            </div>

                            <div className="flex-1 min-w-0">
                                <div className="flex items-center gap-2 mb-1">
                                    <span className="text-sm font-semibold text-surface-900">{alert.trackingNumber}</span>
                                    <span className={`badge text-xs ${alert.resolved ? 'bg-emerald-100 text-emerald-700' : 'bg-red-100 text-red-700'}`}>
                                        {alert.resolved ? 'Resolved' : 'Active'}
                                    </span>
                                </div>
                                <p className="text-sm text-surface-700">{alert.reason}</p>
                                <div className="flex items-center gap-4 mt-2 text-xs text-surface-700/50">
                                    <span className="flex items-center gap-1">
                                        <Clock className="w-3 h-3" />
                                        Detected: {new Date(alert.detectedAt).toLocaleString()}
                                    </span>
                                    {alert.resolvedAt && (
                                        <span>Resolved: {new Date(alert.resolvedAt).toLocaleString()}</span>
                                    )}
                                    <span>{alert.companyName}</span>
                                </div>
                            </div>

                            {canResolve && !alert.resolved && (
                                <button onClick={() => handleResolve(alert.id)}
                                    className="btn-secondary text-sm flex items-center gap-1.5 flex-shrink-0">
                                    <CheckCircle className="w-4 h-4" /> Resolve
                                </button>
                            )}
                        </div>
                    ))}
                </div>
            )}
        </div>
    )
}
