package com.project03.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * One stored résumé metadata row per user (filename + upload time for the Statement UI).
 * Chunks and file bytes remain in the Cloudflare Worker.
 */
@Entity
@Table(
    name = "user_resumes",
    uniqueConstraints = {
        @UniqueConstraint(name = "user_resumes_user_uk", columnNames = {"user_id"})
    }
)
public class UserResume {

    public enum Source {
        file,
        paste
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnore
    private User user;

    @Column(nullable = false, length = 255)
    private String filename;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Source source;

    @Column(name = "media_type", length = 255)
    private String mediaType;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    public UserResume() {}

    @PrePersist
    @PreUpdate
    protected void touchUploadedAt() {
        uploadedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public Source getSource() {
        return source;
    }

    public void setSource(Source source) {
        this.source = source;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
