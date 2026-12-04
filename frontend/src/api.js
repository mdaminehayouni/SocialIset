// Toutes les requêtes vers l'API passent par ce fichier.
// Les écrans n'appellent jamais fetch directement : s'il faut changer une route,
// c'est ici qu'on le fait.

// Traduit une réponse d'erreur de l'API en un message lisible.
// Format attendu (défini par ton @RestControllerAdvice) :
//   { "error": { "code": "EMAIL_ALREADY_USED", "message": "Cet email est déjà utilisé." } }
function extractErrorMessage(status, data) {
  if (data && typeof data === "object" && data.error) {
    const {message, code} = data.error;
    return message || code || `Erreur ${status}`;
  }
  if (typeof data === "string" && data.length > 0 && data.length < 200)
    return data;
  if (status === 401) return "Email ou mot de passe incorrect.";
  if (status === 409) return "Cet email est déjà utilisé.";
  if (status >= 500)
    return "Le serveur a rencontré une erreur. Réessaie plus tard.";
  return `Erreur ${status}`;
}

// Fonction appelée quand le serveur répond 401 à une requête qui portait un token :
// le token est expiré ou invalide. AuthContext s'y abonne pour déconnecter l'utilisateur.
let onUnauthorized = null;
export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler;
}

// Envoie une requête et renvoie toujours un objet { ok, status, data, error }.
// "ok" vaut true pour un code 2xx. "error" contient un message prêt à afficher.
export async function request(baseUrl, method, path, body, token) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 10000); // 10 s maximum

  const headers = {"Content-Type": "application/json"};
  if (token) headers.Authorization = `Bearer ${token}`; // le JWT reçu au login

  try {
    const url = `${baseUrl.trim().replace(/\/$/, "")}/api/v1${path}`;
    const response = await fetch(url, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined,
      signal: controller.signal,
    });
    const text = await response.text();
    let data = null;
    try {
      data = text ? JSON.parse(text) : null;
    } catch {
      data = text;
    }
    if (response.status === 401 && token && onUnauthorized) onUnauthorized();
    return {
      ok: response.ok,
      status: response.status,
      data,
      error: response.ok ? null : extractErrorMessage(response.status, data),
    };
  } catch (e) {
    return {
      ok: false,
      status: 0,
      data: null,
      error:
        e.name === "AbortError"
          ? "Le serveur ne répond pas. Vérifie l'adresse de l'API (icône ⚙)."
          : "Impossible de joindre le serveur. Vérifie l'adresse de l'API (icône ⚙).",
    };
  } finally {
    clearTimeout(timer);
  }
}

// Fonctions par route : une fonction = une route de l'API
export const api = {
  register: (baseUrl, payload) =>
    request(baseUrl, "POST", "/auth/register", payload),
  login: (baseUrl, email, password) =>
    request(baseUrl, "POST", "/auth/login", {email, password}),
  health: baseUrl => request(baseUrl, "GET", "/health"),

  // Compte de l'utilisateur connecté
  me: (baseUrl, token) => request(baseUrl, "GET", "/users/me", null, token),
  changePassword: (baseUrl, token, currentPassword, newPassword) =>
    request(
      baseUrl,
      "PUT",
      "/users/me/password",
      {currentPassword, newPassword},
      token,
    ),

  // Administration des demandes d'inscription des professeurs
  listRegistrations: (baseUrl, token, status = "PENDING") =>
    request(
      baseUrl,
      "GET",
      `/admin/registrations?status=${status}`,
      null,
      token,
    ),
  approveRegistration: (baseUrl, token, id) =>
    request(
      baseUrl,
      "PATCH",
      `/admin/registrations/${id}/approve`,
      null,
      token,
    ),
  rejectRegistration: (baseUrl, token, id) =>
    request(baseUrl, "PATCH", `/admin/registrations/${id}/reject`, null, token),

  // Communautés (sprint 2)
  listCommunities: (baseUrl, token) =>
    request(baseUrl, "GET", "/communities", null, token),
  getCommunity: (baseUrl, token, id) =>
    request(baseUrl, "GET", `/communities/${id}`, null, token),
  // payload : { name, description, isPrivate, joinKey, maxMembers }
  createCommunity: (baseUrl, token, payload) =>
    request(baseUrl, "POST", "/communities", payload, token),
  deleteCommunity: (baseUrl, token, id) =>
    request(baseUrl, "DELETE", `/communities/${id}`, null, token),
  // joinKey : seulement pour une communauté privée (sinon null)
  joinCommunity: (baseUrl, token, id, joinKey) =>
    request(
      baseUrl,
      "POST",
      `/communities/${id}/join`,
      joinKey ? {joinKey} : null,
      token,
    ),
  leaveCommunity: (baseUrl, token, id) =>
    request(baseUrl, "POST", `/communities/${id}/leave`, null, token),
  requestAccess: (baseUrl, token, id) =>
    request(baseUrl, "POST", `/communities/${id}/requests`, null, token),
  listAccessRequests: (baseUrl, token, id) =>
    request(baseUrl, "GET", `/communities/${id}/requests`, null, token),
  approveAccessRequest: (baseUrl, token, id, userId) =>
    request(
      baseUrl,
      "POST",
      `/communities/${id}/requests/${userId}/approve`,
      null,
      token,
    ),
  rejectAccessRequest: (baseUrl, token, id, userId) =>
    request(
      baseUrl,
      "POST",
      `/communities/${id}/requests/${userId}/reject`,
      null,
      token,
    ),
  listMembers: (baseUrl, token, id) =>
    request(baseUrl, "GET", `/communities/${id}/members`, null, token),
  removeMember: (baseUrl, token, id, userId) =>
    request(
      baseUrl,
      "DELETE",
      `/communities/${id}/members/${userId}`,
      null,
      token,
    ),

  // Publications : communityId = null pour le fil public, sinon l'id de la communauté
  listPosts: (baseUrl, token, communityId) =>
    request(
      baseUrl,
      "GET",
      communityId ? `/communities/${communityId}/posts` : "/posts",
      null,
      token,
    ),
  // payload : { title, content }
  createPost: (baseUrl, token, communityId, payload) =>
    request(
      baseUrl,
      "POST",
      communityId ? `/communities/${communityId}/posts` : "/posts",
      payload,
      token,
    ),
  getPost: (baseUrl, token, postId) =>
    request(baseUrl, "GET", `/posts/${postId}`, null, token),
  deletePost: (baseUrl, token, postId) =>
    request(baseUrl, "DELETE", `/posts/${postId}`, null, token),

  // Commentaires
  listComments: (baseUrl, token, postId) =>
    request(baseUrl, "GET", `/posts/${postId}/comments`, null, token),
  createComment: (baseUrl, token, postId, content) =>
    request(baseUrl, "POST", `/posts/${postId}/comments`, {content}, token),
  deleteComment: (baseUrl, token, commentId) =>
    request(baseUrl, "DELETE", `/comments/${commentId}`, null, token),
};

// La réponse de login est { token, user } : on garde le token (JWT) pour
// l'envoyer ensuite dans l'en-tête Authorization: Bearer <token>.
export function readAuthResponse(data) {
  if (!data || typeof data !== "object") return {user: null, token: null};
  return {
    user: data.user ?? data,
    token: data.token ?? data.accessToken ?? null,
  };
}
