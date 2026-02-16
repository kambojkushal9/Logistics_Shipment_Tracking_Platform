import StatusBadge from './StatusBadge'
import { Package, MapPin, Clock, CheckCircle } from 'lucide-react'

export default function ShipmentTimeline({ events }) {
    if (!events || events.length === 0) {
        return (
            <div className="text-center py-12 text-surface-700/50">
                <Package className="w-12 h-12 mx-auto mb-3 opacity-50" />
                <p>No tracking events yet</p>
            </div>
        )
    }

    const iconMap = {
        CREATED: Package,
        PICKED_UP: Package,
        IN_TRANSIT: MapPin,
        DELAYED: Clock,
        DELIVERED: CheckCircle,
    }

    return (
        <div className="relative">
            {/* Timeline line */}
            <div className="absolute left-6 top-0 bottom-0 w-0.5 bg-gradient-to-b from-primary-300 via-primary-400 to-primary-500" />

            <div className="space-y-6">
                {events.map((event, index) => {
                    const Icon = iconMap[event.status] || Package
                    const isLast = index === events.length - 1

                    return (
                        <div key={event.id} className="relative flex items-start gap-4 pl-2">
                            {/* Dot */}
                            <div className={`relative z-10 flex items-center justify-center w-8 h-8 rounded-full 
                              ${isLast
                                    ? 'bg-gradient-to-br from-primary-500 to-primary-600 shadow-lg shadow-primary-500/30'
                                    : 'bg-white border-2 border-primary-300'}`}>
                                <Icon className={`w-4 h-4 ${isLast ? 'text-white' : 'text-primary-500'}`} />
                            </div>

                            {/* Content */}
                            <div className={`flex-1 pb-6 ${isLast ? '' : ''}`}>
                                <div className="glass-card p-4">
                                    <div className="flex items-center justify-between mb-2">
                                        <StatusBadge status={event.status} />
                                        <span className="text-xs text-surface-700/50">
                                            {new Date(event.eventTime).toLocaleString()}
                                        </span>
                                    </div>
                                    {event.location && (
                                        <p className="text-sm text-surface-700 flex items-center gap-1.5">
                                            <MapPin className="w-3.5 h-3.5" />
                                            {event.location}
                                        </p>
                                    )}
                                    {event.notes && (
                                        <p className="text-sm text-surface-700/60 mt-1">{event.notes}</p>
                                    )}
                                </div>
                            </div>
                        </div>
                    )
                })}
            </div>
        </div>
    )
}
