package org.example.com619.com619controller.dto.dto.recipe;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

/**
 * Photo data included in a recipe response.

 * @param uuid unique identifier of the photo

 * @param imageData photo image bytes

 * @param orderId position of the photo in the recipe

 * @param createdAt time the photo was created
 */
public record RecipePhotoDto(
        UUID uuid,
        byte[] imageData,
        String imageType,
        Integer orderId,
        LocalDateTime createdAt
) {
    @Override
    public String toString() {
        return "RecipePhotoDto{" +
                "uuid=" + uuid +
                ", imageData=" + (imageData == null ? "null" : "byte[" + imageData.length + "]") +
                ", imageType=" + imageType +
                ", orderId=" + orderId +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof RecipePhotoDto(
                UUID otherUuid,
                byte[] otherImageData,
                String otherImageType,
                Integer otherOrderId,
                LocalDateTime otherCreatedAt
        ))) {
            return false;
        }

        return Objects.equals(uuid, otherUuid)
                && Arrays.equals(imageData, otherImageData)
                && Objects.equals(imageType, otherImageType)
                && Objects.equals(orderId, otherOrderId)
                && Objects.equals(createdAt, otherCreatedAt);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(uuid, imageType, orderId, createdAt);
        result = 31 * result + Arrays.hashCode(imageData);
        return result;
    }

}