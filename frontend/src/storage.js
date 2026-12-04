// Stockage sécurisé de la session (token JWT, utilisateur, adresse de l'API).
// Sur téléphone : expo-secure-store (Keychain sur iOS, Keystore chiffré sur Android).
// Sur le web, SecureStore n'existe pas : on garde les valeurs en mémoire seulement,
// pour ne jamais écrire le token en clair dans le localStorage du navigateur.
import { Platform } from 'react-native';
import * as SecureStore from 'expo-secure-store';

const memory = {};
const isWeb = Platform.OS === 'web';

export const KEYS = {
  token: 'socialiset.token',
  user: 'socialiset.user',
  apiUrl: 'socialiset.apiUrl',
};

export async function getItem(key) {
  if (isWeb) return memory[key] ?? null;
  try {
    return await SecureStore.getItemAsync(key);
  } catch {
    return null;
  }
}

export async function setItem(key, value) {
  if (isWeb) {
    memory[key] = value;
    return;
  }
  await SecureStore.setItemAsync(key, value);
}

export async function removeItem(key) {
  if (isWeb) {
    delete memory[key];
    return;
  }
  await SecureStore.deleteItemAsync(key);
}
