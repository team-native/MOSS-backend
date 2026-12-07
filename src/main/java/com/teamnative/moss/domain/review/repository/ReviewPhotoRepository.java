package com.teamnative.moss.domain.review.repository;

import com.teamnative.moss.domain.review.entity.ReviewPhoto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewPhotoRepository extends JpaRepository<ReviewPhoto, Long> {
    Optional<ReviewPhoto> findByIdAndUploader_Email(Long id, String email);
}
