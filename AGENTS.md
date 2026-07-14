# Agent Notes

## Build Commands
- Compile: `mvn clean compile -DskipTests`
- Run: `mvn spring-boot:run`

## Run with Anthropic API Key (PowerShell)
```powershell
$env:ANTHROPIC_API_KEY = '<your-anthropic-api-key>'
mvn spring-boot:run
```

## Test Commands (PowerShell)
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/loan/eligibility" -Method POST -ContentType "application/json" -Body '{"name":"John","age":30,"salary":60000,"loanAmount":500000,"creditScore":750,"loanType":"PERSONAL"}'

Invoke-RestMethod -Uri "http://localhost:8080/api/loan/recommendation" -Method POST -ContentType "application/json" -Body '{"name":"Alice","age":30,"salary":40000,"loanAmount":500000,"creditScore":650,"loanType":"PERSONAL"}'

(Invoke-RestMethod -Uri "http://localhost:8080/api/chat" -Method POST -ContentType "application/json" -Body '{"message":"What is the minimum salary required for a personal loan?","sessionId":"test"}').answer
```

## Key Dependencies
- Spring Boot 3.3.0
- LangChain4j 0.35.0
- LangChain4j Anthropic Spring Boot Starter
- LangChain4j In-Memory Embedding Store + AllMiniLmL6V2 embeddings

## Important Files
- `src/main/resources/application.properties` - Anthropic API key config
- `src/main/resources/policies/` - RAG policy documents
- `src/main/java/com/bank/loan/service/SimpleLoanAssistant.java` - Rule-based fallback chat
