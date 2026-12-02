package org.example.com619.com619controller;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recipe")
public class RecipeDataController {

    private static final String SCHEMA = "recipe.";

    private final JdbcTemplate jdbcTemplate;
    private final UsersRepository usersRepository;

    public RecipeDataController(JdbcTemplate jdbcTemplate, UsersRepository usersRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.usersRepository = usersRepository;
    }

    @GetMapping("/ingredients")
    public List<Map<String, Object>> ingredients() {
        return jdbcTemplate.queryForList(
                "SELECT id, uuid, name, description FROM " + SCHEMA + "ingredients ORDER BY name");
    }

    @PostMapping("/ingredients")
    public ResponseEntity<Map<String, Object>> addIngredient(@RequestBody Map<String, Object> request) {
        String name = requiredText(request, "name", 200);
        String description = optionalText(request, "description", 10_000);
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "ingredients (name, description) VALUES (?, ?) RETURNING id, uuid, name, description",
                name, description));
    }

    @PutMapping("/ingredients/{ingredientId}")
    public Map<String, Object> updateIngredient(
            @PathVariable int ingredientId,
            @RequestBody Map<String, Object> request) {
        return updateReturning(
                "UPDATE " + SCHEMA + "ingredients SET name = ?, description = ? WHERE id = ? "
                        + "RETURNING id, uuid, name, description",
                requiredText(request, "name", 200),
                optionalText(request, "description", 10_000),
                positiveId(ingredientId));
    }

    @DeleteMapping("/ingredients/{ingredientId}")
    public ResponseEntity<Void> deleteIngredient(@PathVariable int ingredientId) {
        deleteById("ingredients", positiveId(ingredientId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preference-types")
    public List<Map<String, Object>> preferenceTypes() {
        return jdbcTemplate.queryForList(
                "SELECT id, uuid, name, description FROM " + SCHEMA + "preference_types ORDER BY name");
    }

    @PostMapping("/preference-types")
    public ResponseEntity<Map<String, Object>> addPreferenceType(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireAdmin(authentication);
        String name = requiredText(request, "name", 200);
        String description = optionalText(request, "description", 10_000);
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "preference_types (name, description) VALUES (?, ?) RETURNING id, uuid, name, description",
                name, description));
    }

    @PutMapping("/preference-types/{typeId}")
    public Map<String, Object> updatePreferenceType(
            @PathVariable int typeId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireAdmin(authentication);
        return updateReturning(
                "UPDATE " + SCHEMA + "preference_types SET name = ?, description = ? WHERE id = ? "
                        + "RETURNING id, uuid, name, description",
                requiredText(request, "name", 200),
                optionalText(request, "description", 10_000),
                positiveId(typeId));
    }

    @DeleteMapping("/preference-types/{typeId}")
    public ResponseEntity<Void> deletePreferenceType(
            @PathVariable int typeId,
            Authentication authentication) {
        requireAdmin(authentication);
        deleteById("preference_types", positiveId(typeId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preference-types/{typeId}/values")
    public List<Map<String, Object>> preferenceValues(@PathVariable int typeId) {
        return jdbcTemplate.queryForList(
                "SELECT id, uuid, type_id, value FROM " + SCHEMA + "preference_values WHERE type_id = ? ORDER BY value",
                positiveId(typeId));
    }

    @PostMapping("/preference-types/{typeId}/values")
    public ResponseEntity<Map<String, Object>> addPreferenceValue(
            @PathVariable int typeId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireAdmin(authentication);
        String value = requiredText(request, "value", 200);
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "preference_values (type_id, value) VALUES (?, ?) RETURNING id, uuid, type_id, value",
                positiveId(typeId), value));
    }

    @PutMapping("/preference-types/{typeId}/values/{valueId}")
    public Map<String, Object> updatePreferenceValue(
            @PathVariable int typeId,
            @PathVariable int valueId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireAdmin(authentication);
        return updateReturning(
                "UPDATE " + SCHEMA + "preference_values SET value = ? WHERE id = ? AND type_id = ? "
                        + "RETURNING id, uuid, type_id, value",
                requiredText(request, "value", 200),
                positiveId(valueId),
                positiveId(typeId));
    }

    @DeleteMapping("/preference-types/{typeId}/values/{valueId}")
    public ResponseEntity<Void> deletePreferenceValue(
            @PathVariable int typeId,
            @PathVariable int valueId,
            Authentication authentication) {
        requireAdmin(authentication);
        deleteMatchingById("preference_values", valueId, "type_id", typeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reactions")
    public List<Map<String, Object>> reactions() {
        return jdbcTemplate.queryForList(
                "SELECT id, uuid, name, description, weighting FROM " + SCHEMA + "reactions ORDER BY weighting DESC, name");
    }

    @PostMapping("/reactions")
    public ResponseEntity<Map<String, Object>> addReaction(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireAdmin(authentication);
        String name = requiredText(request, "name", 100);
        String description = optionalText(request, "description", 10_000);
        int weighting = optionalInteger(request, "weighting", 1);
        if (weighting < 0) {
            throw badRequest("weighting must not be negative.");
        }
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "reactions (name, description, weighting) VALUES (?, ?, ?) RETURNING id, uuid, name, description, weighting",
                name, description, weighting));
    }

    @PutMapping("/reactions/{reactionId}")
    public Map<String, Object> updateReaction(
            @PathVariable int reactionId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireAdmin(authentication);
        String name = requiredText(request, "name", 100);
        String description = optionalText(request, "description", 10_000);
        int weighting = optionalInteger(request, "weighting", 1);
        if (weighting < 0) {
            throw badRequest("weighting must not be negative.");
        }
        return updateReturning(
                "UPDATE " + SCHEMA + "reactions SET name = ?, description = ?, weighting = ? WHERE id = ? "
                        + "RETURNING id, uuid, name, description, weighting",
                name, description, weighting, positiveId(reactionId));
    }

    @DeleteMapping("/reactions/{reactionId}")
    public ResponseEntity<Void> deleteReaction(
            @PathVariable int reactionId,
            Authentication authentication) {
        requireAdmin(authentication);
        deleteById("reactions", positiveId(reactionId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recipes")
    public List<Map<String, Object>> recipes(Authentication authentication) {
        Integer profileId = optionalProfileId(authentication);
        if (profileId == null) {
            return jdbcTemplate.queryForList(
                    "SELECT id, uuid, created_by_profile_id, title, description, time_to_cook, preparation_time, is_public, created_at "
                            + "FROM " + SCHEMA + "recipes WHERE is_public = TRUE ORDER BY created_at DESC");
        }
        return jdbcTemplate.queryForList(
                "SELECT id, uuid, created_by_profile_id, title, description, time_to_cook, preparation_time, is_public, created_at "
                        + "FROM " + SCHEMA + "recipes WHERE is_public = TRUE OR created_by_profile_id = ? ORDER BY created_at DESC",
                profileId);
    }

    @GetMapping("/recipes/{recipeId}")
    public Map<String, Object> recipe(@PathVariable int recipeId, Authentication authentication) {
        return readableRecipe(recipeId, optionalProfileId(authentication));
    }

    @PostMapping("/recipes")
    public ResponseEntity<Map<String, Object>> addRecipe(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        String title = requiredText(request, "title", 500);
        String description = optionalText(request, "description", 50_000);
        Double timeToCook = optionalPositiveDouble(request, "timeToCook");
        Double preparationTime = optionalPositiveDouble(request, "preparationTime");
        boolean isPublic = optionalBoolean(request, "isPublic", true);
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "recipes (created_by_profile_id, title, description, time_to_cook, preparation_time, is_public) "
                        + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id, uuid, created_by_profile_id, title, description, time_to_cook, preparation_time, is_public, created_at",
                profileId, title, description, timeToCook, preparationTime, isPublic));
    }

    @PutMapping("/recipes/{recipeId}")
    public Map<String, Object> updateRecipe(
            @PathVariable int recipeId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        String title = requiredText(request, "title", 500);
        String description = optionalText(request, "description", 50_000);
        Double timeToCook = optionalPositiveDouble(request, "timeToCook");
        Double preparationTime = optionalPositiveDouble(request, "preparationTime");
        boolean isPublic = optionalBoolean(request, "isPublic", true);
        return updateReturning(
                "UPDATE " + SCHEMA + "recipes SET title = ?, description = ?, time_to_cook = ?, "
                        + "preparation_time = ?, is_public = ? WHERE id = ? "
                        + "RETURNING id, uuid, created_by_profile_id, title, description, time_to_cook, "
                        + "preparation_time, is_public, created_at",
                title, description, timeToCook, preparationTime, isPublic, positiveId(recipeId));
    }

    @DeleteMapping("/recipes/{recipeId}")
    @Transactional
    public ResponseEntity<Void> deleteRecipe(
            @PathVariable int recipeId,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        int id = positiveId(recipeId);
        jdbcTemplate.update("DELETE FROM " + SCHEMA + "recipe_ingredients WHERE recipe_id = ?", id);
        jdbcTemplate.update("DELETE FROM " + SCHEMA + "recipe_steps WHERE recipe_id = ?", id);
        jdbcTemplate.update("DELETE FROM " + SCHEMA + "recipe_photos WHERE recipe_id = ?", id);
        jdbcTemplate.update("DELETE FROM " + SCHEMA + "recipe_comments WHERE recipe_id = ?", id);
        jdbcTemplate.update("DELETE FROM " + SCHEMA + "recipe_reactions WHERE recipe_id = ?", id);
        deleteById("recipes", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recipes/{recipeId}/ingredients")
    public List<Map<String, Object>> recipeIngredients(
            @PathVariable int recipeId,
            Authentication authentication) {
        readableRecipe(recipeId, optionalProfileId(authentication));
        return jdbcTemplate.queryForList(
                "SELECT ri.id, ri.uuid, i.id AS ingredient_id, i.uuid AS ingredient_uuid, i.name, i.description "
                        + "FROM " + SCHEMA + "recipe_ingredients ri JOIN " + SCHEMA + "ingredients i ON i.id = ri.ingredient_id "
                        + "WHERE ri.recipe_id = ? ORDER BY i.name",
                positiveId(recipeId));
    }

    @PostMapping("/recipes/{recipeId}/ingredients")
    public ResponseEntity<Map<String, Object>> addRecipeIngredient(
            @PathVariable int recipeId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        int ingredientId = requiredId(request, "ingredientId");
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "recipe_ingredients (recipe_id, ingredient_id) VALUES (?, ?) "
                        + "RETURNING id, uuid, recipe_id, ingredient_id",
                positiveId(recipeId), ingredientId));
    }

    @DeleteMapping("/recipes/{recipeId}/ingredients/{ingredientId}")
    public ResponseEntity<Void> deleteRecipeIngredient(
            @PathVariable int recipeId,
            @PathVariable int ingredientId,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        int deleted = jdbcTemplate.update(
                "DELETE FROM " + SCHEMA + "recipe_ingredients WHERE recipe_id = ? AND ingredient_id = ?",
                positiveId(recipeId), positiveId(ingredientId));
        if (deleted == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe ingredient not found.");
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recipes/{recipeId}/steps")
    public List<Map<String, Object>> recipeSteps(
            @PathVariable int recipeId,
            Authentication authentication) {
        readableRecipe(recipeId, optionalProfileId(authentication));
        return jdbcTemplate.queryForList(
                "SELECT id, uuid, recipe_id, instruction, order_id FROM " + SCHEMA
                        + "recipe_steps WHERE recipe_id = ? ORDER BY order_id",
                positiveId(recipeId));
    }

    @PostMapping("/recipes/{recipeId}/steps")
    public ResponseEntity<Map<String, Object>> addRecipeStep(
            @PathVariable int recipeId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        String instruction = requiredText(request, "instruction", 20_000);
        int orderId = requiredId(request, "orderId");
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "recipe_steps (recipe_id, instruction, order_id) VALUES (?, ?, ?) "
                        + "RETURNING id, uuid, recipe_id, instruction, order_id",
                positiveId(recipeId), instruction, orderId));
    }

    @PutMapping("/recipes/{recipeId}/steps/{stepId}")
    public Map<String, Object> updateRecipeStep(
            @PathVariable int recipeId,
            @PathVariable int stepId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        String instruction = requiredText(request, "instruction", 20_000);
        int orderId = requiredId(request, "orderId");
        return updateReturning(
                "UPDATE " + SCHEMA + "recipe_steps SET instruction = ?, order_id = ? "
                        + "WHERE id = ? AND recipe_id = ? "
                        + "RETURNING id, uuid, recipe_id, instruction, order_id",
                instruction, orderId, positiveId(stepId), positiveId(recipeId));
    }

    @DeleteMapping("/recipes/{recipeId}/steps/{stepId}")
    public ResponseEntity<Void> deleteRecipeStep(
            @PathVariable int recipeId,
            @PathVariable int stepId,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        deleteMatchingById("recipe_steps", stepId, "recipe_id", recipeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recipes/{recipeId}/photos")
    public List<Map<String, Object>> recipePhotos(
            @PathVariable int recipeId,
            Authentication authentication) {
        readableRecipe(recipeId, optionalProfileId(authentication));
        return jdbcTemplate.queryForList(
                "SELECT id, uuid, recipe_id, image_data, order_id, created_at FROM " + SCHEMA
                        + "recipe_photos WHERE recipe_id = ? ORDER BY order_id",
                positiveId(recipeId));
    }

    @PostMapping("/recipes/{recipeId}/photos")
    public ResponseEntity<Map<String, Object>> addRecipePhoto(
            @PathVariable int recipeId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        String encodedImage = requiredText(request, "imageData", 7_000_000);
        byte[] image;
        try {
            image = Base64.getDecoder().decode(encodedImage);
        } catch (IllegalArgumentException exception) {
            throw badRequest("imageData must be valid Base64.");
        }
        if (image.length == 0 || image.length > 5_000_000) {
            throw badRequest("Image data must be between 1 byte and 5 MB.");
        }
        int orderId = requiredId(request, "orderId");
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "recipe_photos (recipe_id, image_data, order_id) VALUES (?, ?, ?) "
                        + "RETURNING id, uuid, recipe_id, image_data, order_id, created_at",
                positiveId(recipeId), image, orderId));
    }

    @PutMapping("/recipes/{recipeId}/photos/{photoId}")
    public Map<String, Object> updateRecipePhoto(
            @PathVariable int recipeId,
            @PathVariable int photoId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        byte[] image = requiredBase64(request, "imageData", 5_000_000);
        int orderId = requiredId(request, "orderId");
        return updateReturning(
                "UPDATE " + SCHEMA + "recipe_photos SET image_data = ?, order_id = ? "
                        + "WHERE id = ? AND recipe_id = ? "
                        + "RETURNING id, uuid, recipe_id, image_data, order_id, created_at",
                image, orderId, positiveId(photoId), positiveId(recipeId));
    }

    @DeleteMapping("/recipes/{recipeId}/photos/{photoId}")
    public ResponseEntity<Void> deleteRecipePhoto(
            @PathVariable int recipeId,
            @PathVariable int photoId,
            Authentication authentication) {
        requireRecipeOwner(recipeId, requireProfileId(authentication));
        deleteMatchingById("recipe_photos", photoId, "recipe_id", recipeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recipes/{recipeId}/comments")
    public List<Map<String, Object>> recipeComments(
            @PathVariable int recipeId,
            Authentication authentication) {
        readableRecipe(recipeId, optionalProfileId(authentication));
        return jdbcTemplate.queryForList(
                "SELECT id, uuid, recipe_id, created_by_profile_id, value, is_pinned, created_at, last_modified "
                        + "FROM " + SCHEMA + "recipe_comments WHERE recipe_id = ? ORDER BY created_at",
                positiveId(recipeId));
    }

    @PostMapping("/recipes/{recipeId}/comments")
    public ResponseEntity<Map<String, Object>> addRecipeComment(
            @PathVariable int recipeId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        readableRecipe(recipeId, profileId);
        String value = requiredText(request, "value", 10_000);
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "recipe_comments (recipe_id, created_by_profile_id, value) VALUES (?, ?, ?) "
                        + "RETURNING id, uuid, recipe_id, created_by_profile_id, value, is_pinned, created_at, last_modified",
                positiveId(recipeId), profileId, value));
    }

    @PutMapping("/recipes/{recipeId}/comments/{commentId}")
    public Map<String, Object> updateRecipeComment(
            @PathVariable int recipeId,
            @PathVariable int commentId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        readableRecipe(recipeId, profileId);
        requireCommentAuthor(commentId, recipeId, profileId);
        String value = requiredText(request, "value", 10_000);
        return updateReturning(
                "UPDATE " + SCHEMA + "recipe_comments SET value = ?, last_modified = CURRENT_TIMESTAMP "
                        + "WHERE id = ? AND recipe_id = ? AND created_by_profile_id = ? "
                        + "RETURNING id, uuid, recipe_id, created_by_profile_id, value, is_pinned, created_at, last_modified",
                value, positiveId(commentId), positiveId(recipeId), profileId);
    }

    @DeleteMapping("/recipes/{recipeId}/comments/{commentId}")
    public ResponseEntity<Void> deleteRecipeComment(
            @PathVariable int recipeId,
            @PathVariable int commentId,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        requireCommentAuthorOrRecipeOwner(commentId, recipeId, profileId);
        deleteMatchingById("recipe_comments", commentId, "recipe_id", recipeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/recipes/{recipeId}/reactions")
    public List<Map<String, Object>> recipeReactions(
            @PathVariable int recipeId,
            Authentication authentication) {
        readableRecipe(recipeId, optionalProfileId(authentication));
        return jdbcTemplate.queryForList(
                "SELECT rr.id, rr.uuid, rr.recipe_id, rr.profile_id, rr.reaction_id, r.name, r.weighting "
                        + "FROM " + SCHEMA + "recipe_reactions rr JOIN " + SCHEMA + "reactions r ON r.id = rr.reaction_id "
                        + "WHERE rr.recipe_id = ? ORDER BY r.weighting DESC",
                positiveId(recipeId));
    }

    @PostMapping("/recipes/{recipeId}/reactions")
    public ResponseEntity<Map<String, Object>> addRecipeReaction(
            @PathVariable int recipeId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        readableRecipe(recipeId, profileId);
        int reactionId = requiredId(request, "reactionId");
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "recipe_reactions (recipe_id, profile_id, reaction_id) VALUES (?, ?, ?) "
                        + "RETURNING id, uuid, recipe_id, profile_id, reaction_id",
                positiveId(recipeId), profileId, reactionId));
    }

    @PutMapping("/recipes/{recipeId}/reactions")
    public Map<String, Object> updateRecipeReaction(
            @PathVariable int recipeId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        readableRecipe(recipeId, profileId);
        int reactionId = requiredId(request, "reactionId");
        return updateReturning(
                "UPDATE " + SCHEMA + "recipe_reactions SET reaction_id = ? "
                        + "WHERE recipe_id = ? AND profile_id = ? "
                        + "RETURNING id, uuid, recipe_id, profile_id, reaction_id",
                reactionId, positiveId(recipeId), profileId);
    }

    @DeleteMapping("/recipes/{recipeId}/reactions")
    public ResponseEntity<Void> deleteRecipeReaction(
            @PathVariable int recipeId,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        readableRecipe(recipeId, profileId);
        int deleted = jdbcTemplate.update(
                "DELETE FROM " + SCHEMA + "recipe_reactions WHERE recipe_id = ? AND profile_id = ?",
                positiveId(recipeId), profileId);
        if (deleted == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reaction not found.");
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/profile")
    public Map<String, Object> myProfile(Authentication authentication) {
        int profileId = requireProfileId(authentication);
        return jdbcTemplate.queryForMap(
                "SELECT id, uuid, first_name, surname, profile_picture_thumbnail, created_at "
                        + "FROM " + SCHEMA + "profiles WHERE id = ?",
                profileId);
    }

    @PostMapping("/me/profile")
    @Transactional
    public ResponseEntity<Map<String, Object>> createProfile(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        Users user = currentUser(authentication);
        if (user.getProfileId() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A profile already exists for this account.");
        }
        String firstName = requiredText(request, "firstName", 100);
        String surname = requiredText(request, "surname", 100);
        byte[] thumbnail = optionalBase64(request, "profilePictureThumbnail", 2_000_000);
        Map<String, Object> profile = jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "profiles (first_name, surname, profile_picture_thumbnail) VALUES (?, ?, ?) "
                        + "RETURNING id, uuid, first_name, surname, profile_picture_thumbnail, created_at",
                firstName, surname, thumbnail);
        int profileId = ((Number) profile.get("id")).intValue();
        jdbcTemplate.update("UPDATE " + SCHEMA + "users SET profile_id = ? WHERE id = ?", profileId, user.getId());
        return created(profile);
    }

    @PutMapping("/me/profile")
    public Map<String, Object> updateProfile(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        String firstName = requiredText(request, "firstName", 100);
        String surname = requiredText(request, "surname", 100);
        byte[] thumbnail = optionalBase64(request, "profilePictureThumbnail", 2_000_000);
        return updateReturning(
                "UPDATE " + SCHEMA + "profiles SET first_name = ?, surname = ?, "
                        + "profile_picture_thumbnail = ? WHERE id = ? "
                        + "RETURNING id, uuid, first_name, surname, profile_picture_thumbnail, created_at",
                firstName, surname, thumbnail, profileId);
    }

    @DeleteMapping("/me/profile")
    @Transactional
    public ResponseEntity<Void> deleteProfile(Authentication authentication) {
        Users user = currentUser(authentication);
        int profileId = requireProfileId(authentication);
        jdbcTemplate.update("UPDATE " + SCHEMA + "users SET profile_id = NULL WHERE id = ?", user.getId());
        deleteById("profiles", profileId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/preferences")
    public List<Map<String, Object>> myPreferences(Authentication authentication) {
        int profileId = requireProfileId(authentication);
        return jdbcTemplate.queryForList(
                "SELECT pp.id, pp.uuid, pt.id AS preference_type_id, pt.name AS type_name, "
                        + "pv.id AS preference_value_id, pv.value "
                        + "FROM " + SCHEMA + "profile_preferences pp "
                        + "JOIN " + SCHEMA + "preference_types pt ON pt.id = pp.preference_type_id "
                        + "JOIN " + SCHEMA + "preference_values pv ON pv.id = pp.preference_value_id "
                        + "WHERE pp.profile_id = ? ORDER BY pt.name",
                profileId);
    }

    @PostMapping("/me/preferences")
    public ResponseEntity<Map<String, Object>> addMyPreference(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        int typeId = requiredId(request, "preferenceTypeId");
        int valueId = requiredId(request, "preferenceValueId");
        requirePreferenceValueMatchesType(typeId, valueId);
        return created(jdbcTemplate.queryForMap(
                "INSERT INTO " + SCHEMA + "profile_preferences (profile_id, preference_type_id, preference_value_id) "
                        + "VALUES (?, ?, ?) RETURNING id, uuid, profile_id, preference_type_id, preference_value_id",
                profileId, typeId, valueId));
    }

    @PutMapping("/me/preferences/{preferenceId}")
    public Map<String, Object> updateMyPreference(
            @PathVariable int preferenceId,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        int profileId = requireProfileId(authentication);
        int typeId = requiredId(request, "preferenceTypeId");
        int valueId = requiredId(request, "preferenceValueId");
        requirePreferenceValueMatchesType(typeId, valueId);
        return updateReturning(
                "UPDATE " + SCHEMA + "profile_preferences SET preference_type_id = ?, preference_value_id = ? "
                        + "WHERE id = ? AND profile_id = ? "
                        + "RETURNING id, uuid, profile_id, preference_type_id, preference_value_id",
                typeId, valueId, positiveId(preferenceId), profileId);
    }

    @DeleteMapping("/me/preferences/{preferenceId}")
    public ResponseEntity<Void> deleteMyPreference(
            @PathVariable int preferenceId,
            Authentication authentication) {
        deleteMatchingById(
                "profile_preferences", preferenceId, "profile_id", requireProfileId(authentication));
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> readableRecipe(int recipeId, Integer profileId) {
        positiveId(recipeId);
        List<Map<String, Object>> rows;
        if (profileId == null) {
            rows = jdbcTemplate.queryForList(
                    "SELECT id, uuid, created_by_profile_id, title, description, time_to_cook, preparation_time, is_public, created_at "
                            + "FROM " + SCHEMA + "recipes WHERE id = ? AND is_public = TRUE",
                    recipeId);
        } else {
            rows = jdbcTemplate.queryForList(
                    "SELECT id, uuid, created_by_profile_id, title, description, time_to_cook, preparation_time, is_public, created_at "
                            + "FROM " + SCHEMA + "recipes WHERE id = ? AND (is_public = TRUE OR created_by_profile_id = ?)",
                    recipeId, profileId);
        }
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found.");
        }
        return rows.get(0);
    }

    private void requireRecipeOwner(int recipeId, int profileId) {
        Integer ownerId = jdbcTemplate.query(
                "SELECT created_by_profile_id FROM " + SCHEMA + "recipes WHERE id = ?",
                resultSet -> resultSet.next() ? resultSet.getInt(1) : null,
                positiveId(recipeId));
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found.");
        }
        if (ownerId != profileId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the recipe owner can change it.");
        }
    }

    private void requireCommentAuthor(int commentId, int recipeId, int profileId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT created_by_profile_id FROM " + SCHEMA
                        + "recipe_comments WHERE id = ? AND recipe_id = ?",
                positiveId(commentId), positiveId(recipeId));
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found.");
        }
        int authorProfileId = ((Number) rows.get(0).get("created_by_profile_id")).intValue();
        if (authorProfileId != profileId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the comment author can update it.");
        }
    }

    private void requireCommentAuthorOrRecipeOwner(int commentId, int recipeId, int profileId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT c.created_by_profile_id, r.created_by_profile_id AS recipe_owner_profile_id "
                        + "FROM " + SCHEMA + "recipe_comments c JOIN " + SCHEMA
                        + "recipes r ON r.id = c.recipe_id WHERE c.id = ? AND c.recipe_id = ?",
                positiveId(commentId), positiveId(recipeId));
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found.");
        }
        Map<String, Object> row = rows.get(0);
        int authorProfileId = ((Number) row.get("created_by_profile_id")).intValue();
        int recipeOwnerProfileId = ((Number) row.get("recipe_owner_profile_id")).intValue();
        if (authorProfileId != profileId && recipeOwnerProfileId != profileId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only the comment author or recipe owner can delete it.");
        }
    }

    private void requirePreferenceValueMatchesType(int typeId, int valueId) {
        Integer matching = jdbcTemplate.query(
                "SELECT id FROM " + SCHEMA + "preference_values WHERE id = ? AND type_id = ?",
                resultSet -> resultSet.next() ? resultSet.getInt(1) : null,
                positiveId(valueId), positiveId(typeId));
        if (matching == null) {
            throw badRequest("The preference value does not belong to the selected type.");
        }
    }

    private Map<String, Object> updateReturning(String sql, Object... parameters) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, parameters);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found.");
        }
        return rows.get(0);
    }

    private void deleteById(String table, int id) {
        int deleted = jdbcTemplate.update("DELETE FROM " + SCHEMA + table + " WHERE id = ?", id);
        if (deleted == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found.");
        }
    }

    private void deleteMatchingById(String table, int id, String matchColumn, int matchValue) {
        int deleted = jdbcTemplate.update(
                "DELETE FROM " + SCHEMA + table + " WHERE id = ? AND " + matchColumn + " = ?",
                positiveId(id), positiveId(matchValue));
        if (deleted == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found.");
        }
    }

    private void requireAdmin(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities().stream()
                .noneMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access is required.");
        }
    }

    private int requireProfileId(Authentication authentication) {
        Integer profileId = optionalProfileId(authentication);
        if (profileId == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Create a profile before using this feature.");
        }
        return profileId;
    }

    private Integer optionalProfileId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return currentUser(authentication).getProfileId();
    }

    private Users currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in is required.");
        }
        return usersRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found."));
    }

    private byte[] optionalBase64(Map<String, Object> request, String field, int maximumBytes) {
        String value = optionalText(request, field, (maximumBytes * 4 / 3) + 8);
        if (value == null) {
            return null;
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(value);
            if (decoded.length == 0 || decoded.length > maximumBytes) {
                throw badRequest(field + " must be between 1 byte and " + maximumBytes + " bytes.");
            }
            return decoded;
        } catch (IllegalArgumentException exception) {
            throw badRequest(field + " must be valid Base64.");
        }
    }

    private byte[] requiredBase64(Map<String, Object> request, String field, int maximumBytes) {
        String encoded = requiredText(request, field, (maximumBytes * 4 / 3) + 8);
        try {
            byte[] decoded = Base64.getDecoder().decode(encoded);
            if (decoded.length == 0 || decoded.length > maximumBytes) {
                throw badRequest(field + " must be between 1 byte and " + maximumBytes + " bytes.");
            }
            return decoded;
        } catch (IllegalArgumentException exception) {
            throw badRequest(field + " must be valid Base64.");
        }
    }

    private static int requiredId(Map<String, Object> request, String field) {
        Object value = request.get(field);
        if (!(value instanceof Number number)) {
            throw badRequest(field + " must be a positive integer.");
        }
        return positiveId(number.intValue());
    }

    private static int positiveId(int value) {
        if (value <= 0) {
            throw badRequest("IDs and order values must be positive integers.");
        }
        return value;
    }

    private static int optionalInteger(Map<String, Object> request, String field, int defaultValue) {
        Object value = request.get(field);
        if (value == null) {
            return defaultValue;
        }
        if (!(value instanceof Number number)) {
            throw badRequest(field + " must be an integer.");
        }
        return number.intValue();
    }

    private static Double optionalPositiveDouble(Map<String, Object> request, String field) {
        Object value = request.get(field);
        if (value == null) {
            return null;
        }
        if (!(value instanceof Number number) || number.doubleValue() < 0) {
            throw badRequest(field + " must be a non-negative number.");
        }
        return number.doubleValue();
    }

    private static boolean optionalBoolean(Map<String, Object> request, String field, boolean defaultValue) {
        Object value = request.get(field);
        if (value == null) {
            return defaultValue;
        }
        if (!(value instanceof Boolean result)) {
            throw badRequest(field + " must be true or false.");
        }
        return result;
    }

    private static String requiredText(Map<String, Object> request, String field, int maxLength) {
        String value = optionalText(request, field, maxLength);
        if (value == null || value.isBlank()) {
            throw badRequest(field + " is required.");
        }
        return value.trim();
    }

    private static String optionalText(Map<String, Object> request, String field, int maxLength) {
        Object value = request.get(field);
        if (value == null) {
            return null;
        }
        if (!(value instanceof String text)) {
            throw badRequest(field + " must be text.");
        }
        if (text.length() > maxLength) {
            throw badRequest(field + " is too long.");
        }
        return text;
    }

    private static ResponseEntity<Map<String, Object>> created(Map<String, Object> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
