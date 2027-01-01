package com.teamnative.moss.domain.review.repository;

import com.teamnative.moss.domain.review.entity.PlaceReview;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface PlaceReviewRepository extends JpaRepository<PlaceReview, Long> {
    long countByAuthor_IdAndDeletedAtIsNullAndModeratedAtIsNull(Long authorId);

    long countByPlace_IdAndDeletedAtIsNullAndModeratedAtIsNull(Long placeId);

    long countByPlace_IdAndDeletedAtIsNullAndModeratedAtIsNullAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            Long placeId, LocalDateTime from, LocalDateTime to);

    long countByPlace_IdAndDeletedAtIsNullAndModeratedAtIsNullAndBusinessReplyIsNull(Long placeId);

    @Query("select avg(review.rating) from PlaceReview review where review.place.id = :placeId "
            + "and review.deletedAt is null and review.moderatedAt is null")
    Double findAverageRating(@Param("placeId") Long placeId);

    @Query("select review.noiseLevel, count(review.id) from PlaceReview review "
            + "where review.place.id = :placeId and review.deletedAt is null and review.moderatedAt is null "
            + "group by review.noiseLevel")
    List<Object[]> countNoiseLevels(@Param("placeId") Long placeId);

    @EntityGraph(attributePaths = {"place", "businessReplyAuthor", "author"})
    Page<PlaceReview> findByPlace_IdAndDeletedAtIsNullAndModeratedAtIsNullOrderByCreatedAtDesc(
            Long placeId, Pageable pageable);

    @EntityGraph(attributePaths = {"place", "businessReplyAuthor", "author"})
    Page<PlaceReview> findByPlace_IdAndDeletedAtIsNullAndModeratedAtIsNullAndBusinessReplyIsNullOrderByCreatedAtDesc(
            Long placeId, Pageable pageable);

    @EntityGraph(attributePaths = {"place", "businessReplyAuthor", "author"})
    Page<PlaceReview> findByPlace_IdAndDeletedAtIsNullAndModeratedAtIsNullAndBusinessReplyIsNotNullOrderByCreatedAtDesc(
            Long placeId, Pageable pageable);

    @EntityGraph(attributePaths = {"place", "photoUrls", "author"})
    List<PlaceReview> findByAuthor_IdAndDeletedAtIsNullOrderByCreatedAtDesc(Long authorId);

    Optional<PlaceReview> findByAuthor_IdAndPlace_Id(Long authorId, Long placeId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select review from PlaceReview review where review.id = :reviewId")
    Optional<PlaceReview> findByIdForReport(@Param("reviewId") Long reviewId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select review from PlaceReview review where review.id = :reviewId")
    Optional<PlaceReview> findByIdForModeration(@Param("reviewId") Long reviewId);

    @EntityGraph(attributePaths = {"place", "photoUrls"})
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select review from PlaceReview review where review.id = :reviewId and review.author.id = :authorId")
    Optional<PlaceReview> findByIdAndAuthorForUpdate(@Param("reviewId") Long reviewId,
                                                     @Param("authorId") Long authorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select review from PlaceReview review where review.id = :reviewId")
    Optional<PlaceReview> findByIdForBusinessUpdate(@Param("reviewId") Long reviewId);

    List<PlaceReview> findByDeletedAtIsNotNullAndRestoreUntilLessThanEqual(LocalDateTime cutoff);

    @EntityGraph(attributePaths = {"photoUrls", "author", "place"})
    List<PlaceReview> findAllByAuthor_Id(Long authorId);

    List<PlaceReview> findAllByBusinessReplyAuthor_Id(Long authorId);
}
