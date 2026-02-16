import { useEffect, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { fetchShipments, createShipment } from '../store/shipmentSlice'
import { Link } from 'react-router-dom'
import StatusBadge from '../components/StatusBadge'
import { Package, Plus, Search, ChevronLeft, ChevronRight, X } from 'lucide-react'
import toast from 'react-hot-toast'

export default function ShipmentsPage() {
    const dispatch = useDispatch()
    const { user } = useSelector((state) => state.auth)
    const { list, pagination, loading } = useSelector((state) => state.shipments)
    const [statusFilter, setStatusFilter] = useState('')
    const [page, setPage] = useState(0)
    const [showCreateModal, setShowCreateModal] = useState(false)
    const [newShipment, setNewShipment] = useState({
        origin: '', destination: '', weight: '', description: '', estimatedDelivery: '', companyId: user?.companyId || '',
    })

    const canCreate = user?.role === 'ADMIN' || user?.role === 'OPERATIONS'

    useEffect(() => {
        dispatch(fetchShipments({ page, status: statusFilter || undefined }))
    }, [dispatch, page, statusFilter])

    const handleCreate = async (e) => {
        e.preventDefault()
        try {
            await dispatch(createShipment({
                ...newShipment,
                weight: newShipment.weight ? parseFloat(newShipment.weight) : null,
                estimatedDelivery: newShipment.estimatedDelivery || null,
            })).unwrap()
            toast.success('Shipment created!')
            setShowCreateModal(false)
            setNewShipment({ origin: '', destination: '', weight: '', description: '', estimatedDelivery: '', companyId: user?.companyId || '' })
            dispatch(fetchShipments({ page: 0, status: statusFilter || undefined }))
        } catch (err) {
            toast.error(err || 'Failed to create shipment')
        }
    }

    const statuses = ['', 'CREATED', 'PICKED_UP', 'IN_TRANSIT', 'DELAYED', 'DELIVERED']

    return (
        <div className="page-enter space-y-6">
            {/* Header */}
            <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-surface-900">Shipments</h1>
                    <p className="text-surface-700/60 mt-1">{pagination.totalElements} total shipments</p>
                </div>
                {canCreate && (
                    <button onClick={() => setShowCreateModal(true)} className="btn-primary flex items-center gap-2">
                        <Plus className="w-4 h-4" /> New Shipment
                    </button>
                )}
            </div>

            {/* Filters */}
            <div className="flex flex-wrap gap-2">
                {statuses.map((s) => (
                    <button key={s || 'all'} onClick={() => { setStatusFilter(s); setPage(0) }}
                        className={`px-4 py-2 rounded-xl text-sm font-medium transition-all duration-200
                       ${statusFilter === s
                                ? 'bg-primary-600 text-white shadow-lg shadow-primary-500/25'
                                : 'bg-white text-surface-700 hover:bg-surface-100 border border-surface-200'}`}>
                        {s ? s.replace('_', ' ') : 'All'}
                    </button>
                ))}
            </div>

            {/* Table */}
            <div className="glass-card overflow-hidden">
                {loading ? (
                    <div className="flex items-center justify-center py-20">
                        <div className="w-8 h-8 border-3 border-primary-200 border-t-primary-600 rounded-full animate-spin" />
                    </div>
                ) : list.length === 0 ? (
                    <div className="text-center py-20">
                        <Package className="w-12 h-12 mx-auto text-surface-700/30 mb-3" />
                        <p className="text-surface-700/50">No shipments found</p>
                    </div>
                ) : (
                    <div className="overflow-x-auto">
                        <table className="w-full">
                            <thead>
                                <tr className="border-b border-surface-200/50">
                                    <th className="text-left px-6 py-4 text-xs font-semibold text-surface-700/60 uppercase tracking-wider">Tracking #</th>
                                    <th className="text-left px-6 py-4 text-xs font-semibold text-surface-700/60 uppercase tracking-wider">Origin → Dest</th>
                                    <th className="text-left px-6 py-4 text-xs font-semibold text-surface-700/60 uppercase tracking-wider">Status</th>
                                    <th className="text-left px-6 py-4 text-xs font-semibold text-surface-700/60 uppercase tracking-wider">Company</th>
                                    <th className="text-left px-6 py-4 text-xs font-semibold text-surface-700/60 uppercase tracking-wider">Created</th>
                                </tr>
                            </thead>
                            <tbody>
                                {list.map((shipment) => (
                                    <tr key={shipment.id} className="border-b border-surface-100 hover:bg-surface-50/50 transition-colors">
                                        <td className="px-6 py-4">
                                            <Link to={`/shipments/${shipment.id}`}
                                                className="text-sm font-semibold text-primary-600 hover:text-primary-700 hover:underline">
                                                {shipment.trackingNumber}
                                            </Link>
                                        </td>
                                        <td className="px-6 py-4">
                                            <p className="text-sm text-surface-900">{shipment.origin}</p>
                                            <p className="text-xs text-surface-700/50">→ {shipment.destination}</p>
                                        </td>
                                        <td className="px-6 py-4"><StatusBadge status={shipment.currentStatus} /></td>
                                        <td className="px-6 py-4 text-sm text-surface-700">{shipment.companyName}</td>
                                        <td className="px-6 py-4 text-sm text-surface-700/60">
                                            {new Date(shipment.createdAt).toLocaleDateString()}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}

                {/* Pagination */}
                {pagination.totalPages > 1 && (
                    <div className="flex items-center justify-between px-6 py-4 border-t border-surface-200/50">
                        <p className="text-sm text-surface-700/60">
                            Page {pagination.number + 1} of {pagination.totalPages}
                        </p>
                        <div className="flex gap-2">
                            <button onClick={() => setPage(Math.max(0, page - 1))} disabled={page === 0}
                                className="btn-secondary p-2 disabled:opacity-40">
                                <ChevronLeft className="w-4 h-4" />
                            </button>
                            <button onClick={() => setPage(Math.min(pagination.totalPages - 1, page + 1))}
                                disabled={page >= pagination.totalPages - 1}
                                className="btn-secondary p-2 disabled:opacity-40">
                                <ChevronRight className="w-4 h-4" />
                            </button>
                        </div>
                    </div>
                )}
            </div>

            {/* Create Modal */}
            {showCreateModal && (
                <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm">
                    <div className="glass-card w-full max-w-lg mx-4 p-6 bg-white">
                        <div className="flex items-center justify-between mb-6">
                            <h2 className="text-xl font-bold text-surface-900">Create Shipment</h2>
                            <button onClick={() => setShowCreateModal(false)} className="p-2 hover:bg-surface-100 rounded-lg">
                                <X className="w-5 h-5" />
                            </button>
                        </div>
                        <form onSubmit={handleCreate} className="space-y-4">
                            <div className="grid grid-cols-2 gap-4">
                                <div>
                                    <label className="block text-sm font-medium text-surface-700 mb-1">Origin</label>
                                    <input required value={newShipment.origin}
                                        onChange={(e) => setNewShipment({ ...newShipment, origin: e.target.value })}
                                        className="input-field" placeholder="New York, NY" />
                                </div>
                                <div>
                                    <label className="block text-sm font-medium text-surface-700 mb-1">Destination</label>
                                    <input required value={newShipment.destination}
                                        onChange={(e) => setNewShipment({ ...newShipment, destination: e.target.value })}
                                        className="input-field" placeholder="Los Angeles, CA" />
                                </div>
                            </div>
                            <div className="grid grid-cols-2 gap-4">
                                <div>
                                    <label className="block text-sm font-medium text-surface-700 mb-1">Weight (kg)</label>
                                    <input type="number" step="0.1" value={newShipment.weight}
                                        onChange={(e) => setNewShipment({ ...newShipment, weight: e.target.value })}
                                        className="input-field" placeholder="25.5" />
                                </div>
                                <div>
                                    <label className="block text-sm font-medium text-surface-700 mb-1">Est. Delivery</label>
                                    <input type="datetime-local" value={newShipment.estimatedDelivery}
                                        onChange={(e) => setNewShipment({ ...newShipment, estimatedDelivery: e.target.value })}
                                        className="input-field" />
                                </div>
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-surface-700 mb-1">Description</label>
                                <input value={newShipment.description}
                                    onChange={(e) => setNewShipment({ ...newShipment, description: e.target.value })}
                                    className="input-field" placeholder="Electronics — fragile" />
                            </div>
                            <div className="flex gap-3 pt-2">
                                <button type="button" onClick={() => setShowCreateModal(false)} className="btn-secondary flex-1">Cancel</button>
                                <button type="submit" className="btn-primary flex-1">Create Shipment</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    )
}
