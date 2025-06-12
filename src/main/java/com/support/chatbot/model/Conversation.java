package com.support.chatbot.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Conversation {
    private String id;
    private LocalDateTime date;
    private List<Message> messages;

    public Conversation() {
        this.id = java.util.UUID.randomUUID().toString();
        this.date = LocalDateTime.now();
        this.messages = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public void addMessage(String content, boolean isUser) {
        messages.add(new Message(content, isUser));
    }

    public static class Message {
        private String content;
        private boolean isUser;
        private LocalDateTime timestamp;

        public Message() {
            this.timestamp = LocalDateTime.now();
        }

        public Message(String content, boolean isUser) {
            this.content = content;
            this.isUser = isUser;
            this.timestamp = LocalDateTime.now();
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public boolean isUser() {
            return isUser;
        }

        public void setUser(boolean user) {
            isUser = user;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
    }
} 