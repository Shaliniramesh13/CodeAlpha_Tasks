# 🤖 Artificial Intelligence Chatbot

A full-stack AI chatbot project featuring a **Java backend**, **NLP + rule-based/ML-style response logic**,
a **MySQL** knowledge base, and an **HTML/CSS/JavaScript** frontend for real-time chat.

---

## ✨ Features

1. **Java-based chatbot backend** for interactive, real-time communication.
2. **Natural Language Processing (NLP)** — tokenization, stop-word removal, and lightweight stemming
   to normalize and understand user input (`nlp/NLPProcessor.java`).
3. **Hybrid response logic**:
   - **Rule-based** replies for greetings/small-talk (instant, no DB call).
   - **ML-style similarity scoring** (Jaccard similarity over bag-of-words) to match user questions
     against a trained FAQ knowledge base (`nlp/IntentMatcher.java`).
4. **Trainable FAQ system** — the bot answers frequently asked questions stored in MySQL, and new
   Q&A pairs can be added via the `/api/faqs` endpoint (i.e. "training" the bot).
5. **GUI / Web interface** — a responsive chat widget (HTML/CSS/JS) for real-time interaction with
   typing indicators, quick-reply buttons, and live backend health status.

---

## 🏗️ Architecture

```
AI-Chatbot-Project/
├── backend/                     Java backend (Maven project)
│   ├── pom.xml
│   └── src/main/java/com/chatbot/
│       ├── ChatbotApplication.java     Entry point (main method)
│       ├── config/AppConfig.java       Loads application.properties
│       ├── server/ChatServer.java      HTTP server + route wiring
│       ├── handler/                    REST endpoint + static file handlers
│       │   ├── ChatHandler.java        POST /api/chat
│       │   ├── FAQHandler.java         GET/POST /api/faqs
│       │   ├── StaticFileHandler.java  Serves the frontend (combined single-server setup)
│       │   └── HandlerUtil.java        Shared CORS + JSON helpers
│       ├── service/ChatbotService.java Core chatbot "brain"
│       ├── nlp/
│       │   ├── NLPProcessor.java       Tokenizing, stop-words, stemming
│       │   └── IntentMatcher.java      Similarity scoring (ML-style)
│       ├── db/
│       │   ├── DatabaseConnection.java JDBC connection factory
│       │   ├── FAQRepository.java      FAQ CRUD (MySQL)
│       │   └── ChatLogRepository.java  Conversation logging (MySQL)
│       └── model/
│           ├── FAQ.java
│           └── ChatLog.java
│   └── src/main/resources/
│       ├── application.properties
│       └── static/                     Frontend files served by the backend
│           ├── index.html
│           ├── css/style.css
│           └── js/script.js
│
├── database/
│   ├── schema.sql               Creates chatbot_db + tables
│   └── seed_data.sql            20 sample FAQ entries to get started
│
└── frontend/                    Static HTML/CSS/JS client
    ├── index.html
    ├── css/style.css
    └── js/script.js
```

### How a message is answered

```
User types message
      │
      ▼
Frontend (JS) --POST /api/chat--> ChatHandler --> ChatbotService
                                                        │
                              ┌─────────────────────────┼─────────────────────────┐
                              ▼                         ▼                         ▼
                     1) Rule-based check      2) NLP + FAQ matching       3) Fallback reply
                     (greetings, thanks,       (tokenize → stem →         (below confidence
                      goodbye, etc.)            Jaccard similarity        threshold; question
                                                 vs. MySQL faqs table)     logged for retraining)
                              │                         │                         │
                              └─────────────┬───────────┴─────────────────────────┘
                                            ▼
                                Every turn logged to chat_logs (MySQL)
                                            ▼
                                      JSON response
                                            ▼
                                   Frontend renders reply
```

---

## 🛠️ Tech Stack

| Layer      | Technology                                             |
|------------|---------------------------------------------------------|
| Backend    | Java 11+, built-in `com.sun.net.httpserver` (no heavy web framework needed), JDBC |
| NLP/Logic  | Custom tokenizer, stop-word filter, stemmer, Jaccard-similarity intent matcher |
| Database   | MySQL 8+                                                |
| Frontend   | HTML5, CSS3, Vanilla JavaScript (fetch API)             |
| Build      | Maven (`pom.xml`) with `mysql-connector-java` and `org.json` |

---

## 🚀 Setup Instructions

### 1. Prerequisites
- Java JDK 11 or higher
- Maven 3.6+
- MySQL Server 8.0+
- A modern web browser

### 2. Set up the database
```sql
-- In MySQL Workbench / mysql CLI:
source database/schema.sql;
source database/seed_data.sql;
```

### 3. Configure the backend
Edit `backend/src/main/resources/application.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/chatbot_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=YOUR_MYSQL_PASSWORD
server.port=8080
```

### 4. Build and run the backend
```bash
cd backend
mvn clean package
java -jar target/ai-chatbot-backend.jar
```
You should see:
```
=================================================
 AI Chatbot backend running at http://localhost:8080
=================================================
```

### 5. Open the app
That's it — the same backend also serves the frontend. Just open your browser to:
```
http://localhost:8080
```
The chat widget loads directly and talks to the API on the same origin (no separate frontend
server needed). The standalone `frontend/` folder is still included in this project as a
reference/alternate copy if you ever want to host the UI separately.

---

## 🔌 REST API Reference

| Method | Endpoint       | Description                                  |
|--------|----------------|-----------------------------------------------|
| POST   | `/api/chat`    | Send a user message, get the bot's reply      |
| GET    | `/api/faqs`    | List all trained FAQ entries                  |
| POST   | `/api/faqs`    | Add ("train") a new FAQ entry                 |
| GET    | `/api/health`  | Health check                                  |

**Example — POST /api/chat**
```json
// Request
{ "sessionId": "abc123", "message": "What is your return policy?" }

// Response
{ "response": "We offer a 7-day easy return policy...", "confidence": 0.71, "matchType": "FAQ_MATCH" }
```

**Example — POST /api/faqs (training the bot)**
```json
{
  "question": "Do you offer student discounts?",
  "keywords": "student,discount,education",
  "answer": "Yes! Students get 20% off with a valid student ID.",
  "category": "Pricing"
}
```

---

## 🧠 Extending the Project
- Add more rows to `faqs` (via SQL or the `/api/faqs` POST endpoint) to keep "training" the bot.
- Review `chat_logs` where `match_type = 'FALLBACK'` to see what users asked that the bot couldn't
  answer confidently — great candidates for new FAQ entries.
- Swap the Jaccard-similarity matcher for a full ML/embedding model later without changing the API
  contract — only `IntentMatcher.java` needs to change.
- Add authentication, an admin dashboard, or connect a real LLM API for open-ended questions.

---

## 📄 License
This project is provided as an educational/demo template — free to use and modify.
