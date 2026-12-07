// Thin fetch wrapper: sends the session cookie, turns error responses into ApiError.
export const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

export const GOOGLE_LOGIN_URL = `${BACKEND_URL}/oauth2/authorization/google`;

const SERVER_UNREACHABLE = 'Cannot reach the server. Is the backend running on port 8080?';

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

async function request(method, path) {
  let res;
  try {
    res = await fetch(`/api${path}`, {
      method,
      credentials: 'include',
      headers: { Accept: 'application/json' },
    });
  } catch {
    throw new ApiError(0, SERVER_UNREACHABLE);
  }

  const body = await readJson(res);

  if (!res.ok) {
    // Session expired while using the app: back to the login page.
    if (res.status === 401 && path !== '/me' && window.location.pathname !== '/login') {
      window.location.assign('/login?error=session_expired');
    }
    // A 5xx without our JSON body means the Vite proxy could not reach Spring Boot.
    if (res.status >= 500 && !body?.message) {
      throw new ApiError(0, SERVER_UNREACHABLE);
    }
    throw new ApiError(res.status, body?.message || defaultMessage(res.status));
  }
  return body;
}

async function readJson(res) {
  const text = await res.text();
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

export const apiGet = (path) => request('GET', path);
export const apiPost = (path) => request('POST', path);

export function toApiError(err) {
  if (err instanceof ApiError) {
    return { status: err.status, message: err.message };
  }
  return { status: 0, message: 'Something went wrong. Please try again.' };
}

function defaultMessage(status) {
  switch (status) {
    case 400: return 'The request was invalid.';
    case 401: return 'Please log in.';
    case 403: return 'You do not have permission to do this.';
    case 404: return 'Not found.';
    case 503: return 'Database error, please try again later.';
    default:  return 'Something went wrong. Please try again.';
  }
}
