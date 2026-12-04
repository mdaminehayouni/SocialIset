// Réglages : adresse de l'API (elle change avec cloudflared) et test GET /health.
import { useState } from 'react';
import { View, Text } from 'react-native';
import Screen from '../components/Screen';
import { Input, Button, Banner, TextLink } from '../components/ui';
import { api } from '../api';
import { useAuth } from '../context/AuthContext';
import { styles as loginStyles } from './LoginScreen';

export default function SettingsScreen({ navigation }) {
  const { apiUrl, setApiUrl } = useAuth();
  const [url, setUrl] = useState(apiUrl);
  const [result, setResult] = useState(null); // { type, message }
  const [loading, setLoading] = useState(false);

  async function testHealth() {
    setLoading(true);
    const res = await api.health(url);
    setLoading(false);
    setResult(
      res.ok
        ? { type: 'success', message: `Connexion réussie (code ${res.status}).` }
        : { type: 'error', message: res.error }
    );
  }

  return (
    <Screen>
      <View style={loginStyles.card}>
        <Text style={loginStyles.title}>Adresse de l'API</Text>
        <Banner type={result?.type} message={result?.message} />
        <Input
          label="URL du serveur"
          placeholder="https://xxxx.trycloudflare.com"
          keyboardType="url"
          value={url}
          onChangeText={setUrl}
        />
        <Button title="Tester la connexion" variant="outline" onPress={testHealth} loading={loading} />
        <Button title="Enregistrer" onPress={async () => {
            await setApiUrl(url.trim()); // gardée dans le stockage pour le prochain lancement
            navigation.goBack();
          }} />
      </View>
      <TextLink text="" linkText="← Retour" onPress={() => navigation.goBack()} />
    </Screen>
  );
}
