package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.Ingredients;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface IngredientsRepository extends JpaRepository<Ingredients, Long> {

    List<Ingredients> findByUuidIn(Collection<UUID> uuids);
}
