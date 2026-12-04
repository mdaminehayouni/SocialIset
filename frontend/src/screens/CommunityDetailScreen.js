// Détail d'une communauté. Ce qu'on affiche dépend de qui regarde :
//  - pas membre : Rejoindre (publique), ou clé / demande d'accès (privée)
//  - membre     : la liste des membres, les publications, Quitter
//  - créateur   : les demandes en attente (Accepter / Refuser), Retirer un membre, Supprimer
import { useEffect, useRef, useState } from 'react';
import { View, Text, ActivityIndicator, Pressable, StyleSheet } from 'react-native';
import Screen from '../components/Screen';
import { Input, Button, Banner, TextLink } from '../components/ui';
import { api } from '../api';
import { colors, radius } from '../theme';
import { styles as loginStyles } from './LoginScreen';
import { Tag } from './CommunitiesScreen';
import { PostFeed } from '../components/posts';
import { useAuth } from '../context/AuthContext';

const ROLE_LABELS = { USER: 'Utilisateur', STUDENT: 'Étudiant', PROFESSOR: 'Enseignant', ADMIN: 'Admin' };

export default function CommunityDetailScreen({ navigation, route }) {
  const { apiUrl, token, user } = useAuth();
  const { communityId } = route.params;
  const openPost = (id) => navigation.navigate('Post', { postId: id });
  const goBack = () => navigation.goBack();
  const [community, setCommunity] = useState(null);
  const [members, setMembers] = useState([]);
  const [requests, setRequests] = useState([]);
  const [joinKey, setJoinKey] = useState('');
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(null); // quelle action est en cours (pour le spinner)
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [message, setMessage] = useState(null); // { type, text }

  // Charge la communauté, puis les membres (si membre) et les demandes (si créateur)
  async function load() {
    setLoading(true);
    const res = await api.getCommunity(apiUrl, token, communityId);
    if (!res.ok) {
      setLoading(false);
      setMessage({ type: 'error', text: res.error });
      return;
    }
    const c = res.data;
    setCommunity(c);
    if (c.isMember) {
      const m = await api.listMembers(apiUrl, token, communityId);
      if (m.ok) setMembers(m.data ?? []);
    } else {
      setMembers([]);
    }
    if (c.isOwner) {
      const r = await api.listAccessRequests(apiUrl, token, communityId);
      if (r.ok) setRequests(r.data ?? []);
    } else {
      setRequests([]);
    }
    setLoading(false);
  }

  useEffect(() => {
    load();
  }, []);

  // En revenant d'une publication (supprimée peut-être), on recharge la communauté et ses posts
  const [refreshKey, setRefreshKey] = useState(0);
  const firstFocus = useRef(true);
  useEffect(
    () =>
      navigation.addListener('focus', () => {
        if (firstFocus.current) {
          firstFocus.current = false;
          return;
        }
        setRefreshKey((k) => k + 1);
        load();
      }),
    [navigation]
  );

  // Lance une action, affiche le message, puis recharge l'écran
  async function run(name, action, successText) {
    setBusy(name);
    setMessage(null);
    const res = await action();
    setBusy(null);
    if (res.ok) {
      setMessage({ type: 'success', text: successText });
      await load();
    } else {
      setMessage({ type: 'error', text: res.error });
    }
    return res;
  }

  async function handleDelete() {
    if (!confirmDelete) {
      setConfirmDelete(true); // premier appui : on demande confirmation
      return;
    }
    setBusy('delete');
    const res = await api.deleteCommunity(apiUrl, token, communityId);
    setBusy(null);
    if (res.ok) goBack();
    else setMessage({ type: 'error', text: res.error });
  }

  if (loading && !community) {
    return (
      <Screen>
        <ActivityIndicator color={colors.primary} />
      </Screen>
    );
  }
  if (!community) {
    return (
      <Screen>
        <Banner message={message?.text} />
        <TextLink text="" linkText="← Retour" onPress={goBack} />
      </Screen>
    );
  }

  const c = community;
  return (
    <Screen centered={false}>
      <View style={loginStyles.card}>
        <View style={styles.header}>
          <Text style={[loginStyles.title, { marginBottom: 0, flexShrink: 1 }]}>{c.name}</Text>
          <Tag text={c.isPrivate ? '🔒 Privée' : '🌍 Publique'} />
        </View>
        {c.description ? <Text style={styles.description}>{c.description}</Text> : null}
        <Text style={styles.count}>
          {c.memberCount}
          {c.maxMembers ? ` / ${c.maxMembers}` : ''} membre{c.memberCount > 1 ? 's' : ''}
          {c.isOwner ? ' · Tu es le créateur' : c.isMember ? ' · Tu es membre' : ''}
        </Text>

        <Banner type={message?.type} message={message?.text} />

        {/* ----- Pas encore membre ----- */}
        {!c.isMember && !c.isPrivate && (
          <Button
            title="Rejoindre"
            loading={busy === 'join'}
            onPress={() => run('join', () => api.joinCommunity(apiUrl, token, c.id, null), 'Bienvenue dans la communauté !')}
          />
        )}

        {!c.isMember && c.isPrivate && (
          <View>
            <Text style={styles.section}>Entrer avec la clé</Text>
            <Input label="Clé d'accès" secure value={joinKey} onChangeText={setJoinKey} />
            <Button
              title="Entrer"
              loading={busy === 'join'}
              disabled={!joinKey}
              onPress={() => run('join', () => api.joinCommunity(apiUrl, token, c.id, joinKey), 'Bienvenue dans la communauté !')}
            />
            <Text style={styles.or}>ou</Text>
            {c.hasPendingRequest ? (
              <Text style={styles.pending}>⏳ Ta demande d'accès est en attente de réponse du créateur.</Text>
            ) : (
              <Button
                title="Demander l'accès au créateur"
                variant="outline"
                loading={busy === 'request'}
                onPress={() => run('request', () => api.requestAccess(apiUrl, token, c.id), 'Demande envoyée au créateur.')}
              />
            )}
          </View>
        )}

        {/* ----- Créateur : demandes en attente ----- */}
        {c.isOwner && c.isPrivate && (
          <View>
            <Text style={styles.section}>Demandes d'accès ({requests.length})</Text>
            {requests.length === 0 && <Text style={styles.empty}>Aucune demande en attente.</Text>}
            {requests.map((p) => (
              <View key={p.id} style={styles.person}>
                <Text style={styles.personName}>
                  {p.firstName} {p.lastName} <Text style={styles.role}>· {ROLE_LABELS[p.role] ?? p.role}</Text>
                </Text>
                <View style={styles.actions}>
                  <View style={{ flex: 1 }}>
                    <Button
                      title="Accepter"
                      loading={busy === `approve-${p.id}`}
                      onPress={() => run(`approve-${p.id}`, () => api.approveAccessRequest(apiUrl, token, c.id, p.id), `${p.firstName} a rejoint la communauté.`)}
                    />
                  </View>
                  <View style={{ flex: 1 }}>
                    <Button
                      title="Refuser"
                      variant="outline"
                      loading={busy === `reject-${p.id}`}
                      onPress={() => run(`reject-${p.id}`, () => api.rejectAccessRequest(apiUrl, token, c.id, p.id), `Demande de ${p.firstName} refusée.`)}
                    />
                  </View>
                </View>
              </View>
            ))}
          </View>
        )}

        {/* ----- Membres (visible par les membres) ----- */}
        {c.isMember && (
          <View>
            <Text style={styles.section}>Membres ({members.length})</Text>
            {members.map((m) => (
              <View key={m.id} style={styles.memberRow}>
                <Text style={styles.personName}>
                  {m.firstName} {m.lastName} <Text style={styles.role}>· {m.isOwner ? 'Créateur' : ROLE_LABELS[m.role] ?? m.role}</Text>
                </Text>
                {c.isOwner && !m.isOwner && (
                  <Pressable
                    hitSlop={8}
                    disabled={busy === `remove-${m.id}`}
                    onPress={() => run(`remove-${m.id}`, () => api.removeMember(apiUrl, token, c.id, m.id), `${m.firstName} a été retiré.`)}
                  >
                    <Text style={styles.remove}>{busy === `remove-${m.id}` ? '…' : 'Retirer'}</Text>
                  </Pressable>
                )}
              </View>
            ))}
          </View>
        )}

        {/* ----- Publications de la communauté (membres seulement) ----- */}
        {c.isMember && (
          <View>
            <Text style={styles.section}>Publications</Text>
            <PostFeed key={refreshKey} apiUrl={apiUrl} token={token} user={user} communityId={c.id} openPost={openPost} />
          </View>
        )}

        {/* ----- Quitter / Supprimer ----- */}
        {c.isMember && !c.isOwner && (
          <Button
            title="Quitter la communauté"
            variant="outline"
            loading={busy === 'leave'}
            onPress={() => run('leave', () => api.leaveCommunity(apiUrl, token, c.id), 'Tu as quitté la communauté.')}
          />
        )}
        {c.isOwner && (
          <Button
            title={confirmDelete ? 'Appuie encore pour confirmer la suppression' : 'Supprimer la communauté'}
            variant="outline"
            loading={busy === 'delete'}
            onPress={handleDelete}
          />
        )}
      </View>
      <TextLink text="" linkText="← Retour aux communautés" onPress={goBack} />
    </Screen>
  );
}

const styles = StyleSheet.create({
  header: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', gap: 8 },
  description: { color: colors.text, marginTop: 8 },
  count: { color: colors.muted, marginTop: 6, marginBottom: 14 },
  section: { fontWeight: 'bold', fontSize: 16, color: colors.text, marginTop: 14, marginBottom: 8 },
  or: { textAlign: 'center', color: colors.muted, marginVertical: 8 },
  pending: { color: colors.muted, textAlign: 'center', marginVertical: 8 },
  empty: { color: colors.muted, marginBottom: 8 },
  person: { borderWidth: 1, borderColor: colors.border, borderRadius: radius, padding: 10, marginBottom: 10 },
  personName: { fontWeight: '600', color: colors.text },
  role: { fontWeight: 'normal', color: colors.muted },
  actions: { flexDirection: 'row', gap: 10, marginTop: 4 },
  memberRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 10,
    borderTopWidth: 1,
    borderTopColor: colors.border,
  },
  remove: { color: colors.danger, fontWeight: '600' },
});
