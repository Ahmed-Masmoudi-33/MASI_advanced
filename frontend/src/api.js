// Même origine, mêmes endpoints REST, session Spring Security et CSRF.
function csrfToken() {
  const cookie = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
  return cookie ? decodeURIComponent(cookie[1]) : "";
}
function csrfHeader() {
  return document.querySelector('meta[name="_csrf_header"]')?.content || "X-XSRF-TOKEN";
}
async function request(method, url, body) {
  const headers = { Accept: "application/json" };
  if (method !== "GET" && method !== "HEAD") {
    const token = csrfToken();
    if (!token) throw new Error("Session ou jeton CSRF absent. Actualisez la page et reconnectez-vous.");
    headers[csrfHeader()] = token;
  }
  const options = { method, headers, credentials: "same-origin" };
  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }
  const response = await fetch(url, options);
  const text = await response.text();
  let data = null;
  if (text) {
    try { data = JSON.parse(text); } catch { data = null; }
  }
  if (!response.ok) {
    const fallback = response.status === 401 ? "Session expirée. Reconnectez-vous."
      : response.status === 403 ? "Accès refusé." : "Erreur HTTP " + response.status;
    const error = new Error(data?.message || fallback);
    error.status = response.status;
    throw error;
  }
  if (text && data === null && response.status !== 204) {
    throw new Error("Réponse JSON invalide. Actualisez la page si la session a expiré.");
  }
  return data;
}
export const Api = {
  get: url => request("GET", url),
  post: (url, body) => request("POST", url, body),
  put: (url, body) => request("PUT", url, body),
  patch: (url, body) => request("PATCH", url, body),
  del: url => request("DELETE", url)
};
export async function list(url) {
  const data = await Api.get(url);
  if (!Array.isArray(data)) throw new Error("Réponse de liste invalide.");
  return data;
}
