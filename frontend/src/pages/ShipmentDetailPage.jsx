import { useEffect, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useParams } from 'react-router-dom'
import { fetchShipmentById, fetchTrackingHistory, updateShipmentStatus } from '../store/shipmentSlice'
import ShipmentTimeline from '../components/ShipmentTimeline'
import StatusBadge from '../components/StatusBadge'
import { MapPin, Package, Truck, Clock, Weight, FileText } from 'lucide-react'
import toast from 'react-hot-toast'

export default function ShipmentDetailPage() {
    const { id } = useParams()
    const dispatch = useDispatch()
    const { user } = useSelector((state) => state.auth)
    const { currentShipment: shipment, trackingHistory } = useSelector((state) => state.shipments)
    const [statusUpdate, setStatusUpdate] = useState({ status: '', location: '', notes: '' })
    const [showUpdateForm, setShowUpdateForm] = useState(false)

    const canUpdate = user?.role === 'ADMIN' || user?.role === 'OPERATIONS'

    useEffect(() => {
        dispatch(fetchShipmentById(id))
        dispatch(fetchTrackingHistory(id))
    }, [dispatch, id])

    const handleStatusUpdate = async (e) => {
        e.preventDefault()
        try {
            await dispatch(updateShipmentStatus({ id, statusData: statusUpdate })).unwrap()
            toast.success('Status updated!')
            setShowUpdateForm(false)
            setStatusUpdate({ status: '', location: '', notes: '' })
            dispatch(fetchTrackingHistory(id))
        } catch (err) {
            toast.error(err || 'Failed to update status')
        }
    }

    if (!shipment) {
        return (
            <div className="flex items-center justify-center h-64">
                <div className="w-8 h-8 border-3 border-primary-200 border-t-primary-600 rounded-full animate-spin" />
            </div>
        )
    }

    const nextStatuses = {
        CREATED: ['PICKED_UP', 'DELAYED'],
        PICKED_UP: ['IN_TRANSIT', 'DELAYED'],
        IN_TRANSIT: ['DELIVERED', 'DELAYED'],
        DELAYED: ['IN_TRANSIT', 'DELIVERED', 'PICKED_UP'],
    }

    const available = nextStatuses[shipment.currentStatus] || []

    return (
        <div className="page-enter space-y-6">
            {/* Header */}
            <div className="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-4">
                <div>
                    <div className="flex items-center gap-3 mb-2">
                        <h1 className="text-2xl font-bold text-surface-900">{shipment.trackingNumber}</h1>
                        <StatusBadge status={shipment.currentStatus} />
                    </div>
                    <p className="text-surface-700/60">{shipment.companyName} • Created by {shipment.createdByName}</p>
                </div>
                {canUpdate && shipment.currentStatus !== 'DELIVERED' && (
                    <button onClick={() => setShowUpdateForm(!showUpdateForm)} className="btn-primary">
                        Update Status
                    </button>
                )}
            </div>

            {/* Status Update Form */}
            {showUpdateForm && (
                <div className="glass-card p-6">
                    <h3 className="text-lg font-semibold text-surface-900 mb-4">Update Shipment Status</h3>
                    <form onSubmit={handleStatusUpdate} className="space-y-4">
                        <div className="flex flex-wrap gap-2">
                            {available.map((s) => (
                                <button key={s} type="button"
                                    onClick={() => setStatusUpdate({ ...statusUpdate, status: s })}
                                    className={`px-4 py-2 rounded-xl text-sm font-medium transition-all
                             ${statusUpdate.status === s
                                            ? 'bg-primary-600 text-white shadow-lg'
                                            : 'bg-surface-100 text-surface-700 hover:bg-surface-200 border border-surface-200'}`}>
                                    {s.replace('_', ' ')}
                                </button>
                            ))}
                        </div>
                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                            <input value={statusUpdate.location}
                                onChange={(e) => setStatusUpdate({ ...statusUpdate, location: e.target.value })}
                                className="input-field" placeholder="Location (e.g., Chicago Hub)" />
                            <input value={statusUpdate.notes}
                                onChange={(e) => setStatusUpdate({ ...statusUpdate, notes: e.target.value })}
                                className="input-field" placeholder="Notes (optional)" />
                        </div>
                        <button type="submit" disabled={!statusUpdate.status} className="btn-primary">
                            Confirm Update
                        </button>
                    </form>
                </div>
            )}

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                {/* Details */}
                <div className="glass-card p-6 space-y-4">
                    <h3 className="text-lg font-semibold text-surface-900">Shipment Details</h3>
                    <div className="space-y-3">
                        <div className="flex items-start gap-3">
                            <MapPin className="w-4 h-4 text-primary-500 mt-0.5 flex-shrink-0" />
                            <div>
                                <p className="text-xs text-surface-700/50 uppercase tracking-wider">Origin</p>
                                <p className="text-sm font-medium text-surface-900">{shipment.origin}</p>
                            </div>
                        </div>
                        <div className="flex items-start gap-3">
                            <MapPin className="w-4 h-4 text-emerald-500 mt-0.5 flex-shrink-0" />
                            <div>
                                <p className="text-xs text-surface-700/50 uppercase tracking-wider">Destination</p>
                                <p className="text-sm font-medium text-surface-900">{shipment.destination}</p>
                            </div>
                        </div>
                        {shipment.weight && (
                            <div className="flex items-start gap-3">
                                <Weight className="w-4 h-4 text-amber-500 mt-0.5 flex-shrink-0" />
                                <div>
                                    <p className="text-xs text-surface-700/50 uppercase tracking-wider">Weight</p>
                                    <p className="text-sm font-medium text-surface-900">{shipment.weight} kg</p>
                                </div>
                            </div>
                        )}
                        {shipment.description && (
                            <div className="flex items-start gap-3">
                                <FileText className="w-4 h-4 text-blue-500 mt-0.5 flex-shrink-0" />
                                <div>
                                    <p className="text-xs text-surface-700/50 uppercase tracking-wider">Description</p>
                                    <p className="text-sm text-surface-900">{shipment.description}</p>
                                </div>
                            </div>
                        )}
                        <div className="flex items-start gap-3">
                            <Clock className="w-4 h-4 text-violet-500 mt-0.5 flex-shrink-0" />
                            <div>
                                <p className="text-xs text-surface-700/50 uppercase tracking-wider">Est. Delivery</p>
                                <p className="text-sm font-medium text-surface-900">
                                    {shipment.estimatedDelivery ? new Date(shipment.estimatedDelivery).toLocaleString() : 'Not set'}
                                </p>
                            </div>
                        </div>
                        {shipment.actualDelivery && (
                            <div className="flex items-start gap-3">
                                <Package className="w-4 h-4 text-emerald-500 mt-0.5 flex-shrink-0" />
                                <div>
                                    <p className="text-xs text-surface-700/50 uppercase tracking-wider">Actual Delivery</p>
                                    <p className="text-sm font-medium text-emerald-600">
                                        {new Date(shipment.actualDelivery).toLocaleString()}
                                    </p>
                                </div>
                            </div>
                        )}
                    </div>
                </div>

                {/* Timeline */}
                <div className="lg:col-span-2 glass-card p-6">
                    <h3 className="text-lg font-semibold text-surface-900 mb-6">Tracking Timeline</h3>
                    <ShipmentTimeline events={trackingHistory} />
                </div>
            </div>
        </div>
    )
}
