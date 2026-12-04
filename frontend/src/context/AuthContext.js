// État global de l'application, partagé par tous les écrans grâce au Context de React.
// Contient : l'utilisateur connecté, son token JWT, l'adresse de l'API,
// et les actions login / logout / changePassword / setApiUrl.
//
// Utilisation dans un écran :
//   const { user, token, apiUrl, logout } = useAuth();
import { createContext, useContext, useEffect, useRef, useState } from 'react';
import { api, setUnauthorizedHandler } from '../api';
import { DEFAULT_API_URL } from '../config';
import { KEYS, getItem, setItem, removeItem } from '../storage';

const AuthContext = createContext(null);

// Lit la date d'expiration ("exp", en secondes) dans la partie centrale du JWT.
// On ne vérifie pas la signature ici : c'est le rôle du serveur. Ça sert seulement
// à savoir quand déconnecter l'utilisateur sans attendre une erreur 401.
function readTokenExpiry(token) {
  try {
    const part = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/';
    let bits = 0;
    let value = 0;
    let json = '';
    for (const c of part.replace(/=+$/, '')) {
      value = (value << 6) | chars.indexOf(c);
      bits += 6;
      if (bits >= 8) {
        bits -= 8;
        json += String.fromCharCode((value >> bits) & 0xff);
      }
    }
    const exp = JSON.parse(json).exp;
    return typeof exp === 'number' ? exp * 1000 : null; // en millisecondes
  } catch {
    return null;
  }
}

function isExpired(token) {
  const expiry = readTokenExpiry(token);
  return expiry !== null && Date.now() >= expiry;
}

export function AuthProvider({ children }) {
  // 'loading' : on relit la session sauvegardée au démarrage
  // 'signedOut' / 'signedIn' : choisit les écrans affichés par la navigation
  const [status, setStatus] = useState('loading');
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(null);
  const [apiUrl, setApiUrlState] = useState(DEFAULT_API_URL);
  const [flash, setFlash] = useState(null); // { type, text } affiché sur l'écran de connexion
  const expiryTimer = useRef(null);

  // Efface la session (mémoire + stockage sécurisé)
  async function clearSession(message = null) {
    clearTimeout(expiryTimer.current);
    setUser(null);
    setToken(null);
    setFlash(message ? { type: 'error', text: message } : null);
    setStatus('signedOut');
    await Promise.all([removeItem(KEYS.token), removeItem(KEYS.user)]);
  }

  // Programme la déconnexion automatique à l'expiration du token
  function scheduleExpiry(accessToken) {
    clearTimeout(expiryTimer.current);
    const expiry = readTokenExpiry(accessToken);
    if (expiry === null) return;
    const delay = Math.min(expiry - Date.now(), 2 ** 31 - 1); // limite de setTimeout
    expiryTimer.current = setTimeout(
      () => clearSession('Ta session a expiré, reconnecte-toi.'),
      Math.max(delay, 0)
    );
  }

  // Au démarrage : on relit le token et on vérifie auprès du serveur qu'il est encore valide
  useEffect(() => {
    async function restore() {
      const [savedToken, savedUser, savedUrl] = await Promise.all([
        getItem(KEYS.token),
        getItem(KEYS.user),
        getItem(KEYS.apiUrl),
      ]);
      const url = savedUrl || DEFAULT_API_URL;
      setApiUrlState(url);

      if (!savedToken || isExpired(savedToken)) {
        await clearSession(savedToken ? 'Ta session a expiré, reconnecte-toi.' : null);
        return;
      }

      const res = await api.me(url, savedToken);
      if (res.ok) {
        setUser(res.data);
        await setItem(KEYS.user, JSON.stringify(res.data));
      } else if (res.status === 0 && savedUser) {
        // Serveur injoignable : on garde la session locale, les écrans afficheront l'erreur réseau
        setUser(JSON.parse(savedUser));
      } else {
        await clearSession(res.status === 401 ? 'Ta session a expiré, reconnecte-toi.' : null);
        return;
      }
      setToken(savedToken);
      scheduleExpiry(savedToken);
      setStatus('signedIn');
    }
    restore();
    return () => clearTimeout(expiryTimer.current);
  }, []);

  // Toute réponse 401 d'une requête authentifiée = token refusé : on déconnecte
  useEffect(() => {
    setUnauthorizedHandler(() => clearSession('Ta session a expiré, reconnecte-toi.'));
    return () => setUnauthorizedHandler(null);
  }, []);

  async function login(loggedUser, accessToken) {
    await Promise.all([
      setItem(KEYS.token, accessToken),
      setItem(KEYS.user, JSON.stringify(loggedUser)),
    ]);
    setUser(loggedUser);
    setToken(accessToken);
    setFlash(null);
    scheduleExpiry(accessToken);
    setStatus('signedIn');
  }

  function logout() {
    return clearSession(null);
  }

  // Renvoie la réponse de l'API : { ok, error } pour que l'écran affiche le résultat
  function changePassword(currentPassword, newPassword) {
    return api.changePassword(apiUrl, token, currentPassword, newPassword);
  }

  async function setApiUrl(url) {
    setApiUrlState(url);
    await setItem(KEYS.apiUrl, url);
  }

  const value = {
    status,
    user,
    token,
    apiUrl,
    flash,
    setFlash,
    isAdmin: user?.role === 'ADMIN',
    hasRole: (...roles) => roles.includes(user?.role),
    login,
    logout,
    changePassword,
    setApiUrl,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth doit être utilisé dans <AuthProvider>.');
  return context;
}
