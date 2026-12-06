Test Data Mode Pattern for Spring Boot Controllers & Services
Purpose

Use this pattern across backend controllers and services so a frontend application can test full request/response flows—including reads and updates—against realistic fake data without requiring database records or finished production business logic.
Core Architecture

    Controllers stay thin and data-agnostic. They validate authentication and inputs, then delegate to a service interface.

    Every domain exposes a service interface. Both the real implementation and the test/mock implementation implement the same interface.

    Configuration toggles the active implementation. A single boolean property (app.test-data.enabled) switches between test data mode and real mode.

    Real mode is the default. If the test flag is omitted or false, the production service runs.

    Fake state can be stateful or stateless. Keep in-memory state per session/user if UI edits (POST/PUT/PATCH/DELETE) should persist during testing, or return static fixtures for read-only views.

Standard Implementation Pattern
1. Configuration Property

Add the flag to src/main/resources/application.properties (or application.yml):
Properties

# Set to true to return fake/test data for frontend integration testing
app.test-data.enabled=false

To enable test mode locally without editing files, pass it on startup:
Bash

./mvnw spring-boot:run -Dspring-boot.run.arguments="--app.test-data.enabled=true"

2. Service Interface

Create an interface for each resource/domain in *.service:
Java

package org.example.<app>.service;

import java.util.List;
import java.util.UUID;

public interface <Domain>Service {
List<<SummaryDto>> list(UUID currentUserId);
<DetailDto> getById(UUID currentUserId, UUID id);
<DetailDto> create(UUID currentUserId, <CreateRequest> request);
<DetailDto> update(UUID currentUserId, UUID id, <UpdateRequest> request);
void delete(UUID currentUserId, UUID id);
}

    Adjust method signatures to match the actual operations and DTOs of each feature.

3. Fake / Test Data Service Implementation

Annotate the mock service with @Service and @ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true").
Java

package org.example.<app>.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class Mock<Domain>Service implements <Domain>Service {

    // Optional in-memory store keyed by user/entity ID so mutations appear in subsequent GETs
    private final Map<UUID, <DetailDto>> store = new ConcurrentHashMap<>();

    public Mock<Domain>Service() {
        seedTestData();
    }

    private void seedTestData() {
        UUID sampleId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        store.putIfAbsent(sampleId, new <DetailDto>(
                sampleId
                // Populate realistic fake fields here
        ));
    }

    @Override
    public List<<SummaryDto>> list(UUID currentUserId) {
        return new ArrayList<>(store.values()).stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Override
    public <DetailDto> getById(UUID currentUserId, UUID id) {
        <DetailDto> item = store.get(id);
        if (item == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "<Domain> not found");
        }
        return item;
    }

    @Override
    public <DetailDto> create(UUID currentUserId, <CreateRequest> request) {
        UUID newId = UUID.randomUUID();
        <DetailDto> created = new <DetailDto>(
                newId
                // Map request fields + fake defaults
        );
        store.put(newId, created);
        return created;
    }

    @Override
    public <DetailDto> update(UUID currentUserId, UUID id, <UpdateRequest> request) {
        <DetailDto> existing = getById(currentUserId, id);
        <DetailDto> updated = new <DetailDto>(
                existing.id()
                // Apply allowed updates, preserve immutable/untouched fields
        );
        store.put(id, updated);
        return updated;
    }

    @Override
    public void delete(UUID currentUserId, UUID id) {
        if (store.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "<Domain> not found");
        }
    }

    private <SummaryDto> toSummaryDto(<DetailDto> detail) {
        // Map detail DTO to summary DTO
        return null;
    }
}

4. Real Service Implementation

Annotate the production service with matchIfMissing = true so it is used whenever test data mode is off:
Java

package org.example.<app>.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
public class Real<Domain>Service implements <Domain>Service {
// Inject repositories, clients, storage services, etc., and implement real logic
}

5. Controller Pattern

Inject the interface (<Domain>Service), not a concrete class:
Java

package org.example.<app>.controllers;

import org.example.<app>.service.<Domain>Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/<resource>")
public class <Domain>Controller {

    private final <Domain>Service service;

    public <Domain>Controller(<Domain>Service service) {
        this.service = service;
    }

    @GetMapping
    public List<<SummaryDto>> list(@RequestAttribute(name = "currentUserId", required = false) UUID currentUserId) {
        requireAuthenticated(currentUserId);
        return service.list(currentUserId);
    }

    @GetMapping("/{id}")
    public <DetailDto> getById(
            @PathVariable UUID id,
            @RequestAttribute(name = "currentUserId", required = false) UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return service.getById(currentUserId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public <DetailDto> create(
            @RequestBody <CreateRequest> request,
            @RequestAttribute(name = "currentUserId", required = false) UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return service.create(currentUserId, request);
    }

    private void requireAuthenticated(UUID currentUserId) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}

Team Checklist for New Endpoints

    [ ] Defined a <Domain>Service interface matching the controller's needs.

    [ ] Created Mock<Domain>Service with @ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true").

    [ ] Created Real<Domain>Service with @ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true).

    [ ] Injected <Domain>Service into <Domain>Controller (no direct repository or mock calls inside the controller).

    [ ] Returned realistic DTO shapes and HTTP status codes (200, 201, 204, 400, 404) from Mock<Domain>Service so frontend error and success states can both be tested.

    [ ] Ensured test mode is never enabled by default in production configuration.