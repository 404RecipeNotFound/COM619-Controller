package org.example.com619.com619controller.controller.dto.dto.recipe;

import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

public record RecipeTileDto(
        UUID uuid,
        String title,
        String description,
        UUID authorUuid,
        byte[] photo,
        Long likesCount,
        Long favouritesCount
) {

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RecipeTileDto that)) {
            return false;
        }
        return Objects.equals(uuid, that.uuid)
                && Objects.equals(title, that.title)
                && Objects.equals(description, that.description)
                && Objects.equals(authorUuid, that.authorUuid)
                && Arrays.equals(photo, that.photo)
                && Objects.equals(likesCount, that.likesCount)
                && Objects.equals(favouritesCount, that.favouritesCount);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(uuid, title, description, authorUuid, likesCount, favouritesCount);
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
                + ", likesCount=" + likesCount
                + ", favouritesCount=" + favouritesCount
                + "]";
    }
}
