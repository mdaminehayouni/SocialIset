// Composants des publications, façon "fil d'actualité" de réseau social.
// Utilisés par le fil public (onglet Accueil) ET par les communautés.
import { useEffect, useState } from 'react';
import { View, Text, TextInput, Pressable, ActivityIndicator, StyleSheet } from 'react-native';
import { Button, Banner } from './ui';
import { api } from '../api';
import { colors, radius } from '../theme';

const ROLE_LABELS = { USER: 'Utilisateur', STUDENT: 'Étudiant', PROFESSOR: 'Enseignant', ADMIN: 'Admin' };
const AVATAR_COLORS = ['#2f5bd3', '#1b7f3b', '#c2410c', '#7c3aed', '#0e7490', '#be185d'];

// "17/11/2026 10:05"
export function formatDate(iso) {
  if (!iso) return '';
  const d = new Date(iso);
  const pad = (n) => String(n).padStart(2, '0');
  return `${pad(d.getDate())}/${pad(d.getMonth() + 1)}/${d.getFullYear()} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

// "à l'instant", "il y a 5 min", "il y a 3 h", "il y a 2 j", puis la date
export function timeAgo(iso) {
  if (!iso) return '';
  const seconds = Math.floor((Date.now() - new Date(iso).getTime()) / 1000);
  if (seconds < 60) return "à l'instant";
  if (seconds < 3600) return `il y a ${Math.floor(seconds / 60)} min`;
  if (seconds < 86400) return `il y a ${Math.floor(seconds / 3600)} h`;
  if (seconds < 7 * 86400) return `il y a ${Math.floor(seconds / 86400)} j`;
  return formatDate(iso).slice(0, 10);
}

// Rond avec les initiales. La couleur dépend du nom : une personne garde toujours la même.
export function Avatar({ person, size = 40 }) {
  const first = person?.firstName?.trim() ?? '';
  const last = person?.lastName?.trim() ?? '';
  const initials = `${first[0] ?? ''}${last[0] ?? ''}`.toUpperCase() || '?';
  const code = [...(first + last)].reduce((sum, ch) => sum + ch.charCodeAt(0), 0);
  return (
    <View
      style={{
        width: size,
        height: size,
        borderRadius: size / 2,
        backgroundColor: AVATAR_COLORS[code % AVATAR_COLORS.length],
        alignItems: 'center',
        justifyContent: 'center',
      }}
    >
      <Text style={{ color: '#fff', fontWeight: 'bold', fontSize: size * 0.4 }}>{initials}</Text>
    </View>
  );
}

// En-tête d'un post ou d'un commentaire : avatar + "Sarra Ben Ali" + "Étudiant · il y a 5 min"
export function AuthorHeader({ author, date, size = 40, right }) {
  return (
    <View style={styles.authorRow}>
      <Avatar person={author} size={size} />
      <View style={{ flex: 1 }}>
        <Text style={styles.authorName}>
          {author?.firstName} {author?.lastName}
        </Text>
        <Text style={styles.meta}>
          {author?.role ? `${ROLE_LABELS[author.role] ?? author.role} · ` : ''}
          {timeAgo(date)}
        </Text>
      </View>
      {right}
    </View>
  );
}

// Charge les posts du fil public (communityId = null) ou d'une communauté.
// C'est un "hook" : une fonction réutilisable qui garde son propre état.
export function usePosts(apiUrl, token, communityId) {
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  async function load() {
    setLoading(true);
    setError(null);
    const res = await api.listPosts(apiUrl, token, communityId);
    setLoading(false);
    if (res.ok) setPosts(res.data ?? []);
    else setError(res.error);
  }

  useEffect(() => {
    load();
  }, [communityId]);

  // Ajoute un post qu'on vient de publier en haut de la liste
  const addPost = (post) => setPosts((list) => [post, ...list]);
  return { posts, loading, error, load, addPost };
}

// "Quoi de neuf ?" : une petite barre qui s'ouvre en formulaire quand on appuie dessus
export function PostComposer({ apiUrl, token, communityId, user, onPosted }) {
  const [open, setOpen] = useState(false);
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  function close() {
    setOpen(false);
    setTitle('');
    setContent('');
    setError(null);
  }

  async function publish() {
    if (!title.trim() || !content.trim()) {
      setError('Le titre et le contenu sont obligatoires.');
      return;
    }
    setError(null);
    setLoading(true);
    const res = await api.createPost(apiUrl, token, communityId, { title: title.trim(), content: content.trim() });
    setLoading(false);
    if (res.ok) {
      close();
      onPosted(res.data);
    } else {
      setError(res.error);
    }
  }

  return (
    <View style={styles.box}>
      <View style={styles.authorRow}>
        <Avatar person={user} />
        {!open ? (
          <Pressable style={styles.pill} onPress={() => setOpen(true)}>
            <Text style={styles.pillText}>Quoi de neuf, {user?.firstName} ?</Text>
          </Pressable>
        ) : (
          <Text style={[styles.authorName, { flex: 1 }]}>Nouvelle publication</Text>
        )}
      </View>

      {open && (
        <View style={{ marginTop: 12 }}>
          <Banner message={error} />
          <TextInput
            style={styles.titleInput}
            placeholder="Titre"
            placeholderTextColor="#9aa1b1"
            value={title}
            onChangeText={setTitle}
            maxLength={120}
            autoFocus
          />
          <TextInput
            style={styles.contentInput}
            placeholder="Partage une question, une info, un cours…"
            placeholderTextColor="#9aa1b1"
            multiline
            value={content}
            onChangeText={setContent}
            maxLength={5000}
            textAlignVertical="top"
          />
          <View style={styles.composerActions}>
            <View style={{ flex: 1 }}>
              <Button title="Annuler" variant="outline" onPress={close} disabled={loading} />
            </View>
            <View style={{ flex: 1 }}>
              <Button title="Publier" onPress={publish} loading={loading} />
            </View>
          </View>
        </View>
      )}
    </View>
  );
}

// Une publication dans le fil : en-tête, titre, texte, compteur, bouton Commenter
export function PostCard({ post, onPress }) {
  return (
    <View style={styles.box}>
      <Pressable onPress={onPress}>
        <AuthorHeader author={post.author} date={post.createdAt} />
        <Text style={styles.title}>{post.title}</Text>
        <Text style={styles.content} numberOfLines={6}>
          {post.content}
        </Text>
        {post.commentCount > 0 && (
          <Text style={styles.counter}>
            {post.commentCount} commentaire{post.commentCount > 1 ? 's' : ''}
          </Text>
        )}
      </Pressable>
      <View style={styles.actionsBar}>
        <Pressable onPress={onPress} style={({ pressed }) => [styles.action, pressed && styles.actionPressed]}>
          <Text style={styles.actionText}>💬 Commenter</Text>
        </Pressable>
      </View>
    </View>
  );
}

// Liste complète (composer + posts) : utilisée dans l'écran d'une communauté
export function PostFeed({ apiUrl, token, communityId, user, openPost }) {
  const { posts, loading, error, load, addPost } = usePosts(apiUrl, token, communityId);
  return (
    <View>
      <PostComposer apiUrl={apiUrl} token={token} communityId={communityId} user={user} onPosted={addPost} />
      <PostList posts={posts} loading={loading} error={error} openPost={openPost} />
      {!loading && <Button title="Actualiser" variant="outline" onPress={load} />}
    </View>
  );
}

export function PostList({ posts, loading, error, openPost }) {
  return (
    <View>
      <Banner message={error} />
      {loading && posts.length === 0 && <ActivityIndicator color={colors.primary} style={{ marginVertical: 16 }} />}
      {!loading && posts.length === 0 && !error && (
        <Text style={styles.empty}>Aucune publication pour l'instant. Lance la discussion !</Text>
      )}
      {posts.map((p) => (
        <PostCard key={p.id} post={p} onPress={() => openPost(p.id)} />
      ))}
    </View>
  );
}

export const styles = StyleSheet.create({
  box: {
    backgroundColor: colors.card,
    borderRadius: radius,
    padding: 14,
    marginBottom: 10,
    borderWidth: 1,
    borderColor: colors.border,
  },
  authorRow: { flexDirection: 'row', alignItems: 'center', gap: 10 },
  authorName: { fontWeight: 'bold', color: colors.text, fontSize: 15 },
  meta: { color: colors.muted, fontSize: 12, marginTop: 1 },
  pill: {
    flex: 1,
    backgroundColor: colors.background,
    borderRadius: 20,
    paddingVertical: 10,
    paddingHorizontal: 14,
    borderWidth: 1,
    borderColor: colors.border,
  },
  pillText: { color: colors.muted },
  titleInput: {
    fontSize: 17,
    fontWeight: 'bold',
    color: colors.text,
    borderBottomWidth: 1,
    borderBottomColor: colors.border,
    paddingVertical: 8,
  },
  contentInput: { fontSize: 15, color: colors.text, minHeight: 100, paddingVertical: 10 },
  composerActions: { flexDirection: 'row', gap: 10 },
  title: { fontWeight: 'bold', fontSize: 16, color: colors.text, marginTop: 12 },
  content: { color: colors.text, fontSize: 15, lineHeight: 21, marginTop: 4 },
  counter: { color: colors.muted, fontSize: 13, marginTop: 10, textAlign: 'right' },
  actionsBar: { borderTopWidth: 1, borderTopColor: colors.border, marginTop: 10, paddingTop: 4, flexDirection: 'row' },
  action: { flex: 1, alignItems: 'center', paddingVertical: 8, borderRadius: 8 },
  actionPressed: { backgroundColor: colors.background },
  actionText: { color: colors.muted, fontWeight: '600' },
  empty: { color: colors.muted, textAlign: 'center', marginVertical: 24 },
});
