package com.teamnative.moss.domain.place.dto;

import com.teamnative.moss.domain.search.entity.Place;
import java.util.List;

public record MyBusinessPlacesResponse(List<OwnedPlace> places) {
    public MyBusinessPlacesResponse {
        places = List.copyOf(places);
    }

    public static MyBusinessPlacesResponse from(List<Place> places) {
        return new MyBusinessPlacesResponse(places.stream().map(OwnedPlace::from).toList());
    }

    public static MyBusinessPlacesResponse from(List<Place> places,
                                                com.teamnative.moss.domain.place.service.PlaceCardMetadataService metadata) {
        return new MyBusinessPlacesResponse(places.stream().map(place -> OwnedPlace.from(place,
                metadata.representativePhotoUrl(place.getId()), metadata.favoriteCount(place.getId()))).toList());
    }

    public record OwnedPlace(Long placeId, String placeName, String placeType,
                             String address, boolean publiclyVisible,
                             String representativePhotoUrl, long favoriteCount) {
        static OwnedPlace from(Place place) {
            return new OwnedPlace(place.getId(), place.getName(), place.getPlaceType().name(),
                    place.getAddress(), place.isPubliclyVisible(), null, 0);
        }

        static OwnedPlace from(Place place, String representativePhotoUrl, long favoriteCount) {
            return new OwnedPlace(place.getId(), place.getName(), place.getPlaceType().name(),
                    place.getAddress(), place.isPubliclyVisible(), representativePhotoUrl, favoriteCount);
        }
    }
}
