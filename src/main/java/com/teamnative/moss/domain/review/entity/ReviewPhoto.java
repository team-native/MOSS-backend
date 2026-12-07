package com.teamnative.moss.domain.review.entity;

import com.teamnative.moss.domain.auth.entity.UserAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "review_photos", indexes = @Index(name = "idx_review_photos_created_at", columnList = "created_at"))
public class ReviewPhoto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploader_id", nullable = false)
    private UserAccount uploader;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Lob
    @Column(name = "image_data", nullable = false)
    private byte[] imageData;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected ReviewPhoto() {}

    public ReviewPhoto(UserAccount uploader, String contentType, byte[] imageData, LocalDateTime createdAt) {
        this.uploader = uploader;
        this.contentType = contentType;
        this.imageData = imageData;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public UserAccount getUploader() { return uploader; }
    public String getContentType() { return contentType; }
    public byte[] getImageData() { return imageData; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
