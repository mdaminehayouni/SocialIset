// Écran d'inscription : POST /api/v1/auth/register
import { useState } from 'react';
import { View, Text, Pressable, StyleSheet } from 'react-native';
import Screen from '../components/Screen';
import { Logo, Input, Button, Banner, TextLink } from '../components/ui';
import { api } from '../api';
import { useAuth } from '../context/AuthContext';
import { colors, radius } from '../theme';
import { styles as loginStyles } from './LoginScreen';

// Rôles proposés à l'inscription. PROFESSOR est accepté, mais le compte reste
// "en attente" (PENDING) jusqu'à ce qu'un administrateur valide la demande.
const ROLES = [
  { value: 'STUDENT', label: 'Étudiant' },
  { value: 'PROFESSOR', label: 'Professeur' },
  { value: 'USER', label: 'Autre' },
];

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function RegisterScreen({ navigation }) {
  const { apiUrl, setFlash } = useAuth();
  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirm: '',
    role: 'STUDENT',
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState(null);
  const [loading, setLoading] = useState(false);

  // Met à jour un seul champ du formulaire
  const set = (field) => (value) => setForm({ ...form, [field]: value });

  // Mêmes règles que la Bean Validation du backend, pour un retour immédiat
  function validate() {
    const e = {};
    if (form.firstName.trim().length < 2) e.firstName = 'Au moins 2 caractères.';
    if (form.lastName.trim().length < 2) e.lastName = 'Au moins 2 caractères.';
    if (!EMAIL_REGEX.test(form.email.trim())) e.email = 'Adresse email invalide.';
    if (form.password.length < 8) e.password = 'Au moins 8 caractères.';
    if (form.confirm !== form.password) e.confirm = 'Les mots de passe ne correspondent pas.';
    setErrors(e);
    return Object.keys(e).length === 0;
  }

  async function handleRegister() {
    setServerError(null);
    if (!validate()) return;
    setLoading(true);
    const res = await api.register(apiUrl, {
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      email: form.email.trim().toLowerCase(),
      password: form.password,
      role: form.role,
    });
    setLoading(false);
    if (res.ok) {
      setFlash({
        type: 'success',
        text:
          form.role === 'PROFESSOR'
            ? 'Demande envoyée ! Un administrateur doit valider ton compte avant ta première connexion.'
            : 'Compte créé ! Tu peux maintenant te connecter.',
      });
      navigation.navigate('Login');
    } else {
      setServerError(res.error);
    }
  }

  return (
    <Screen>
      <Logo subtitle="Crée ton compte en quelques secondes." />

      <View style={loginStyles.card}>
        <Text style={loginStyles.title}>Inscription</Text>
        <Banner message={serverError} />

        <View style={styles.row}>
          <View style={styles.half}>
            <Input label="Prénom" autoCapitalize="words" value={form.firstName} onChangeText={set('firstName')} error={errors.firstName} />
          </View>
          <View style={styles.half}>
            <Input label="Nom" autoCapitalize="words" value={form.lastName} onChangeText={set('lastName')} error={errors.lastName} />
          </View>
        </View>

        <Input label="Email" placeholder="prenom.nom@exemple.tn" keyboardType="email-address" value={form.email} onChangeText={set('email')} error={errors.email} />
        <Input label="Mot de passe" placeholder="8 caractères minimum" secure value={form.password} onChangeText={set('password')} error={errors.password} />
        <Input label="Confirmer le mot de passe" secure value={form.confirm} onChangeText={set('confirm')} error={errors.confirm} />

        <Text style={styles.label}>Je suis</Text>
        <View style={styles.segment}>
          {ROLES.map((r) => {
            const active = form.role === r.value;
            return (
              <Pressable
                key={r.value}
                onPress={() => set('role')(r.value)}
                style={[styles.segmentItem, active && styles.segmentActive]}
              >
                <Text style={[styles.segmentText, active && { color: '#fff' }]}>{r.label}</Text>
              </Pressable>
            );
          })}
        </View>
        <Text style={styles.hint}>
          {form.role === 'PROFESSOR'
            ? 'Ta demande sera validée par un administrateur avant ta première connexion.'
            : 'Ton compte sera utilisable tout de suite.'}
        </Text>

        <Button title={form.role === 'PROFESSOR' ? 'Envoyer ma demande' : 'Créer mon compte'} onPress={handleRegister} loading={loading} />
      </View>

      <TextLink text="Déjà un compte ?" linkText="Se connecter" onPress={() => navigation.navigate('Login')} />
    </Screen>
  );
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', gap: 12 },
  half: { flex: 1 },
  label: { fontWeight: '600', color: colors.text, marginBottom: 6 },
  segment: {
    flexDirection: 'row',
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: radius,
    overflow: 'hidden',
  },
  segmentItem: { flex: 1, paddingVertical: 12, alignItems: 'center', backgroundColor: '#fff' },
  segmentActive: { backgroundColor: colors.primary },
  segmentText: { fontWeight: '600', color: colors.text },
  hint: { color: colors.muted, fontSize: 12, marginTop: 6, marginBottom: 8 },
});
