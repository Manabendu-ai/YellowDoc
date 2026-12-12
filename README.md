<p style="text-align:center;" align="center"><picture>
<img src="assests/ydc.png"
alt="OldMonk Logo" width="20%" /></picture><br /><br /></p>
<p align="center">
<img src="https://skillicons.dev/icons?i=python,fastapi,kotlin,ai,gradle,github&perline=9" />
</p>
<p align="center">
<h5><p align="center"><i>If you like YellowDOC.ai, please <a href="https://github.com/Manabendu-ai/YellowDoc.ai">★</a> this repository to show your support! 🤩</i></p></h5>
<h1><p align="center">YellowDoc.ai</p></h1>
<p align="center" >

An Enterprise Intelligent Document Processing (IDP) and Financial Retrieval-Augmented Generation (RAG) Platform.

YellowDoc.ai automates the extraction, structuring, and analysis of complex financial documents—including tax invoices, receipts, bills, bank statements, and audited financial records. By integrating advanced optical layout analysis, Large Language Models (LLMs), automated spreadsheet generation, and vector retrieval, YellowDoc.ai converts unstructured document files into deterministic, machine-readable Excel workbooks and provides conversational context-aware query capabilities.

---

## Application Showcase

Screens from the Android app.

<table>
  <tr>
    <td align="center"><strong>Sign in</strong><br><img src="android/screenshots/sign-in.jpg" alt="YellowDoc sign-in screen with email and Google options" width="220"></td>
    <td align="center"><strong>Create account</strong><br><img src="android/screenshots/create-account.jpg" alt="YellowDoc account creation form" width="220"></td>
    <td align="center"><strong>Document studio</strong><br><img src="android/screenshots/document-studio.jpg" alt="YellowDoc home dashboard with PDF conversion and document chat" width="220"></td>
  </tr>
  <tr>
    <td align="center"><strong>Choose a PDF</strong><br><img src="android/screenshots/choose-pdf.jpg" alt="PDF picker and workbook name field" width="220"></td>
    <td align="center"><strong>Converting a PDF</strong><br><img src="android/screenshots/conversion-progress.jpg" alt="PDF-to-Excel conversion in progress" width="220"></td>
    <td align="center"><strong>Workbook ready</strong><br><img src="android/screenshots/open-workbook.jpg" alt="Generated workbook with Open workbook and Download Excel buttons" width="220"></td>
  </tr>
  <tr>
    <td align="center"><strong>Ask your documents</strong><br><img src="android/screenshots/ask-documents.jpg" alt="Document chat with suggested invoice questions" width="220"></td>
    <td align="center"><strong>Answer details</strong><br><img src="android/screenshots/expanded-answer.jpg" alt="Expanded answer with the invoice total and supporting details" width="220"></td>
    <td align="center"><strong>Follow-up question</strong><br><img src="android/screenshots/follow-up-question.jpg" alt="Document chat showing a follow-up question and answer" width="220"></td>
  </tr>
</table>

### Android screen recording

[Watch the YellowDoc Android demo (MP4, 1:23)](android/demo/yellowdoc-android-demo.mp4)

---

## Architecture Overview

YellowDoc.ai operates on a dual-interface architecture backed by a high-performance FastAPI microservice layer, intelligent layout parser, and document vector database.

```mermaid
graph TD
    subgraph Clients["Client Layer"]
        UI[Streamlit Web App]
        Android[Android Mobile Client Kotlin / Jetpack Compose]
    end

    subgraph Backend["FastAPI Core Backend"]
        Router[API Gateway / Router]
        Docling[Docling Layout Extractor]
        Paddle[PaddleOCR Engine]
        LLMEngine[LLM IDP Processing Engine]
        ExcelGen[Excel Synthesizer OpenPyXL]
        DB[(MySQL Database)]
    end

    subgraph RAGEngine["RAG Retrieval Engine"]
        Loader[Document Loader]
        Embedder[SentenceTransformer Embeddings]
        FAISS[(FAISS Vector Store)]
        Groq[Groq LLM Engine - GPT-OSS-120B]
    end

    UI --> Router
    Android --> Router
    Router --> DB
    Router --> Docling
    Router --> Paddle
    Docling --> LLMEngine
    Paddle --> LLMEngine
    LLMEngine --> ExcelGen
    Router --> RAGEngine
    Loader --> Embedder
    Embedder --> FAISS
    RAGEngine --> FAISS
    RAGEngine --> Groq
```

---

## Key Features

- Automated PDF-to-Excel Conversion: Converts scanned or digital financial documents (invoices, receipts, tax statements) into multi-sheet structured Excel workbooks.
- Layout and OCR Extraction: Powered by IBM Docling and PaddleOCR for tabular structure analysis, text extraction, and layout-preserving Markdown transformation.
- Deterministic LLM Structuring: Utilizes fine-tuned system prompting with Groq/LangChain LLM backends to output validated JSON models representing worksheets, headers, rows, and cells without data hallucination.
- Financial Retrieval-Augmented Generation (RAG): Indexes processed document content into a FAISS vector index utilizing SentenceTransformers (`all-MiniLM-L6-v2`) for context-bounded query processing.
- Conversational Document Q&A: Enables direct natural language inquiries over document stores with exact extraction of totals, vendor names, dates, tax line items, and line item calculations.
- Multi-Platform Support: Features a web application (Streamlit) alongside a native Android client (Kotlin + Jetpack Compose Material 3 UI).

---

## Detailed Processing Workflow

```
[ Input PDF / Image Document ]
              │
              ▼
[ Layout Analysis & OCR (IBM Docling / PaddleOCR) ]
              │
              ▼
[ Structured Markdown Generation ]
              │
              ▼
[ LLM IDP Transformation (JSON Validation Engine) ]
              │
              ▼
    ┌─────────────────────────┴─────────────────────────┐
    │                                                   │
    ▼                                                   ▼
[ Excel Synthesis (.xlsx) ]             [ Document Vectorization ]
    │                                                   │
    ▼                                                   ▼
[ User File Download ]                   [ FAISS Vector Store Index ]
                                                        │
                                                        ▼
                                         [ RAG Context Retrieval & Q&A ]
```

### Phase 1: Document Parsing & Layout Extraction
1. The user submits a document (PDF or image file) via either the Web UI or Mobile Client.
2. The document is ingested by the extraction pipeline:
   - IBM Docling identifies layout boundaries, table borders, headings, metadata blocks, and body paragraphs, outputting document structure as Markdown.
   - PaddleOCR executes optical character recognition for image-based or low-quality scanned documents.

### Phase 2: LLM Structuring & JSON Synthesis
1. The extracted Markdown is passed to the LLM Intelligent Document Processing (IDP) engine.
2. Controlled system prompts enforce strict deterministic parsing rules:
   - Output must strictly adhere to the target JSON schema.
   - Spelling, exact numbers, punctuation, and ordering are preserved without alteration.
   - Missing fields are populated with standard empty structures rather than null values.
3. The resulting JSON payload represents the target workbook configuration, including sheet names, column dimensions, cell content, and formatting rules.

### Phase 3: Excel Generation
1. The backend Excel generation module receives the JSON payload.
2. OpenPyXL dynamically builds an Excel workbook, populating worksheets, header formatting, numeric formats, and grid alignments.
3. The generated `.xlsx` file is persisted and made available for immediate direct download or mobile export.

### Phase 4: Vector Indexing & RAG Retrieval
1. Extracted document text is chunked into semantic segments via the Document Loader.
2. Embeddings are generated using the `all-MiniLM-L6-v2` SentenceTransformer model.
3. High-dimensional vector representations are indexed in a local FAISS vector store.
4. When a query is issued:
   - Similarity search retrieves top matching document contexts.
   - The query and retrieved context are supplied to the Groq LLM endpoint (`openai/gpt-oss-120b`).
   - The model generates a structured, context-bound response detailing answers, source references, and confidence flags.

---

## System Requirements

- Operating System: Linux / macOS / Windows 10+
- Python: Version 3.10 or higher
- Database: MySQL Server 8.0+
- Java Development Kit (JDK): JDK 17 (for Android client compilation)
- Android Studio: Version 2024.1+ (for mobile app compilation)

---

## Directory Structure

```
YellowDoc.ai/
├── backend/                        FastAPI backend implementation
│   ├── auth/                       Authentication modules and security handlers
│   ├── data/                       Data Access Layer and repositories
│   ├── db/                         Database connection logic and SQLAlchemy models
│   ├── docling_processing/         IBM Docling integration for layout parsing
│   │   ├── json_extractor.py       Docling JSON parser
│   │   └── markdown_extractor.py   Docling Markdown layout extractor
│   ├── document_processing/        PaddleOCR and document parsing utilities
│   ├── dto/                        Data Transfer Objects and Pydantic schemas
│   ├── excel/                      OpenPyXL Excel generation service
│   ├── llm/                        LLM orchestration engines and system prompts
│   │   ├── json_response.py        JSON response formatter
│   │   ├── llm_model.py            LangChain/Groq model integration
│   │   └── system_message.py       IDP system prompt definitions
│   ├── repo/                       Database repository implementations
│   ├── router/                     API routes (Excel router, Query router, User router)
│   ├── services/                   Business logic service layer
│   └── main.py                     FastAPI application entry point
├── frontend/                       Streamlit web interface
│   ├── app.py                      Streamlit dashboard entry point
│   ├── config.py                   Frontend configuration settings
│   ├── excel_generator.py          Web client excel generation helper
│   └── rag_service.py              RAG backend integration service
├── RAG/                            Retrieval-Augmented Generation module
│   ├── data_loader.py              Document loader and chunking service
│   ├── embeddings.py               SentenceTransformers embedding engine
│   ├── search.py                   FAISS search and Groq RAG integration
│   ├── structured_response.py      Structured Pydantic response schema
│   └── vector_store.py             FAISS index management service
├── android/                        Native Android Mobile Client
│   ├── app/src/main/java/com/yellowdoc/app/
│   │   ├── MainActivity.kt         Main application activity
│   │   ├── YellowDocApplication.kt Application class definition
│   │   ├── core/                   DataStore config, Retrofit network modules
│   │   ├── data/                   Repositories, APIs, models, download manager
│   │   └── ui/                     Jetpack Compose screens and design system
│   └── build.gradle.kts            Android Gradle configuration
├── assests/                        System screenshots and asset files
├── faiss_store/                    Local FAISS vector store database files
├── docs/                           Sample PDF documents and json outputs
├── requirements.txt                Python package dependencies
├── .env                            Environment configuration template
└── README.md                       Project documentation
```

---

## API Endpoints Specification

### Document & Excel Operations

| Method | Endpoint | Description | Query / Body Parameters |
|---|---|---|---|
| POST | `/excel/generate` | Processes uploaded PDF document and generates an Excel spreadsheet | `file`: Multipart PDF upload<br>`excel_filename`: String<br>Bearer token |
| GET | `/excel/download/{filename}` | Streams generated `.xlsx` workbook for download | `filename`: Path parameter<br>Bearer token |

### Retrieval & Query Operations

| Method | Endpoint | Description | Query / Body Parameters |
|---|---|---|---|
| POST | `/query` | Executes RAG similarity search and generates structured answer | `query`: String<br>Bearer token |
| GET | `/query/documents` | Lists the authenticated user's indexed documents | Bearer token |
| POST | `/query/reindex` | Rebuilds the authenticated user's document index | Bearer token |

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/signup` | Create an email/password account |
| POST | `/auth/login` | Exchange OAuth2 form credentials for a bearer token |
| POST | `/auth/google` | Verify a Google ID token and sign in |
| GET | `/auth/me` | Return the authenticated user's profile |

All document, query, and download endpoints require the returned bearer token.
Uploads, generated workbooks, and search indexes are stored in user-specific
directories under `YELLOWDOC_USER_DATA_DIR`. Email passwords are stored as
Argon2 hashes and are never returned by the API.

### Health Check

| Method | Endpoint | Description | Response |
|---|---|---|---|
| GET | `/` | Returns system version and health metadata | `{ "API": { "application": "YellowDoc.ai", "version": "1.0.0" } }` |

---

## Installation and Setup Guide

### 1. Repository Setup

Clone the repository and navigate to the project root directory:

```bash
git clone https://github.com/Manabendu-ai/YellowDoc.git
cd YellowDoc
```

### 2. Virtual Environment Setup

Create and activate a Python virtual environment:

```bash
python3 -m venv venv
source venv/bin/activate
```

On Windows:

```cmd
venv\Scripts\activate
```

### 3. Environment Configuration

Copy `.env.example` to `.env` in the project root and set the database and Groq
credentials. Generate a persistent JWT key with `openssl rand -hex 32`; the
backend refuses to start without a key of at least 32 bytes.

For Google sign-in, create an Android OAuth client for package
`com.yellowdoc.app` and its signing certificate, plus a Google OAuth Web client.
Set the Web client ID as `GOOGLE_CLIENT_ID` in `.env`, and add
`YELLOWDOC_GOOGLE_WEB_CLIENT_ID=<web-client-id>` to the user's
`~/.gradle/gradle.properties`. Email/password sign-in works without Google
configuration; Google sign-in reports a configuration error until both sides
are set up.

### 4. Install Dependencies

Install required Python dependencies:

```bash
pip install --upgrade pip
pip install -r requirements.txt
```

### 5. Running the Backend Server

Start the FastAPI application with Uvicorn:

```bash
uvicorn backend.main:app --host 0.0.0.0 --port 8000 --reload
```

The API documentation will be available at:
- Swagger UI: `http://localhost:8000/docs`
- Redoc UI: `http://localhost:8000/redoc`

### 6. Running the Streamlit Web Application

Launch the Streamlit web dashboard in a separate terminal:

```bash
streamlit run frontend/app.py
```

Access the Web UI in your browser at `http://localhost:8501`.

### 7. Building and Running the Android Mobile Client

1. Open the `android/` directory in Android Studio.
2. Sync Gradle dependencies.
3. Build and launch the `app` target on an Android Emulator or physical device (Android 8.0+ / API level 26+).
4. Configure the server URL inside the app settings to point to your FastAPI host address (e.g., `http://10.0.2.2:8000` for Android Emulator or `http://<LAN_IP>:8000` for physical devices).

Debug builds allow HTTP for local development; release builds require HTTPS.
Use a TLS-enabled backend URL for deployed builds.

The Android app stores its bearer token using Android Keystore-backed encrypted
preferences. Access tokens expire after 24 hours and the user must sign in
again. The web client has not been included in this Android-only authentication
rollout; its protected API operations will return `401` until web sign-in is
implemented.

The sign-in screen exposes the backend address settings and a connection test.
Android cannot reliably discover a development server across networks: use
`http://10.0.2.2:8000` for an Android Studio emulator, or the computer's LAN IP
for a physical phone on the same network. Start Uvicorn with `--host 0.0.0.0`
for phone access.

---

## License & Maintenance

YellowDoc.ai is developed and maintained for enterprise document processing and financial AI workflows. All rights reserved.
