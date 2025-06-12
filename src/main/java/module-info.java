module com.support.chatbot {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.materialdesign2;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires okhttp3;
    requires org.json;
    requires edu.stanford.nlp.corenlp;
    requires org.apache.commons.text;   // Add this
    opens com.support.chatbot to javafx.fxml;
    exports com.support.chatbot;
    exports com.support.chatbot.controllers;
    opens com.support.chatbot.controllers to javafx.fxml;
    exports com.support.chatbot.services;
    opens com.support.chatbot.services to javafx.fxml;
    exports com.support.chatbot.model;
    opens com.support.chatbot.model to javafx.fxml;
}