export default function EmptyState({ icon = '✳', title, description, actionLabel, onAction }) {
    return <div className="empty-dashboard empty-state-card" role="status">
        <span className="empty-state-icon" aria-hidden="true">{icon}</span>
        <strong>{title}</strong>
        <p>{description}</p>
        {actionLabel && onAction && <button className="empty-state-action" type="button" onClick={onAction}>{actionLabel}</button>}
    </div>;
}
