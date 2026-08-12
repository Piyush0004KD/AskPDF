# AskPDF Frontend

Plain HTML, CSS, and JavaScript frontend for the AskPDF Spring Boot + RAG backend.

## Pages

- `index.html` — Login/Register
- `dashboard.html` — Upload documents + list conversations
- `chat.html` — Document chat

## Run

```bash
cd frontend
python3 -m http.server 5500
```

Open:

```text
http://localhost:5500
```

## Backend expected

Spring Boot:

```text
http://localhost:8080
```

The frontend expects these routes:

```text
POST   /auth/register
POST   /auth/login

POST   /documents/uploadDocument
GET    /documents
GET    /documents/{documentId}
DELETE /documents/{documentId}

POST   /conversations
GET    /conversations
GET    /conversations/{conversationId}

POST   /conversations/{conversationId}/messages
GET    /conversations/{conversationId}/messages
DELETE /conversations/{conversationId}/messages/{messageId}
```

The upload UI accepts PDF, DOCX, and TXT files up to 10 MB.

## Notes

The chat page renders common Markdown returned by the RAG model (headings, lists, bold/italic, inline code, fenced code blocks, and blockquotes) without adding a frontend framework.
