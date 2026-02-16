export default function KpiCard({ title, value, icon: Icon, trend, color = 'primary' }) {
    const colorMap = {
        primary: 'from-primary-500 to-primary-600',
        green: 'from-emerald-500 to-emerald-600',
        amber: 'from-amber-500 to-amber-600',
        red: 'from-red-500 to-red-600',
        blue: 'from-blue-500 to-blue-600',
        purple: 'from-violet-500 to-violet-600',
    }

    return (
        <div className="glass-card p-6 hover:shadow-xl transition-all duration-300 hover:-translate-y-1 group">
            <div className="flex items-start justify-between">
                <div className="flex-1">
                    <p className="text-sm font-medium text-surface-700/60 uppercase tracking-wider">{title}</p>
                    <p className="text-3xl font-bold mt-2 text-surface-900">{value}</p>
                    {trend !== undefined && (
                        <p className={`text-sm mt-1 font-medium ${trend >= 0 ? 'text-emerald-600' : 'text-red-500'}`}>
                            {trend >= 0 ? '↑' : '↓'} {Math.abs(trend)}%
                        </p>
                    )}
                </div>
                <div className={`p-3 rounded-xl bg-gradient-to-br ${colorMap[color]} shadow-lg group-hover:scale-110 transition-transform duration-300`}>
                    {Icon && <Icon className="w-6 h-6 text-white" />}
                </div>
            </div>
        </div>
    )
}
