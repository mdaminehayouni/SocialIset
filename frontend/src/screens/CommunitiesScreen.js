// Liste des communautés : GET /communities
// Un appui sur une communauté ouvre son détail.
import { useEffect, useState } from 'react';
import { View, Text, Pressable, ActivityIndicator, StyleSheet } from 'react-native';
import Screen from '../components/Screen';
import { Button, Banner } from '../components/ui';
import { api } from '../api';
import { colors, radius } from '../theme';
import { useAuth } from '../context/AuthContext';
import { styles as loginStyles } from './LoginScreen';

// Seuls les étudiants et les enseignants (et l'admin) peuvent créer une communauté
export const CAN_USE_COMMUNITIES = ['STUDENT', 'PROFESSOR', 'ADMIN'];

export default function CommunitiesScreen({ navigation }) {
  const { apiUrl, token, user } = useAuth();
  const openCommunity = (id) => navigation.navigate('Community', { communityId: id });
  const goToCreate = () => navigation.navigate('CreateCommunity');
  const [communities, setCommunities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  async function load() {
    setLoading(true);
    setError(null);
    const res = await api.listCommunities(apiUrl, token);
    setLoading(false);
    if (res.ok) setCommunities(res.data ?? []);
    else setError(res.error);
  }

  // "focus" : à l'ouverture de l'onglet et à chaque retour sur cet écran
  useEffect(() => navigation.addListener('focus', load), [navigation]);

  return (
    <Screen centered={false}>
      <View style={loginStyles.card}>
        <Text style={loginStyles.title}>Communautés</Text>
        <Banner message={error} />

        {CAN_USE_COMMUNITIES.includes(user?.role) && (
          <Button title="+ Créer une communauté" onPress={goToCreate} />
        )}
        <View style={{ height: 12 }} />

        {loading && <ActivityIndicator color={colors.primary} />}
        {!loading && communities.length === 0 && (
          <Text style={styles.empty}>Aucune communauté pour l'instant. Crée la première !</Text>
        )}

        {communities.map((c) => (
          <Pressable
            key={c.id}
            onPress={() => openCommunity(c.id)}
            style={({ pressed }) => [styles.item, pressed && { opacity: 0.7 }]}
          >
            <View style={styles.itemHeader}>
              <Text style={styles.name}>{c.name}</Text>
              <Tag text={c.isPrivate ? '🔒 Privée' : '🌍 Publique'} />
            </View>
            {c.description ? (
              <Text style={styles.description} numberOfLines={2}>
                {c.description}
              </Text>
            ) : null}
            <View style={styles.tags}>
              <Text style={styles.count}>
                {c.memberCount}
                {c.maxMembers ? ` / ${c.maxMembers}` : ''} membre{c.memberCount > 1 ? 's' : ''}
              </Text>
              {c.isOwner && <Tag text="Créateur" color={colors.primary} />}
              {c.isMember && !c.isOwner && <Tag text="Membre" color={colors.success} />}
              {c.hasPendingRequest && <Tag text="Demande envoyée" color={colors.muted} />}
              {c.pendingRequestCount > 0 && (
                <Tag text={`${c.pendingRequestCount} demande(s)`} color={colors.danger} />
              )}
            </View>
          </Pressable>
        ))}

        <Button title="Actualiser" variant="outline" onPress={load} />
      </View>
    </Screen>
  );
}

// Petite étiquette colorée
export function Tag({ text, color = colors.text }) {
  return (
    <View style={[styles.tag, { borderColor: color }]}>
      <Text style={[styles.tagText, { color }]}>{text}</Text>
    </View>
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
  itemHeader: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', gap: 8 },
  name: { fontWeight: 'bold', fontSize: 16, color: colors.text, flexShrink: 1 },
  description: { color: colors.muted, marginTop: 4 },
  tags: { flexDirection: 'row', flexWrap: 'wrap', alignItems: 'center', gap: 6, marginTop: 8 },
  count: { color: colors.muted, fontSize: 13, marginRight: 4 },
  tag: { borderWidth: 1, borderRadius: 8, paddingHorizontal: 8, paddingVertical: 2 },
  tagText: { fontSize: 12, fontWeight: '600' },
});
