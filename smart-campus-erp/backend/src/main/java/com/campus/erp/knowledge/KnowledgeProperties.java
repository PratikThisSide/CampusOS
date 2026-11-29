package com.campus.erp.knowledge;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "knowledge")
public class KnowledgeProperties {

    /**
     * Storage directory for original files. Default ./storage/knowledge
     * Env: KNOWLEDGE_STORAGE_PATH
     */
    private String storagePath = "./storage/knowledge";

    /**
     * Max file size in bytes. Default 10 MB.
     */
    private long maxFileSize = 10 * 1024 * 1024;

    /**
     * Chunk size in characters (~512 tokens ≈ 2048 chars). Configurable.
     * Approx: 4 chars per token.
     */
    private int chunkSize = 2048;

    /**
     * Overlap in characters (~50 tokens ≈ 200 chars).
     */
    private int chunkOverlap = 200;

    public String getStoragePath() { return storagePath; }
    public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
    public long getMaxFileSize() { return maxFileSize; }
    public void setMaxFileSize(long maxFileSize) { this.maxFileSize = maxFileSize; }
    public int getChunkSize() { return chunkSize; }
    public void setChunkSize(int chunkSize) { this.chunkSize = chunkSize; }
    public int getChunkOverlap() { return chunkOverlap; }
    public void setChunkOverlap(int chunkOverlap) { this.chunkOverlap = chunkOverlap; }
}
