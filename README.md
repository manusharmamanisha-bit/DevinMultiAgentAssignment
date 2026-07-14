# Loan Eligibility Assistant

AI-powered Loan Eligibility Assistant built with **Spring Boot** and **LangChain4j**.

## Features

- **Policy Q&A (RAG)**: Ask questions about personal loans, home loans, credit scores, and required documents.
- **Loan Eligibility Checker**: Check eligibility based on bank rules (age, salary, credit score, loan amount).
- **Personalized Recommendations**: Get actionable recommendations when not eligible.
- **LangChain4j Agent**: Conversational assistant with tools and retrieval augmentor.
- **Conversation Memory**: Remembers context within a session.

## Tech Stack

- Java 21
- Spring Boot 3.3.0
- LangChain4j 0.35.0
- Anthropic Claude (configurable)
- In-memory vector store with AllMiniLmL6V2 embeddings

## Configuration

Set your Anthropic API key as an environment variable before running:

```powershell
$env:ANTHROPIC_API_KEY = "your-anthropic-api-key"
```

Or update `src/main/resources/application.properties`:

```properties
langchain4j.anthropic.chat-model.api-key=your-anthropic-api-key
langchain4j.anthropic.chat-model.model-name=claude-3-haiku-20240307
```

> **Security Note:** Keep your API key secret. Do not commit it to version control.

## Build & Run

```bash
mvn clean compile
mvn spring-boot:run
```

The application starts on http://localhost:8080.

## API Endpoints

### Check Eligibility

```bash
POST /api/loan/eligibility
Content-Type: application/json

{
  "name": "John",
  "age": 30,
  "salary": 60000,
  "loanAmount": 500000,
  "creditScore": 750,
  "loanType": "PERSONAL"
}
```

### Get Recommendations

```bash
POST /api/loan/recommendation
Content-Type: application/json

{
  "name": "Alice",
  "age": 30,
  "salary": 40000,
  "loanAmount": 500000,
  "creditScore": 650,
  "loanType": "PERSONAL"
}
```

### Chat with Assistant

```bash
POST /api/chat
Content-Type: application/json

{
  "message": "What is the minimum salary required for a personal loan?",
  "sessionId": "user-123"
}
```

Sample questions:
- "What is the minimum salary required for a personal loan?"
- "What documents are required?"
- "Is a customer with salary 50000 and credit score 720 eligible for a 400000 personal loan?"
- "Why was the loan rejected and how can I improve eligibility?"

## Fallback Mode

If the Anthropic API key is missing or invalid, the assistant automatically falls back to a rule-based engine that uses the same eligibility and recommendation tools.

## Project Structure

```
src/main/java/com/bank/loan/
  config/           # LangChain4j beans and AI assistant interface
  controller/       # REST controllers
  dto/              # Request/response DTOs
  rag/              # Document loader and vector store ingestion
  service/          # Eligibility, recommendation, and simple assistant
  tool/             # LangChain4j tools for the agent
src/main/resources/
  policies/         # Bank policy documents for RAG
```
