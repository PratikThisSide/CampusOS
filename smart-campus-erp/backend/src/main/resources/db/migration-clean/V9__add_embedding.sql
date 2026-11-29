-- Clean production install derived from db/migration/V9__add_embedding.sql; data mutations omitted.
-- V9: Embeddings — pgvector (prod) + TEXT fallback (H2)
-- 4.6 stores embeddings as TEXT (JSON array) for H2 compatibility; 4.7 will ALTER to vector(768) with index
DO $$ 
BEGIN 
    CREATE EXTENSION IF NOT EXISTS vector; 
EXCEPTION 
    WHEN OTHERS THEN 
        RAISE NOTICE 'pgvector extension not installed; proceeding with text embedding fallback';
END $$;

ALTER TABLE knowledge_chunks ADD COLUMN IF NOT EXISTS embedding TEXT;
ALTER TABLE knowledge_chunks ADD COLUMN IF NOT EXISTS embedding_model VARCHAR(100);
ALTER TABLE knowledge_chunks ADD COLUMN IF NOT EXISTS embedding_provider VARCHAR(50);
ALTER TABLE knowledge_chunks ADD COLUMN IF NOT EXISTS embedding_dimension INTEGER;

-- Future 4.7 will: ALTER TABLE knowledge_chunks ALTER COLUMN embedding TYPE vector(768) USING embedding::vector;
