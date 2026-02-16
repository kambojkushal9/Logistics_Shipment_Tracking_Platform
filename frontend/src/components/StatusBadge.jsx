export default function StatusBadge({ status }) {
    const statusStyles = {
        CREATED: 'badge-created',
        PICKED_UP: 'badge-picked-up',
        IN_TRANSIT: 'badge-in-transit',
        DELAYED: 'badge-delayed',
        DELIVERED: 'badge-delivered',
    }

    const labels = {
        CREATED: 'Created',
        PICKED_UP: 'Picked Up',
        IN_TRANSIT: 'In Transit',
        DELAYED: 'Delayed',
        DELIVERED: 'Delivered',
    }

    return (
        <span className={`badge ${statusStyles[status] || 'badge-created'}`}>
            {labels[status] || status}
        </span>
    )
}
