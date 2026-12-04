// Petits composants réutilisés par tous les écrans.
import { useState } from 'react';
import { View, Text, TextInput, Pressable, ActivityIndicator, StyleSheet } from 'react-native';
import { colors, radius } from '../theme';

// Logo texte de l'application
export function Logo({ subtitle }) {
  return (
    <View style={styles.logoBox}>
      <View style={styles.logoBadge}>
        <Text style={styles.logoBadgeText}>S</Text>
      </View>
      <Text style={styles.logoText}>
        Social<Text style={{ color: colors.primary }}>ISET</Text>
      </Text>
      {subtitle ? <Text style={styles.subtitle}>{subtitle}</Text> : null}
    </View>
  );
}

// Champ de saisie avec libellé, message d'erreur, et bouton "Afficher" pour les mots de passe
export function Input({ label, error, secure, ...props }) {
  const [hidden, setHidden] = useState(true);
  return (
    <View style={styles.field}>
      <Text style={styles.label}>{label}</Text>
      <View style={[styles.inputRow, error && styles.inputRowError]}>
        <TextInput
          style={styles.input}
          placeholderTextColor="#9aa1b1"
          autoCapitalize="none"
          secureTextEntry={secure && hidden}
          {...props}
        />
        {secure && (
          <Pressable onPress={() => setHidden(!hidden)} hitSlop={10}>
            <Text style={styles.toggle}>{hidden ? 'Afficher' : 'Masquer'}</Text>
          </Pressable>
        )}
      </View>
      {error ? <Text style={styles.fieldError}>{error}</Text> : null}
    </View>
  );
}

// Bouton principal (plein) ou secondaire (contour)
export function Button({ title, onPress, loading, variant = 'primary', disabled }) {
  const outline = variant === 'outline';
  return (
    <Pressable
      onPress={onPress}
      disabled={loading || disabled}
      style={({ pressed }) => [
        styles.button,
        outline && styles.buttonOutline,
        (pressed || loading || disabled) && { opacity: 0.7 },
      ]}
    >
      {loading ? (
        <ActivityIndicator color={outline ? colors.primary : '#fff'} />
      ) : (
        <Text style={[styles.buttonText, outline && { color: colors.primary }]}>{title}</Text>
      )}
    </Pressable>
  );
}

// Bandeau de message (erreur en rouge, succès en vert)
export function Banner({ type = 'error', message }) {
  if (!message) return null;
  const success = type === 'success';
  return (
    <View style={[styles.banner, { backgroundColor: success ? colors.successBg : colors.dangerBg }]}>
      <Text style={{ color: success ? colors.success : colors.danger }}>{message}</Text>
    </View>
  );
}

// Lien texte, par exemple "Pas encore de compte ? S'inscrire"
export function TextLink({ text, linkText, onPress }) {
  return (
    <Pressable onPress={onPress} style={styles.linkRow}>
      <Text style={styles.muted}>
        {text} <Text style={styles.link}>{linkText}</Text>
      </Text>
    </Pressable>
  );
}

export const styles = StyleSheet.create({
  logoBox: { alignItems: 'center', marginBottom: 24 },
  logoBadge: {
    width: 64,
    height: 64,
    borderRadius: 18,
    backgroundColor: colors.primary,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 12,
  },
  logoBadgeText: { color: '#fff', fontSize: 34, fontWeight: 'bold' },
  logoText: { fontSize: 30, fontWeight: 'bold', color: colors.text },
  subtitle: { color: colors.muted, marginTop: 6, textAlign: 'center' },
  field: { marginBottom: 14 },
  label: { fontWeight: '600', color: colors.text, marginBottom: 6 },
  inputRow: {
    flexDirection: 'row',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: radius,
    backgroundColor: '#fff',
    paddingHorizontal: 12,
  },
  inputRowError: { borderColor: colors.danger },
  input: { flex: 1, paddingVertical: 12, fontSize: 16, color: colors.text },
  toggle: { color: colors.primary, fontWeight: '600' },
  fieldError: { color: colors.danger, marginTop: 4, fontSize: 13 },
  button: {
    backgroundColor: colors.primary,
    borderRadius: radius,
    paddingVertical: 14,
    alignItems: 'center',
    marginTop: 6,
  },
  buttonOutline: { backgroundColor: 'transparent', borderWidth: 1.5, borderColor: colors.primary },
  buttonText: { color: '#fff', fontWeight: 'bold', fontSize: 16 },
  banner: { borderRadius: radius, padding: 12, marginBottom: 14 },
  linkRow: { alignItems: 'center', marginTop: 18 },
  muted: { color: colors.muted },
  link: { color: colors.primary, fontWeight: 'bold' },
});
