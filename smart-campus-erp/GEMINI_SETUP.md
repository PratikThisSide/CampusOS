# Gemini setup

CampusOS calls Google Gemini from the Spring Boot backend. The browser bundle does not receive the API key. Ollama is not used or required. PostgreSQL, pgvector, and the existing retrieval and tool authorization flow remain in place.

## Configure

Create a Google Gemini Developer API key and put it in the backend environment. Do not commit it, put it in a frontend `VITE_*` variable, or paste it into source control. If a key has been shared in chat or another public location, revoke it and create a replacement.

```dotenv
AI_ENABLED=true
AI_PROVIDER=gemini
GEMINI_API_KEY=your_rotated_key
GEMINI_MODEL=gemini-3.5-flash-lite
GEMINI_BASE_URL=https://generativelanguage.googleapis.com/v1beta
GEMINI_TIMEOUT_MS=30000
AI_HEALTH_CACHE_MS=30000
EMBEDDING_PROVIDER=gemini
GEMINI_EMBEDDING_MODEL=gemini-embedding-2
EMBEDDING_DIMENSION=768
EMBEDDING_TIMEOUT_MS=30000
```

For Docker Compose, set these variables in the ignored local `.env` file or the deployment secret manager. The Compose file forwards the Gemini key only to the backend service. In other deployments, inject it as a backend process secret. Set `AI_ENABLED=false` to disable Gemini calls.

For a local Spring Boot run on Windows, add the rotated key to the ignored `.env.demo` file, then use the repository runner. It loads the key and local JWT configuration into the backend process, stops only the existing CampusOS backend on port 18080, and does not print the key:

```powershell
Set-Location '<CampusOS repository>'
.\run-gemini-local.ps1
```

After restarting, open Copilot → Events to view provider availability. Chat failures report a missing key, disabled provider, or provider connectivity issue directly.

## Retrieval and existing vectors

Gemini Embedding 2 is configured to return 768-dimensional vectors to preserve the current database representation. Retrieval filters chunks by provider, model, and dimension so vectors from different embedding models are never compared. Existing Ollama vectors are therefore not used for search after this switch. Re-embed each existing knowledge document from the authenticated knowledge-document administration workflow after configuring Gemini. Do not change the vector dimension without reviewing the PostgreSQL schema and re-embedding every document.

## Failure behavior and data handling

The backend reports Gemini unavailability, authentication errors, rate limits, quota errors, invalid requests, and timeouts as failures. It does not substitute a fabricated answer. The API key is sent in the `x-goog-api-key` request header and is not included in the frontend. Requests that use Gemini send their prompt and retrieved context to Google; configure institutional data handling and user consent accordingly.

AI chat continues to use the authenticated CampusOS principal and existing backend tool authorization. A model response does not grant access to ERP records. Knowledge retrieval continues to use the existing document visibility checks.

## Run and verify

Start PostgreSQL with the project's normal Compose configuration, set the environment above, then start the backend and frontend using the repository's normal development or deployment commands. Check the AI system status endpoint in the authenticated application to see whether the configured model is reachable. A missing key leaves ERP workflows available while AI operations return an unavailable/error result.

The API key is deliberately absent from this guide and `.env.example`. Do not use a real student record to test prompts. Test with approved synthetic data and verify role boundaries before connecting institutional data.
