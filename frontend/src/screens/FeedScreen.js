// Onglet "Accueil" : le fil d'actualité public (GET /posts, POST /posts).
// Ce sont les publications qui n'appartiennent à aucune communauté.
// Tirer la liste vers le bas la recharge ("pull to refresh").
import { useEffect, useRef } from 'react';
import { View, Text, ScrollView, RefreshControl, KeyboardAvoidingView, Platform, StyleSheet } from 'react-native';
import { PostComposer, PostList, usePosts } from '../components/posts';
import { colors } from '../theme';
import { useAuth } from '../context/AuthContext';

export default function FeedScreen({ navigation }) {
  const { apiUrl, token, user } = useAuth();
  const { posts, loading, error, load, addPost } = usePosts(apiUrl, token, null);
  const openPost = (id) => navigation.navigate('Post', { postId: id });

  // L'onglet reste monté : on recharge quand on y revient (ex. après suppression d'un post)
  const firstFocus = useRef(true);
  useEffect(
    () =>
      navigation.addListener('focus', () => {
        if (firstFocus.current) firstFocus.current = false;
        else load();
      }),
    [navigation]
  );

  return (
    <KeyboardAvoidingView style={styles.page} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      {/* Barre du haut avec le nom de l'app */}
      <View style={styles.header}>
        <Text style={styles.logo}>
          Social<Text style={{ color: colors.primary }}>ISET</Text>
        </Text>
      </View>

      <ScrollView
        contentContainerStyle={styles.content}
        keyboardShouldPersistTaps="handled"
        refreshControl={<RefreshControl refreshing={loading && posts.length > 0} onRefresh={load} colors={[colors.primary]} />}
      >
        <PostComposer apiUrl={apiUrl} token={token} communityId={null} user={user} onPosted={addPost} />
        <PostList posts={posts} loading={loading} error={error} openPost={openPost} />
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  page: { flex: 1, backgroundColor: '#e9ecf3' }, // fond gris entre les cartes
  header: {
    backgroundColor: colors.card,
    paddingTop: 48,
    paddingBottom: 12,
    paddingHorizontal: 16,
    borderBottomWidth: 1,
    borderBottomColor: colors.border,
  },
  logo: { fontSize: 24, fontWeight: 'bold', color: colors.text },
  content: { padding: 10, paddingBottom: 24 },
});
