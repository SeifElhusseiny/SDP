// Small fetch wrapper for the PawKind REST API.
// Every request carries the session cookie; errors are thrown as
// ApiClientError with the server's status and message.

export class ApiClientError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

async function request(method, url, body) {
  const options = {
    method,
    credentials: "include",
    headers: {},
  };
  if (body !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }
  const response = await fetch(url, options);
  let data = null;
  try {
    data = await response.json();
  } catch {
    // non-JSON response (e.g. server hint page)
  }
  if (!response.ok) {
    throw new ApiClientError(response.status, data?.error || `Request failed (${response.status}).`);
  }
  return data;
}

export const api = {
  get: (url) => request("GET", url),
  post: (url, body) => request("POST", url, body ?? {}),
  put: (url, body) => request("PUT", url, body ?? {}),
  del: (url) => request("DELETE", url),
};
