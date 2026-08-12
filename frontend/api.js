const API_BASE_URL = (window.ASKPDF_CONFIG?.API_BASE_URL || "http://localhost:8080").replace(/\/$/, "");

function getToken() {
  return localStorage.getItem("askpdf_token");
}

function setToken(token) {
  localStorage.setItem("askpdf_token", token);
}

function clearAuth() {
  localStorage.removeItem("askpdf_token");
}

function authHeaders(extra = {}) {
  const token = getToken();
  return {
    ...extra,
    ...(token ? { Authorization: `Bearer ${token}` } : {})
  };
}

function decodeJwtPayload(token) {
  try {
    const part = token.split(".")[1];
    const normalized = part.replace(/-/g, "+").replace(/_/g, "/");
    const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "=");
    return JSON.parse(atob(padded));
  } catch {
    return {};
  }
}

function getCurrentEmail() {
  const token = getToken();
  return token ? (decodeJwtPayload(token).sub || "") : "";
}

function logout() {
  clearAuth();
  window.location.href = "index.html";
}

function requireAuth() {
  if (!getToken()) {
    window.location.href = "index.html";
  }
}

async function apiRequest(path, options = {}) {
  const config = { ...options };
  config.headers = authHeaders(config.headers || {});

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, config);
  } catch {
    const error = new Error("Unable to connect to the backend. Make sure Spring Boot is running.");
    error.status = 0;
    throw error;
  }

  const raw = await response.text();
  let data = null;
  if (raw) {
    try {
      data = JSON.parse(raw);
    } catch {
      data = raw;
    }
  }

  if (!response.ok) {
    if (response.status === 401) {
      clearAuth();
      throw Object.assign(new Error(data?.message || "Your session has expired. Please log in again."), {
        status: 401,
        code: data?.code
      });
    }

    const message =
      data?.message ||
      data?.detail ||
      data?.error ||
      (typeof data === "string" ? data : null) ||
      `Request failed (${response.status})`;

    throw Object.assign(new Error(String(message)), {
      status: response.status,
      code: data?.code
    });
  }

  return data;
}

window.AskPdfAPI = {
  API_BASE_URL,
  getToken,
  setToken,
  clearAuth,
  authHeaders,
  getCurrentEmail,
  logout,
  requireAuth,
  apiRequest
};
