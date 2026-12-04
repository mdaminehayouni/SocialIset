// Création d'une communauté : POST /communities
// Publique : { name, description, isPrivate: false }
// Privée   : { name, description, isPrivate: true, joinKey, maxMembers }
import { useState } from 'react';
import { View, Text, Pressable, StyleSheet } from 'react-native';
import Screen from '../components/Screen';
import { Input, Button, Banner, TextLink } from '../components/ui';
import { api } from '../api';
import { colors, radius } from '../theme';
import { useAuth } from '../context/AuthContext';
import { styles as loginStyles } from './LoginScreen';

export default function CreateCommunityScreen({ navigation }) {
  const { apiUrl, token } = useAuth();
  // replace : le bouton retour de la communauté créée ramène à la liste, pas au formulaire
  const onCreated = (id) => navigation.replace('Community', { communityId: id });
  const goBack = () => navigation.goBack();
  const [form, setForm] = useState({ name: '', description: '', isPrivate: false, joinKey: '', maxMembers: '' });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  // set('name') renvoie une fonction qui met à jour form.name
  const set = (field) => (value) => setForm((f) => ({ ...f, [field]: value }));

  // Mêmes règles que le backend, pour afficher l'erreur avant d'envoyer
  function validate() {
    const e = {};
    const name = form.name.trim();
    if (name.length < 3 || name.length > 50) e.name = 'Entre 3 et 50 caractères.';
    if (form.isPrivate) {
      if (form.joinKey.length < 4) e.joinKey = 'Au moins 4 caractères.';
      const max = Number(form.maxMembers);
      if (!Number.isInteger(max) || max < 2 || max > 500) e.maxMembers = 'Un nombre entre 2 et 500.';
    }
    setErrors(e);
    return Object.keys(e).length === 0;
  }

  async function handleCreate() {
    setError(null);
    if (!validate()) return;
    setLoading(true);
    const payload = {
      name: form.name.trim(),
      description: form.description.trim() || null,
      isPrivate: form.isPrivate,
      ...(form.isPrivate && { joinKey: form.joinKey, maxMembers: Number(form.maxMembers) }),
    };
    const res = await api.createCommunity(apiUrl, token, payload);
    setLoading(false);
    if (res.ok) onCreated(res.data.id);
    else setError(res.error);
  }

  return (
    <Screen centered={false}>
      <View style={loginStyles.card}>
        <Text style={loginStyles.title}>Nouvelle communauté</Text>
        <Banner message={error} />

        <Input label="Nom" autoCapitalize="sentences" placeholder="Ex. Projet SOA G2" value={form.name} onChangeText={set('name')} error={errors.name} />
        <Input label="Description (facultatif)" autoCapitalize="sentences" multiline value={form.description} onChangeText={set('description')} />

        <Text style={styles.label}>Type</Text>
        <View style={styles.segment}>
          {[
            { value: false, label: '🌍 Publique' },
            { value: true, label: '🔒 Privée' },
          ].map((t) => {
            const active = form.isPrivate === t.value;
            return (
              <Pressable
                key={t.label}
                onPress={() => set('isPrivate')(t.value)}
                style={[styles.segmentItem, active && styles.segmentActive]}
              >
                <Text style={[styles.segmentText, active && { color: '#fff' }]}>{t.label}</Text>
              </Pressable>
            );
          })}
        </View>
        <Text style={styles.hint}>
          {form.isPrivate
            ? "On entre avec la clé, ou en envoyant une demande que tu acceptes."
            : 'Tout le monde peut la rejoindre.'}
        </Text>

        {form.isPrivate && (
          <>
            <Input label="Clé d'accès" placeholder="4 caractères minimum" secure value={form.joinKey} onChangeText={set('joinKey')} error={errors.joinKey} />
            <Input label="Nombre maximum de membres" placeholder="Ex. 10" keyboardType="number-pad" value={form.maxMembers} onChangeText={set('maxMembers')} error={errors.maxMembers} />
          </>
        )}

        <Button title="Créer" onPress={handleCreate} loading={loading} />
      </View>
      <TextLink text="" linkText="← Retour" onPress={goBack} />
    </Screen>
  );
}

const styles = StyleSheet.create({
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
  hint: { color: colors.muted, fontSize: 12, marginTop: 6, marginBottom: 12 },
});
