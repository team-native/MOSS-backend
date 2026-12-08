package com.teamnative.moss.domain.auth.repository;

import com.teamnative.moss.domain.auth.entity.ProfilePhoto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfilePhotoRepository extends JpaRepository<ProfilePhoto, Long> {
    Optional<ProfilePhoto> findByUser_Id(Long userId);
    boolean existsByUser_Id(Long userId);
    void deleteByUser_Id(Long userId);
}
