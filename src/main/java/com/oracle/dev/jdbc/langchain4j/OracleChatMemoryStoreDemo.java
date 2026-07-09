package com.oracle.dev.jdbc.langchain4j;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.store.memory.chat.oracle.OracleChatMemoryStore;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class OracleChatMemoryStoreDemo {

  private static final String TABLE_NAME = "CHAT_MEMORY";
  private static final String MEMORY_ID_COLUMN = "MEMORY_ID";
  private static final String CONTENT_COLUMN = "CONTENT";

  private static final String MEMORY_ID = "langchain4j-chat-memory-store-orcl";

  public static void main(String[] args) {
    try {
      runDemo();
    } finally {
      OracleDbUtils.shutdownForCommandLineExit();
    }
  }

  private static void runDemo() {
    try {
      DataSource dataSource = OracleDbUtils.getPooledDataSource();

      OracleChatMemoryStore chatMemoryStore = OracleChatMemoryStore.builder().dataSource(dataSource)
          .tableName(TABLE_NAME).memoryIdColumnName(MEMORY_ID_COLUMN).contentColumnName(CONTENT_COLUMN).build();

      demonstrateOracleChatMemoryStore(chatMemoryStore);

      System.out.println();
      System.out.println("App completed successfully.");
    } catch (SQLException e) {
      throw new IllegalStateException("Could not initialize the Oracle UCP data source.", e);
    }
  }

  private static void demonstrateOracleChatMemoryStore(OracleChatMemoryStore chatMemoryStore) {
    printSection("OracleChatMemoryStore with Oracle AI Database");

    chatMemoryStore.deleteMessages(MEMORY_ID);
    System.out.printf("Initial messages for memory ID '%s': %d%n", MEMORY_ID,
        chatMemoryStore.getMessages(MEMORY_ID).size());

    List<ChatMessage> initialMessages = List.of(
        SystemMessage.from("You are a concise assistant with database-backed chat memory."),
        UserMessage.from("Remember that Oracle AI Database is my chat memory store."),
        AiMessage.from("I will store that conversation state in Oracle AI Database."));

    chatMemoryStore.updateMessages(MEMORY_ID, initialMessages);
    printMessages("Messages saved with updateMessages(...)", chatMemoryStore.getMessages(MEMORY_ID));

    List<ChatMessage> updatedMessages = new ArrayList<>(chatMemoryStore.getMessages(MEMORY_ID));
    updatedMessages.add(UserMessage.from("Which LangChain4j store are you using?"));
    updatedMessages.add(AiMessage.from("I am using OracleChatMemoryStore, built with OracleChatMemoryStore.Builder."));

    chatMemoryStore.updateMessages(MEMORY_ID, updatedMessages);
    printMessages("Messages loaded after the second updateMessages(...)", chatMemoryStore.getMessages(MEMORY_ID));

    chatMemoryStore.deleteMessages(MEMORY_ID);
    System.out.printf("Messages after deleteMessages(...): %d%n", chatMemoryStore.getMessages(MEMORY_ID).size());
  }

  private static void printSection(String title) {
    System.out.println();
    System.out.println("== " + title + " ==");
  }

  private static void printMessages(String label, List<ChatMessage> messages) {
    System.out.printf("%s (%d messages)%n", label, messages.size());
    for (int i = 0; i < messages.size(); i++) {
      System.out.printf("  %d. %s%n", i + 1, describe(messages.get(i)));
    }
  }

  private static String describe(ChatMessage message) {
    return switch (message) {
    case SystemMessage systemMessage -> "SYSTEM: " + systemMessage.text();
    case UserMessage userMessage -> "USER: " + userMessage.singleText();
    case AiMessage aiMessage -> "AI: " + aiMessage.text();
    default -> message.type() + ": " + message;
    };
  }
}
