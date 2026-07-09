-- Run this as the application schema user when you want to remove the memory table.
--   sql VECTOR_USER/<password>@localhost:1521/FREEPDB1 @sql/teardown-langchain4j-chat-memory-store-orcl.sql

DROP TABLE IF EXISTS CHAT_MEMORY PURGE;
