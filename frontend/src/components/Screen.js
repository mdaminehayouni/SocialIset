// Mise en page commune : fond, défilement, et le clavier ne cache pas les champs.
import { KeyboardAvoidingView, ScrollView, Platform, StyleSheet } from 'react-native';
import { colors } from '../theme';

export default function Screen({ children, centered = true }) {
  return (
    <KeyboardAvoidingView
      style={{ flex: 1, backgroundColor: colors.background }}
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
    >
      <ScrollView
        contentContainerStyle={[styles.content, centered && { justifyContent: 'center' }]}
        keyboardShouldPersistTaps="handled"
      >
        {children}
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  content: { flexGrow: 1, padding: 24, paddingTop: 64 },
});
