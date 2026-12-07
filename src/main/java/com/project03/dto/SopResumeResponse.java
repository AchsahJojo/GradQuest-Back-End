package com.project03.dto;

import java.time.LocalDateTime;

public class SopResumeResponse {
    private boolean stored;
    private int chunks;
    private String filename;
    private String source;
    private String mediaType;
    private LocalDateTime uploadedAt;

    public boolean isStored() { return stored; }
    public void setStored(boolean stored) { this.stored = stored; }
    public int getChunks() { return chunks; }
    public void setChunks(int chunks) { this.chunks = chunks; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}
