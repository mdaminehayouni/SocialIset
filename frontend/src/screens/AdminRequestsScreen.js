// Écran admin : liste des professeurs en attente, avec Accepter / Refuser.
// Routes : GET /admin/registrations, PATCH /admin/registrations/{id}/approve et /reject
import { useEffect, useState } from 'react';
import { View, Text, ActivityIndicator, StyleSheet } from 'react-native';
import Screen from '../components/Screen';
import { Button, Banner, TextLink } from '../components/ui';
import { api } from '../api';
import { colors, radius } from '../theme';
import { useAuth } from '../context/AuthContext';
import { styles as loginStyles } from './LoginScreen';

export default function AdminRequestsScreen({ navigation }) {
  const { apiUrl, token } = useAuth();
  const goBack = () => navigation.goBack();
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null); // demande en cours de traitement
  const [message, setMessage] = useState(null); // { type, text }

  async function load() {
    setLoading(true);
    const res = await api.listRegistrations(apiUrl, token);
    setLoading(false);
    if (res.ok) setRequests(res.data ?? []);
    else setMessage({ type: 'error', text: res.error });
  }

  // useEffect avec [] : s'exécute une seule fois, à l'ouverture de l'écran
  useEffect(() => {
    load();
  }, []);

  async function decide(person, approve) {
    setBusyId(person.id);
    const res = approve
      ? await api.approveRegistration(apiUrl, token, person.id)
      : await api.rejectRegistration(apiUrl, token, person.id);
    setBusyId(null);
    if (res.ok) {
      // On retire la demande traitée de la liste affichée
      setRequests((list) => list.filter((p) => p.id !== person.id));
      setMessage({
        type: 'success',
        text: `${person.firstName} ${person.lastName} : demande ${approve ? 'acceptée' : 'refusée'}.`,
      });
    } else {
      setMessage({ type: 'error', text: res.error });
    }
  }

  return (
    <Screen centered={false}>
      <View style={loginStyles.card}>
        <Text style={loginStyles.title}>Demandes des professeurs</Text>
        <Banner type={message?.type} message={message?.text} />

        {loading && <ActivityIndicator color={colors.primary} />}
        {!loading && requests.length === 0 && (
          <Text style={styles.empty}>Aucune demande en attente.</Text>
        )}

        {requests.map((p) => (
          <View key={p.id} style={styles.item}>
            <Text style={styles.name}>
              {p.firstName} {p.lastName}
            </Text>
            <Text style={styles.email}>{p.email}</Text>
            {p.createdAt && (
              <Text style={styles.date}>Demande du {new Date(p.createdAt).toLocaleDateString('fr-FR')}</Text>
            )}
            <View style={styles.actions}>
              <View style={{ flex: 1 }}>
                <Button title="Accepter" loading={busyId === p.id} onPress={() => decide(p, true)} />
              </View>
              <View style={{ flex: 1 }}>
                <Button title="Refuser" variant="outline" disabled={busyId === p.id} onPress={() => decide(p, false)} />
              </View>
            </View>
          </View>
        ))}

        <Button title="Actualiser" variant="outline" onPress={load} />
      </View>
      <TextLink text="" linkText="← Retour" onPress={goBack} />
    </Screen>
  );
}

const styles = StyleSheet.create({
  empty: { color: colors.muted, textAlign: 'center', marginVertical: 12 },
  item: {
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: radius,
    padding: 12,
    marginBottom: 12,
  },
  name: { fontWeight: 'bold', fontSize: 16, color: colors.text },
  email: { color: colors.muted, marginTop: 2 },
  date: { color: colors.muted, fontSize: 12, marginTop: 2 },
  actions: { flexDirection: 'row', gap: 10, marginTop: 8 },
});
