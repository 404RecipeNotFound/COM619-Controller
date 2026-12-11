package org.example.com619.com619controller.dto.dto.recipe;

import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

public record RecipeTileDto(
        UUID uuid,
        String title,
        String description,
        UUID authorUuid,
        byte[] photo,
        String photoType,
        Long likesCount,
        Long favouritesCount
) {

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RecipeTileDto(
                var otherUuid,
                var otherTitle,
                var otherDescription,
                var otherAuthorUuid,
                var otherPhoto,
                var otherPhotoType,
                var otherLikesCount,
                var otherFavouritesCount
        ))) {
            return false;
        }
        return Objects.equals(uuid, otherUuid)
                && Objects.equals(title, otherTitle)
                && Objects.equals(description, otherDescription)
                && Objects.equals(authorUuid, otherAuthorUuid)
                && Arrays.equals(photo, otherPhoto)
                && Objects.equals(photoType, otherPhotoType)
                && Objects.equals(likesCount, otherLikesCount)
                && Objects.equals(favouritesCount, otherFavouritesCount);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(uuid, title, description, authorUuid, photoType, likesCount, favouritesCount);
        return 31 * result + Arrays.hashCode(photo);
    }

    @Override
    public String toString() {
        String photoDescription = photo == null ? "null" : "byte[" + photo.length + "]";
        return "RecipeTileDto[uuid=" + uuid
                + ", title=" + title
                + ", description=" + description
                + ", authorUuid=" + authorUuid
                + ", photo=" + photoDescription
                + ", photoType=" + photoType
                + ", likesCount=" + likesCount
                + ", favouritesCount=" + favouritesCount
                + "]";
    }
}
