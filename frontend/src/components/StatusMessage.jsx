export function Loading({ text = 'Loading…' }) {
  return (
    <div className="status status-loading" role="status">
      <span className="spinner" aria-hidden="true" />
      {text}
    </div>
  );
}

export function EmptyState({ title, children }) {
  return (
    <div className="status status-empty">
      <strong>{title}</strong>
      {children && <p>{children}</p>}
    </div>
  );
}

/** Shows the backend's ErrorResponse.message with its status code. */
export function ErrorBanner({ error, onRetry, retryLabel = 'Retry' }) {
  if (!error) return null;
  return (
    <div className="status status-error" role="alert">
      <div>
        {error.status > 0 && <span className="status-code">{error.status}</span>}
        {error.message}
      </div>
      {onRetry && (
        <button type="button" className="btn btn-small" onClick={onRetry}>
          {retryLabel}
        </button>
      )}
    </div>
  );
}
