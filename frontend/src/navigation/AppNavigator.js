// Navigation de l'application avec React Navigation.
//  - Pas connecté : une pile (stack) Connexion → Inscription / Réglages
//  - Connecté     : 3 onglets en bas (Tab Navigation), chacun avec sa propre pile d'écrans
// Le choix entre les deux dépend de "status" dans AuthContext : se connecter ou se
// déconnecter change automatiquement les écrans affichés.
import { View, Image, ActivityIndicator } from 'react-native';
import { NavigationContainer, DefaultTheme } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { useAuth } from '../context/AuthContext';
import { colors } from '../theme';

import LoginScreen from '../screens/LoginScreen';
import RegisterScreen from '../screens/RegisterScreen';
import SettingsScreen from '../screens/SettingsScreen';
import FeedScreen from '../screens/FeedScreen';
import PostDetailScreen from '../screens/PostDetailScreen';
import CommunitiesScreen from '../screens/CommunitiesScreen';
import CreateCommunityScreen from '../screens/CreateCommunityScreen';
import CommunityDetailScreen from '../screens/CommunityDetailScreen';
import HomeScreen from '../screens/HomeScreen';
import ChangePasswordScreen from '../screens/ChangePasswordScreen';
import AdminRequestsScreen from '../screens/AdminRequestsScreen';

const Stack = createNativeStackNavigator();
const Tab = createBottomTabNavigator();

// Les écrans dessinent leur propre en-tête : on masque celui de React Navigation
const noHeader = { headerShown: false, contentStyle: { backgroundColor: colors.background } };

const theme = {
  ...DefaultTheme,
  colors: { ...DefaultTheme.colors, primary: colors.primary, background: colors.background, card: colors.card, border: colors.border },
};

// Icônes PNG noires recolorées par tintColor (bleu actif, gris sinon)
const ICONS = {
  FeedTab: require('../../assets/icons/home.png'),
  CommunitiesTab: require('../../assets/icons/group.png'),
  ProfileTab: require('../../assets/icons/person.png'),
};

function AuthStack() {
  return (
    <Stack.Navigator screenOptions={noHeader}>
      <Stack.Screen name="Login" component={LoginScreen} />
      <Stack.Screen name="Register" component={RegisterScreen} />
      <Stack.Screen name="Settings" component={SettingsScreen} />
    </Stack.Navigator>
  );
}

function FeedStack() {
  return (
    <Stack.Navigator screenOptions={noHeader}>
      <Stack.Screen name="Feed" component={FeedScreen} />
      <Stack.Screen name="Post" component={PostDetailScreen} />
    </Stack.Navigator>
  );
}

function CommunitiesStack() {
  return (
    <Stack.Navigator screenOptions={noHeader}>
      <Stack.Screen name="Communities" component={CommunitiesScreen} />
      <Stack.Screen name="CreateCommunity" component={CreateCommunityScreen} />
      <Stack.Screen name="Community" component={CommunityDetailScreen} />
      <Stack.Screen name="Post" component={PostDetailScreen} />
    </Stack.Navigator>
  );
}

function ProfileStack() {
  const { isAdmin } = useAuth();
  return (
    <Stack.Navigator screenOptions={noHeader}>
      <Stack.Screen name="Profile" component={HomeScreen} />
      <Stack.Screen name="ChangePassword" component={ChangePasswordScreen} />
      {/* Gestion des rôles : l'écran admin n'existe que pour un administrateur */}
      {isAdmin && <Stack.Screen name="AdminRequests" component={AdminRequestsScreen} />}
    </Stack.Navigator>
  );
}

function MainTabs() {
  return (
    <Tab.Navigator
      screenOptions={({ route }) => ({
        headerShown: false,
        tabBarActiveTintColor: colors.primary,
        tabBarInactiveTintColor: colors.muted,
        tabBarStyle: { backgroundColor: colors.card, borderTopColor: colors.border },
        tabBarLabelStyle: { fontSize: 12 },
        tabBarIcon: ({ color, size }) => (
          <Image source={ICONS[route.name]} style={{ width: size, height: size, tintColor: color }} />
        ),
      })}
    >
      <Tab.Screen name="FeedTab" component={FeedStack} options={{ title: 'Accueil' }} />
      <Tab.Screen name="CommunitiesTab" component={CommunitiesStack} options={{ title: 'Communautés' }} />
      <Tab.Screen name="ProfileTab" component={ProfileStack} options={{ title: 'Profil' }} />
    </Tab.Navigator>
  );
}

export default function AppNavigator() {
  const { status } = useAuth();

  // Pendant la lecture de la session sauvegardée
  if (status === 'loading') {
    return (
      <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center', backgroundColor: colors.background }}>
        <ActivityIndicator size="large" color={colors.primary} />
      </View>
    );
  }

  return (
    <NavigationContainer theme={theme}>
      {status === 'signedIn' ? <MainTabs /> : <AuthStack />}
    </NavigationContainer>
  );
}
