package com.teamnative.moss.domain.place.service;

import com.teamnative.moss.domain.favorite.repository.FavoriteRepository;
import com.teamnative.moss.domain.place.repository.PlacePhotoRepository;
import org.springframework.stereotype.Service;

@Service
public class PlaceCardMetadataService {
    private final PlacePhotoRepository photoRepository;
    private final FavoriteRepository favoriteRepository;

    public PlaceCardMetadataService(PlacePhotoRepository photoRepository, FavoriteRepository favoriteRepository) {
        this.photoRepository = photoRepository;
        this.favoriteRepository = favoriteRepository;
    }

    public String representativePhotoUrl(Long placeId) {
        return photoRepository.findRepresentativePhotoId(placeId)
                .map(photoId -> "/places/%d/photos/%d".formatted(placeId, photoId))
                .orElse(null);
    }

    public long favoriteCount(Long placeId) {
        return favoriteRepository.countByPlace_IdAndRemovedAtIsNull(placeId);
    }
}
