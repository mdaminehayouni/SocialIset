// Onglet "Profil" : affiche les informations de l'utilisateur connecté,
// le bouton admin (demandes des professeurs), le changement de mot de passe et la déconnexion.
import { View, Text, StyleSheet } from 'react-native';
import Screen from '../components/Screen';
import { Logo, Button } from '../components/ui';
import { colors, radius } from '../theme';
import { styles as loginStyles } from './LoginScreen';
import { useAuth } from '../context/AuthContext';

const ROLE_LABELS = {
  USER: 'Utilisateur',
  STUDENT: 'Étudiant',
  PROFESSOR: 'Professeur',
  ADMIN: 'Administrateur',
};

export default function HomeScreen({ navigation }) {
  // Tout vient du Context : pas de props à faire passer depuis App.js
  const { user, token, logout, isAdmin } = useAuth();
  const initials = `${user?.firstName?.[0] ?? ''}${user?.lastName?.[0] ?? ''}`.toUpperCase();

  return (
    <Screen>
      <Logo />
      <View style={loginStyles.card}>
        <View style={styles.avatar}>
          <Text style={styles.avatarText}>{initials || '?'}</Text>
        </View>
        <Text style={styles.hello}>Bienvenue, {user?.firstName ?? ''} !</Text>
        <View style={styles.badge}>
          <Text style={styles.badgeText}>{ROLE_LABELS[user?.role] ?? user?.role ?? '—'}</Text>
        </View>

        <Info label="Nom complet" value={`${user?.firstName ?? ''} ${user?.lastName ?? ''}`} />
        <Info label="Email" value={user?.email} />
        <Info label="Identifiant" value={user?.id} />
        <Info label="Session (JWT)" value={token ? 'Active' : 'Inactive'} />


        {/* Bouton visible uniquement pour un administrateur */}
        {isAdmin && (
          <Button title="Demandes d'inscription des professeurs" onPress={() => navigation.navigate('AdminRequests')} />
        )}
        <Button title="Changer le mot de passe" variant="outline" onPress={() => navigation.navigate('ChangePassword')} />
        {/* logout : efface le token du stockage sécurisé, la navigation revient à la connexion */}
        <Button title="Se déconnecter" variant="outline" onPress={logout} />
      </View>
    </Screen>
  );
}

function Info({ label, value }) {
  return (
    <View style={styles.info}>
      <Text style={styles.infoLabel}>{label}</Text>
      <Text style={styles.infoValue}>{value || '—'}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  avatar: {
    alignSelf: 'center',
    width: 80,
    height: 80,
    borderRadius: 40,
    backgroundColor: colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: { color: '#fff', fontSize: 30, fontWeight: 'bold' },
  hello: { fontSize: 22, fontWeight: 'bold', textAlign: 'center', marginTop: 12, color: colors.text },
  badge: {
    alignSelf: 'center',
    backgroundColor: '#e8eefc',
    borderRadius: radius,
    paddingHorizontal: 12,
    paddingVertical: 4,
    marginTop: 8,
    marginBottom: 16,
  },
  badgeText: { color: colors.primaryDark, fontWeight: '600' },
  info: { borderTopWidth: 1, borderTopColor: colors.border, paddingVertical: 10 },
  infoLabel: { color: colors.muted, fontSize: 12 },
  infoValue: { color: colors.text, fontSize: 15, marginTop: 2 },
});
