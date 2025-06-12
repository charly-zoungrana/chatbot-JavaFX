package com.support.chatbot.controllers;

import com.support.chatbot.model.Conversation;
import com.support.chatbot.services.ConversationManager;
import com.support.chatbot.services.GeminiClient;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.input.MouseButton;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.scene.text.TextAlignment;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.layout.Region;
import javafx.util.Duration;
import javafx.application.Platform;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;

public class ChatBotController implements Initializable {

    @FXML private VBox chatContainer;
    @FXML private ScrollPane scrollPane;
    @FXML private TextArea messageInput;
    @FXML private Button sendButton;
    @FXML private VBox feedbackContainer;
    @FXML private VBox historyContainer;

    private GeminiClient geminiClient;
    private ConversationManager conversationManager;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private HBox loadingIndicator;
    private Timeline loadingAnimation;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // ScrollPane configuration
        scrollPane.vvalueProperty().bind(chatContainer.heightProperty());

        // Send button action
        sendButton.setOnAction(e -> sendMessage());

        // Feedback container initially hidden
        feedbackContainer.setVisible(false);

        // TextArea configuration
        messageInput.setWrapText(true);
        messageInput.setPrefRowCount(3);
        messageInput.setMaxHeight(120);

        // Create loading indicator
        createLoadingIndicator();

        // Initialize services
        geminiClient = new GeminiClient();
        conversationManager = new ConversationManager();

        // Load conversation history
        updateHistoryView();

        // Create a new conversation if none is selected
        if (conversationManager.getCurrentConversation() == null) {
            createNewConversation();
        }

        // Add welcome message
        displayMessage("Bonjour ! Je suis votre assistant virtuel. Comment puis-je vous aider aujourd'hui ?", false);
    }

    private void createLoadingIndicator() {
        loadingIndicator = new HBox();
        loadingIndicator.getStyleClass().add("loading-indicator");
        loadingIndicator.setVisible(false);

        HBox dots = new HBox();
        dots.getStyleClass().add("loading-dots");

        for (int i = 0; i < 3; i++) {
            Region dot = new Region();
            dot.getStyleClass().add("loading-dot");
            dots.getChildren().add(dot);
        }

        loadingIndicator.getChildren().add(dots);

        // Dots animation
        loadingAnimation = new Timeline(
                new KeyFrame(Duration.ZERO, e -> {
                    for (int i = 0; i < dots.getChildren().size(); i++) {
                        Region dot = (Region) dots.getChildren().get(i);
                        dot.setOpacity(0.3);
                    }
                }),
                new KeyFrame(Duration.millis(200), e -> {
                    Region dot = (Region) dots.getChildren().get(0);
                    dot.setOpacity(1.0);
                }),
                new KeyFrame(Duration.millis(400), e -> {
                    Region dot = (Region) dots.getChildren().get(1);
                    dot.setOpacity(1.0);
                }),
                new KeyFrame(Duration.millis(600), e -> {
                    Region dot = (Region) dots.getChildren().get(2);
                    dot.setOpacity(1.0);
                })
        );
        loadingAnimation.setCycleCount(Timeline.INDEFINITE);
    }

    private void showLoadingIndicator() {
        chatContainer.getChildren().add(loadingIndicator);
        loadingIndicator.setVisible(true);
        loadingAnimation.play();
    }

    private void hideLoadingIndicator() {
        loadingIndicator.setVisible(false);
        loadingAnimation.stop();
        chatContainer.getChildren().remove(loadingIndicator);
    }

    @FXML
    public void handleKeyPress(javafx.scene.input.KeyEvent event) {
        if (event.isShiftDown() && event.getCode() == javafx.scene.input.KeyCode.ENTER) {
            // Allow new line with Shift+Enter
            return;
        }
        if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
            event.consume(); // Prevent default new line
            sendMessage();
        }
    }

    @FXML
    public void startNewConversation() {
        conversationManager.startNewConversation();
        chatContainer.getChildren().clear();
        updateHistoryView();
        // Add welcome message to the new conversation
        displayMessage("Bonjour ! Je suis votre assistant virtuel. Comment puis-je vous aider aujourd'hui ?", false);
    }

    private void updateHistoryView() {
        historyContainer.getChildren().clear();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime yesterday = now.minusDays(1);

        // Today
        addHistorySection("Aujourd'hui", conversationManager.getConversationsByDate(now));

        // Yesterday
        addHistorySection("Hier", conversationManager.getConversationsByDate(yesterday));

        // Older
        List<Conversation> olderConversations = conversationManager.getConversations().stream()
                .filter(c -> c.getDate().isBefore(yesterday.toLocalDate().atStartOfDay())) // Compare only dates
                .toList();
        if (!olderConversations.isEmpty()) {
            addHistorySection("Plus ancien", olderConversations);
        }
    }

    private void addHistorySection(String title, List<Conversation> conversations) {
        if (conversations.isEmpty()) return;

        Label sectionTitle = new Label(title);
        sectionTitle.getStyleClass().add("history-label");
        historyContainer.getChildren().add(sectionTitle);

        for (Conversation conv : conversations) {
            VBox historyItem = new VBox(5);
            historyItem.getStyleClass().add("history-item");
            historyItem.setPadding(new Insets(12));

            // Conversation title (first message or "Nouvelle conversation")
            String conversationTitle = conv.getMessages().isEmpty() ?
                    "Nouvelle conversation" :
                    // Process the title to remove Markdown (if GeminiClient doesn't do it)
                    conv.getMessages().get(0).getContent(); // GeminiClient now cleans, so no need for cleanMarkdown here
            if (conversationTitle.length() > 50) {
                conversationTitle = conversationTitle.substring(0, 47) + "...";
            }

            Label titleLabel = new Label(conversationTitle);
            titleLabel.getStyleClass().add("conversation-title");

            Label timeLabel = new Label(conv.getDate().format(DATE_FORMATTER));
            timeLabel.getStyleClass().add("conversation-date");

            historyItem.getChildren().addAll(titleLabel, timeLabel);

            // Context menu for delete option
            ContextMenu contextMenu = new ContextMenu();
            MenuItem deleteItem = new MenuItem("Supprimer");
            deleteItem.setOnAction(e -> deleteConversation(conv));
            contextMenu.getItems().add(deleteItem);

            historyItem.setOnContextMenuRequested(e -> {
                contextMenu.show(historyItem, e.getScreenX(), e.getScreenY());
            });

            historyItem.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY) {
                    loadConversation(conv);
                }
            });

            // Highlight current conversation
            Conversation currentConv = conversationManager.getCurrentConversation();
            if (currentConv != null && conv.getId().equals(currentConv.getId())) {
                historyItem.getStyleClass().add("selected");
            }

            historyContainer.getChildren().add(historyItem);
        }
    }

    private void loadConversation(Conversation conversation) {
        conversationManager.loadConversation(conversation.getId());
        chatContainer.getChildren().clear();

        Platform.runLater(()->{
            // Display existing messages without re-saving
            for (Conversation.Message message : conversation.getMessages()) {
                displayMessage(message.getContent(), message.isUser());
            }
        });

        updateHistoryView();
    }

    @FXML
    private void sendMessage() {
        String message = messageInput.getText().trim();

        if (!message.isEmpty()) {
            // Add the message to the conversation manager (which saves it) and display it
            addMessage(message, true);
            // Show loading indicator after user message
            showLoadingIndicator();
            // Send to Gemini
            sendToGemini(message);
            messageInput.clear();
        }
    }

    private void sendToGemini(String userMsg) {
        CompletableFuture.runAsync(() -> {
            try {
                String response = geminiClient.askGemini(userMsg);
                if (response != null && !response.trim().isEmpty()) {
                    Platform.runLater(() -> {
                        hideLoadingIndicator();
                        // Add the Gemini response to the conversation manager (which saves it) and display it
                        addMessage(response, false);
                        showFeedbackButtons();
                    });
                } else {
                    throw new IOException("Réponse vide de Gemini");
                }
            } catch (IOException e) {
                Platform.runLater(() -> {
                    hideLoadingIndicator();
                    String errorMessage = "Je suis désolé, je rencontre des difficultés techniques. " +
                            "Veuillez réessayer dans quelques instants.";
                    // Add the error message to the conversation manager (which saves it) and display it
                    addMessage(errorMessage, false);
                    System.err.println("Erreur Gemini: " + e.getMessage());
                });
            }
        });
    }

    /**
     * Adds a message to the current conversation (data model) and displays it in the UI.
     * This method handles saving the conversation after adding the message.
     * @param text The content of the message.
     * @param isUser True if the message is from the user, false if from the bot.
     */
    private void addMessage(String text, boolean isUser) {
        // Add the message to the conversation manager, which includes saving
        // GeminiClient now cleans Markdown, so 'text' here is already cleaned for display.
        // For storage, we save the text as is.
        conversationManager.addMessage(text, isUser);

        // Now, display the message in the UI
        Platform.runLater(() -> {
            displayMessage(text, isUser);
        });
    }

    /**
     * Displays a message in the chat UI without affecting the data model or saving.
     * This is used for loading existing messages or displaying temporary messages.
     * @param text The content of the message.
     * @param isUser True if the message is from the user, false if from the bot.
     */
    private void displayMessage(String text, boolean isUser) {
        HBox messageBox = new HBox();
        messageBox.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        messageBox.setMaxWidth(Double.MAX_VALUE);
        messageBox.setPadding(new Insets(5, 10, 5, 10));

        VBox contentBox = new VBox(5);
        contentBox.setMaxWidth(600);
        contentBox.getStyleClass().add(isUser ? "user-message" : "bot-message");

        // Create text container with rounded background
        TextFlow textFlow = new TextFlow();
        textFlow.setMaxWidth(600);
        textFlow.setTextAlignment(isUser ? TextAlignment.RIGHT : TextAlignment.LEFT);
        textFlow.setPadding(new Insets(10, 15, 10, 15));
        textFlow.getStyleClass().add("message-bubble");

        // Add styled text
        Text messageText = new Text(text);
        messageText.getStyleClass().add("message-text");
        textFlow.getChildren().add(messageText);

        // Add timestamp
        Label timestamp = new Label(LocalDateTime.now().format(DATE_FORMATTER));
        timestamp.getStyleClass().add("message-timestamp");
        timestamp.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        contentBox.getChildren().addAll(textFlow, timestamp);
        messageBox.getChildren().add(contentBox);

        // Add spacing between messages
        if (!chatContainer.getChildren().isEmpty()) {
            Region spacing = new Region();
            spacing.setPrefHeight(10);
            chatContainer.getChildren().add(spacing);
        }

        chatContainer.getChildren().add(messageBox);
    }

    // The cleanMarkdown method is no longer needed in ChatBotController
    // as GeminiClient now handles it.

    private void showFeedbackButtons() {
        feedbackContainer.setVisible(true);
        feedbackContainer.getChildren().clear();
        Label q = new Label("Cette réponse vous a-t-elle été utile ?");
        Button yes = new Button("Oui");
        yes.setOnAction(e -> {
            feedbackContainer.setVisible(false);
            displayMessage("Merci pour votre retour !", false);
        });
        Button no = new Button("Non");
        no.setOnAction(e -> {
            feedbackContainer.setVisible(false);
            displayMessage("D'accord, je vais m'améliorer.", false);
        });
        HBox btns = new HBox(10, yes, no);
        btns.setAlignment(Pos.CENTER_RIGHT);
        feedbackContainer.getChildren().addAll(q, btns);
    }

    private void deleteConversation(Conversation conversation) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer la conversation");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer cette conversation ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            conversationManager.deleteConversation(conversation.getId());
            updateHistoryView();

            // If the deleted conversation was the current one, start a new one
            if (conversationManager.getCurrentConversation() == null) {
                startNewConversation();
            }
        }
    }

    private void createNewConversation() {
        Conversation newConversation = new Conversation();
        conversationManager.setCurrentConversation(newConversation);
        conversationManager.saveConversation(newConversation); // Save the new empty conversation
        updateHistoryView();
    }
}