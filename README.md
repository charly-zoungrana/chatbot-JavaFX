# Chatbot Assistant

Un assistant virtuel intelligent développé en Java avec une interface graphique moderne utilisant JavaFX. Le chatbot utilise l'API Gemini pour fournir des réponses pertinentes et contextuelles.

> **Note** : Ce projet est un repository privé. La clé API est stockée directement dans le code source car l'accès est restreint aux collaborateurs autorisés.

## Fonctionnalités

- 💬 Interface de chat intuitive et moderne
- 🔄 Gestion des conversations multiples
- 📅 Historique des conversations organisé par date
- 💾 Sauvegarde automatique des conversations
- ⭐ Système de feedback pour améliorer les réponses
- 🎨 Design responsive et animations fluides
- ⌨️ Support des raccourcis clavier (Enter pour envoyer, Shift+Enter pour nouvelle ligne)

## Prérequis

- Java JDK 17 ou supérieur
- Maven
- Une clé API Gemini

## Installation

1. Clonez le repository :
```bash
git clone https://github.com/votre-username/chatbot.git
cd chatbot
```

2. Configurez votre clé API Gemini :
   - Ouvrez le fichier `src/main/java/com/support/chatbot/services/GeminiClient.java`
   - Remplacez la valeur de la constante `API_KEY` par votre clé API Gemini :
   ```java
   private static final String API_KEY = "votre-clé-api";
   ```

3. Compilez le projet :
```bash
mvn clean install
```

4. Lancez l'application :
```bash
mvn javafx:run
```

## Structure du Projet

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── support/
│   │           └── chatbot/
│   │               ├── controllers/
│   │               │   └── ChatBotController.java
│   │               ├── model/
│   │               │   └── Conversation.java
│   │               └── services/
│   │                   ├── ConversationManager.java
│   │                   └── GeminiClient.java
│   └── resources/
│       └── styles/
│           └── styles.css
```

## Utilisation

1. Lancez l'application
2. Une nouvelle conversation se crée automatiquement
3. Tapez votre message dans la zone de texte
4. Appuyez sur Enter ou cliquez sur le bouton d'envoi
5. Le chatbot répondra avec l'aide de Gemini AI
6. Vous pouvez créer de nouvelles conversations ou accéder à l'historique via le panneau latéral
