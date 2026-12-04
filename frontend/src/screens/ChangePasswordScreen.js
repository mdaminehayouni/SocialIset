// Changement de mot de passe : PUT /api/v1/users/me/password
// Le serveur vérifie le mot de passe actuel avant d'enregistrer le nouveau.
import { useState } from 'react';
import { View, Text } from 'react-native';
import Screen from '../components/Screen';
import { Input, Button, Banner, TextLink } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { styles as loginStyles } from './LoginScreen';

export default function ChangePasswordScreen({ navigation }) {
  const { changePassword } = useAuth();
  const [form, setForm] = useState({ current: '', next: '', confirm: '' });
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState(null); // { type, text }
  const [loading, setLoading] = useState(false);

  const set = (field) => (value) => setForm((f) => ({ ...f, [field]: value }));

  // Mêmes règles que le backend (8 caractères minimum, différent de l'actuel)
  function validate() {
    const e = {};
    if (!form.current) e.current = 'Le mot de passe actuel est obligatoire.';
    if (form.next.length < 8) e.next = 'Au moins 8 caractères.';
    else if (form.next === form.current) e.next = "Doit être différent de l'actuel.";
    if (form.confirm !== form.next) e.confirm = 'Les mots de passe ne correspondent pas.';
    setErrors(e);
    return Object.keys(e).length === 0;
  }

  async function handleSubmit() {
    setMessage(null);
    if (!validate()) return;
    setLoading(true);
    const res = await changePassword(form.current, form.next);
    setLoading(false);
    if (res.ok) {
      setForm({ current: '', next: '', confirm: '' });
      setMessage({ type: 'success', text: 'Mot de passe modifié.' });
    } else {
      setMessage({ type: 'error', text: res.error });
    }
  }

  return (
    <Screen>
      <View style={loginStyles.card}>
        <Text style={loginStyles.title}>Changer le mot de passe</Text>
        <Banner type={message?.type} message={message?.text} />
        <Input label="Mot de passe actuel" secure value={form.current} onChangeText={set('current')} error={errors.current} />
        <Input label="Nouveau mot de passe" placeholder="8 caractères minimum" secure value={form.next} onChangeText={set('next')} error={errors.next} />
        <Input
          label="Confirmer le nouveau mot de passe"
          secure
          value={form.confirm}
          onChangeText={set('confirm')}
          error={errors.confirm}
          onSubmitEditing={handleSubmit}
        />
        <Button title="Enregistrer" onPress={handleSubmit} loading={loading} />
      </View>
      <TextLink text="" linkText="← Retour" onPress={() => navigation.goBack()} />
    </Screen>
  );
}
