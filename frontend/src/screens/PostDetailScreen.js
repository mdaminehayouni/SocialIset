// Détail d'une publication avec ses commentaires.
// Routes : GET /posts/{id}, DELETE /posts/{id}, GET et POST /posts/{id}/comments, DELETE /comments/{id}
import { useEffect, useState } from 'react';
import { View, Text, Pressable, ActivityIndicator, StyleSheet } from 'react-native';
import Screen from '../components/Screen';
import { Input, Button, Banner, TextLink } from '../components/ui';
import { AuthorHeader } from '../components/posts';
import { api } from '../api';
import { colors } from '../theme';
import { useAuth } from '../context/AuthContext';
import { styles as loginStyles } from './LoginScreen';

export default function PostDetailScreen({ navigation, route }) {
  const { apiUrl, token } = useAuth();
  const { postId } = route.params;
  const goBack = () => navigation.goBack();
  const [post, setPost] = useState(null);
  const [comments, setComments] = useState([]);
  const [newComment, setNewComment] = useState('');
  const [loading, setLoading] = useState(true);
  const [sending, setSending] = useState(false);
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [message, setMessage] = useState(null); // { type, text }

  async function load() {
    setLoading(true);
    const [p, c] = await Promise.all([api.getPost(apiUrl, token, postId), api.listComments(apiUrl, token, postId)]);
    setLoading(false);
    if (p.ok) setPost(p.data);
    else setMessage({ type: 'error', text: p.error });
    if (c.ok) setComments(c.data ?? []);
  }

  useEffect(() => {
    load();
  }, []);

  async function sendComment() {
    if (!newComment.trim()) return;
    setSending(true);
    setMessage(null);
    const res = await api.createComment(apiUrl, token, postId, newComment.trim());
    setSending(false);
    if (res.ok) {
      setComments((list) => [...list, res.data]); // le nouveau commentaire en bas
      setNewComment('');
    } else {
      setMessage({ type: 'error', text: res.error });
    }
  }

  async function removeComment(comment) {
    const res = await api.deleteComment(apiUrl, token, comment.id);
    if (res.ok) setComments((list) => list.filter((c) => c.id !== comment.id));
    else setMessage({ type: 'error', text: res.error });
  }

  async function removePost() {
    if (!confirmDelete) {
      setConfirmDelete(true); // premier appui : on demande confirmation
      return;
    }
    const res = await api.deletePost(apiUrl, token, postId);
    if (res.ok) goBack();
    else setMessage({ type: 'error', text: res.error });
  }

  if (loading && !post) {
    return (
      <Screen>
        <ActivityIndicator color={colors.primary} />
      </Screen>
    );
  }

  return (
    <Screen centered={false}>
      <View style={loginStyles.card}>
        <Banner type={message?.type} message={message?.text} />
        {post && (
          <>
            <AuthorHeader author={post.author} date={post.createdAt} />
            <Text style={styles.title}>{post.title}</Text>
            <Text style={styles.content}>{post.content}</Text>
            {post.canDelete && (
              <Pressable onPress={removePost} hitSlop={8}>
                <Text style={styles.delete}>
                  {confirmDelete ? 'Appuie encore pour confirmer la suppression' : 'Supprimer la publication'}
                </Text>
              </Pressable>
            )}

            <Text style={styles.section}>Commentaires ({comments.length})</Text>
            {comments.length === 0 && <Text style={styles.empty}>Sois le premier à commenter.</Text>}
            {comments.map((c) => (
              <View key={c.id} style={styles.comment}>
                <AuthorHeader
                  author={c.author}
                  date={c.createdAt}
                  size={32}
                  right={
                    c.canDelete && (
                      <Pressable onPress={() => removeComment(c)} hitSlop={8}>
                        <Text style={styles.deleteSmall}>Supprimer</Text>
                      </Pressable>
                    )
                  }
                />
                <View style={styles.bubble}>
                  <Text style={styles.commentText}>{c.content}</Text>
                </View>
              </View>
            ))}

            <Input
              label="Ton commentaire"
              autoCapitalize="sentences"
              multiline
              value={newComment}
              onChangeText={setNewComment}
              maxLength={2000}
            />
            <Button title="Commenter" onPress={sendComment} loading={sending} disabled={!newComment.trim()} />
          </>
        )}
      </View>
      <TextLink text="" linkText="← Retour" onPress={goBack} />
    </Screen>
  );
}

const styles = StyleSheet.create({
  title: { fontWeight: 'bold', fontSize: 18, color: colors.text, marginTop: 14 },
  content: { color: colors.text, fontSize: 15, marginTop: 6, lineHeight: 22 },
  delete: { color: colors.danger, fontWeight: '600', marginTop: 12 },
  section: { fontWeight: 'bold', fontSize: 16, color: colors.text, marginTop: 20, marginBottom: 8 },
  empty: { color: colors.muted, marginBottom: 12 },
  comment: { borderTopWidth: 1, borderTopColor: colors.border, paddingVertical: 10 },
  bubble: { backgroundColor: colors.background, borderRadius: 12, padding: 10, marginTop: 6, marginLeft: 42 },
  commentText: { color: colors.text },
  deleteSmall: { color: colors.danger, fontSize: 12, fontWeight: '600' },
});
