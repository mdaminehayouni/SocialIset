// Écran de connexion : POST /api/v1/auth/login
import { useState } from 'react';
import { View, Text, Pressable, StyleSheet } from 'react-native';
import Screen from '../components/Screen';
import { Logo, Input, Button, Banner, TextLink } from '../components/ui';
import { api, readAuthResponse } from '../api';
import { useAuth } from '../context/AuthContext';
import { colors, radius } from '../theme';

export default function LoginScreen({ navigation }) {
  // État global (Context) : adresse de l'API, action login, message de succès/expiration
  const { apiUrl, login, flash, setFlash } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState(null);
  const [loading, setLoading] = useState(false);

  // Vérification côté téléphone, avant d'appeler l'API
  function validate() {
    const e = {};
    if (!email.trim()) e.email = "L'email est obligatoire.";
    if (!password) e.password = 'Le mot de passe est obligatoire.';
    setErrors(e);
    return Object.keys(e).length === 0;
  }

  async function handleLogin() {
    setServerError(null);
    if (!validate()) return;
    setLoading(true);
    const res = await api.login(apiUrl, email.trim().toLowerCase(), password);
    setLoading(false);
    if (res.ok) {
      const { user, token } = readAuthResponse(res.data);
      await login(user, token); // token rangé dans SecureStore, puis passage aux onglets
    } else {
      setServerError(res.error);
    }
  }

  return (
    <Screen>
      {/* Icône ⚙ pour changer l'adresse de l'API */}
      <Pressable style={styles.gear} onPress={() => navigation.navigate('Settings')} hitSlop={12}>
        <Text style={styles.gearText}>⚙</Text>
      </Pressable>

      <Logo subtitle="Partage tes ressources, échange avec ta communauté." />

      <View style={styles.card}>
        <Text style={styles.title}>Connexion</Text>
        <Banner type={flash?.type} message={flash?.text} />
        <Banner message={serverError} />
        <Input
          label="Email"
          placeholder="prenom.nom@exemple.tn"
          keyboardType="email-address"
          autoComplete="email"
          value={email}
          onChangeText={setEmail}
          error={errors.email}
        />
        <Input
          label="Mot de passe"
          placeholder="••••••••"
          secure
          value={password}
          onChangeText={setPassword}
          error={errors.password}
          onSubmitEditing={handleLogin}
        />
        <Button title="Se connecter" onPress={handleLogin} loading={loading} />
      </View>

      <TextLink text="Pas encore de compte ?" linkText="S'inscrire" onPress={() => {
          setFlash(null);
          navigation.navigate('Register');
        }} />
    </Screen>
  );
}

export const styles = StyleSheet.create({
  card: { backgroundColor: colors.card, borderRadius: radius + 4, padding: 20, elevation: 2 },
  title: { fontSize: 22, fontWeight: 'bold', color: colors.text, marginBottom: 16 },
  gear: { position: 'absolute', top: 16, right: 0, padding: 4 },
  gearText: { fontSize: 24, color: colors.muted },
});
