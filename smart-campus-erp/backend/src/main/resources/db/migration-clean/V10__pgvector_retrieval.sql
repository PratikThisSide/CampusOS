-- Clean production install derived from db/migration/V10__pgvector_retrieval.sql; data mutations omitted.
-- V10: pgvector retrieval indexing & vector operations
DO $$ 
BEGIN 
    CREATE EXTENSION IF NOT EXISTS vector; 
EXCEPTION 
    WHEN OTHERS THEN 
        RAISE NOTICE 'pgvector extension not installed; proceeding with text embedding fallback';
END $$;

-- Composite indexes for filtering by document, model, and dimension
CREATE INDEX IF NOT EXISTS idx_kc_doc_emb_status ON knowledge_chunks(document_id) WHERE embedding IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_kc_model_dim ON knowledge_chunks(embedding_model, embedding_dimension) WHERE embedding IS NOT NULL;
