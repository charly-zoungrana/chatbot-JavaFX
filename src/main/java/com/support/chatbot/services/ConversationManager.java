package com.support.chatbot.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.support.chatbot.model.Conversation;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ConversationManager {
    private static final String CONVERSATIONS_FILE = "conversations.json";
    private List<Conversation> conversations;
    private Conversation currentConversation;
    private final ObjectMapper mapper;

    public ConversationManager() {
        this.conversations = new ArrayList<>();
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule()); // Pour gérer LocalDateTime
        this.mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false); // Ignorer les champs inconnus
        try {
            loadConversations();
            // Ne créer une nouvelle conversation que si aucune n'existe
            if (conversations.isEmpty()) {
                startNewConversation();
            } else {
                // Utiliser la conversation la plus récente comme conversation courante
                currentConversation = conversations.get(conversations.size() - 1);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadConversations() throws IOException {
        File file = new File(CONVERSATIONS_FILE);
        if (file.exists() && file.length() > 0) {
            conversations = mapper.readValue(file, new TypeReference<List<Conversation>>() {});
        } else {
            conversations = new ArrayList<>();
        }
    }

    public void saveConversations() {
        try {
            saveConversationsToFile();
        } catch (IOException e) {
            System.err.println("Error saving conversations: " + e.getMessage());
        }
    }

    public void startNewConversation() {
        currentConversation = new Conversation();
        conversations.add(currentConversation);
        saveConversations();
    }

    public void addMessage(String content, boolean isUser) {
        if (currentConversation != null) {
            currentConversation.addMessage(content, isUser);
            saveConversations();
        }
    }

    public List<Conversation> getConversations() {
        return conversations;
    }

    public Conversation getCurrentConversation() {
        return currentConversation;
    }

    public void loadConversation(String conversationId) {
        currentConversation = conversations.stream()
                .filter(c -> c.getId().equals(conversationId))
                .findFirst()
                .orElse(null);
    }

    public List<Conversation> getConversationsByDate(LocalDateTime date) {
        return conversations.stream()
                .filter(c -> c.getDate().toLocalDate().equals(date.toLocalDate()))
                .collect(Collectors.toList());
    }

    public void deleteConversation(String conversationId) {
        conversations.removeIf(c -> c.getId().equals(conversationId));
        saveConversations();
    }

    public void setCurrentConversation(Conversation conversation) {
        this.currentConversation = conversation;
    }

    public void saveConversation(Conversation conversation) {
        if (conversation == null) return;

        // Mettre à jour la conversation dans la liste
        for (int i = 0; i < conversations.size(); i++) {
            if (conversations.get(i).getId().equals(conversation.getId())) {
                conversations.set(i, conversation);
                break;
            }
        }

        // Sauvegarder dans le fichier JSON
        try {
            saveConversationsToFile();
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde de la conversation: " + e.getMessage());
        }
    }

    private void saveConversationsToFile() throws IOException {
        mapper.writeValue(new File(CONVERSATIONS_FILE), conversations);
    }
}