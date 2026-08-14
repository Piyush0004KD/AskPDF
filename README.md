# AskPDF - AI-Powered Document Chat Application

A full-stack application that allows users to upload documents and have intelligent conversations with an AI assistant powered by Google Gemini API using Retrieval-Augmented Generation (RAG).

## 🚀 Features

- **Document Management**: Upload PDF, DOCX, and TXT files with automatic processing
- **AI-Powered Q&A**: Ask questions about your documents and get intelligent responses using Google Gemini API
- **Vector Search**: Semantic search using embeddings and pgvector for accurate document retrieval
- **User Authentication**: Secure JWT-based authentication with user isolation
- **Real-time Chat**: Conversation management with message history
- **Multipart File Handling**: Support for large document uploads with proper validation
- **Cascade Operations**: Automatic cleanup of related data (conversations, messages) when documents are deleted

## 🛠️ Tech Stack

### Backend
- **Framework**: Spring Boot 3.x (Java 17)
- **Security**: Spring Security + JWT
- **Database**: PostgreSQL with pgvector
- **ORM**: JPA/Hibernate
- **API Documentation**: Swagger/OpenAPI

### AI/RAG Pipeline
- **Framework**: Python FastAPI
- **LLM**: Google Gemini API
- **Vector Database**: PostgreSQL pgvector
- **Document Processing**: PyPDF, python-docx
- **Text Processing**: LangChain, FAISS

### Testing & Tools
- **API Testing**: Bruno/Postman
- **Containerization**: Docker

## 📋 Prerequisites

- Java 17
- Python 3.12+
- PostgreSQL 14+
- Google Gemini API Key
- Maven

## 🔧 Installation

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/AskPDF.git
cd AskPDF
```

### 2. Backend Setup (Spring Boot)

```bash
cd backend

# Create PostgreSQL database
sudo -u postgres psql
CREATE DATABASE askpdf_backend;
\q

# Update application.properties with your credentials
nano src/main/resources/application.properties
```

**application.properties:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/askpdf_backend
spring.datasource.username=postgres
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

jwt.secret=your-secret-key
jwt.expiry-ms=86400000

rag.service.url=http://localhost:8000
```

### 3. Python RAG Setup

```bash
cd ai-service

# Create virtual environment
python3 -m venv .venv
source .venv/bin/activate

# Install dependencies
pip install fastapi uvicorn python-multipart pdf2image pytesseract
pip install langchain openai python-dotenv

# Create .env file
echo "OPENAI_API_KEY=your-gemini-api-key" > .env
```

## 🚀 Running the Application

### Terminal 1 - Start Python RAG

```bash
cd ai-service
source .venv/bin/activate
uvicorn main:app --reload --port 8000
```

### Terminal 2 - Start Spring Boot

```bash
cd backend
mvn spring-boot:run
```

**Access:**
- Spring Boot API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Python RAG Docs: http://localhost:8000/docs

## 📚 API Endpoints

### Authentication
