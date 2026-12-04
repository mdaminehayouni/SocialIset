// Point d'entrée de l'app SocialISET.
//  - AuthProvider : l'état global (utilisateur, token, adresse de l'API) partagé via Context
//  - AppNavigator : la navigation (React Navigation) avec les onglets en bas
import { StatusBar } from 'expo-status-bar';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { AuthProvider } from './src/context/AuthContext';
import AppNavigator from './src/navigation/AppNavigator';

export default function App() {
  return (
    <SafeAreaProvider>
      <AuthProvider>
        <AppNavigator />
        <StatusBar style="dark" />
      </AuthProvider>
    </SafeAreaProvider>
  );
}
