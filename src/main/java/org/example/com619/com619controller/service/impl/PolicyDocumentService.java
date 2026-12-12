package org.example.com619.com619controller.service.impl;

import org.example.com619.com619controller.dto.dto.policy.PolicyDocumentDto;
import org.example.com619.com619controller.service.PolicyDocumentServiceInterface;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.example.com619.com619controller.policy.PolicyDocumentPolicy.*;

/**
 * Reads the public policy Markdown documents packaged from {@code docs/policies/public}.
 * <p>
 * The documents are static files rather than data, so there is no mock/live split: test and
 * live environments serve the same documents.
 */
@Service
public class PolicyDocumentService implements PolicyDocumentServiceInterface {

    private final ResourceLoader resourceLoader;

    public PolicyDocumentService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Override
    public PolicyDocumentDto getPrivacyPolicy() {
        return load(PRIVACY_POLICY_NAME, PRIVACY_POLICY_FILE);
    }

    @Override
    public PolicyDocumentDto getTermsOfUse() {
        return load(TERMS_OF_USE_NAME, TERMS_OF_USE_FILE);
    }

    @Override
    public PolicyDocumentDto getIllegalContentRiskAssessment() {
        return load(ILLEGAL_CONTENT_RISK_ASSESSMENT_NAME, ILLEGAL_CONTENT_RISK_ASSESSMENT_FILE);
    }

    @Override
    public PolicyDocumentDto getChildrensAccessAssessment() {
        return load(CHILDRENS_ACCESS_ASSESSMENT_NAME, CHILDRENS_ACCESS_ASSESSMENT_FILE);
    }

    @Override
    public PolicyDocumentDto getChildrensRiskAssessment() {
        return load(CHILDRENS_RISK_ASSESSMENT_NAME, CHILDRENS_RISK_ASSESSMENT_FILE);
    }

    private PolicyDocumentDto load(String name, String fileName) {
        Resource resource = resourceLoader.getResource(PUBLIC_POLICY_LOCATION + fileName);
        if (!resource.exists()) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Policy document '" + name + "' is missing from the build"
            );
        }

        String content;
        try (InputStream inputStream = resource.getInputStream()) {
            content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Policy document '" + name + "' could not be read",
                    exception
            );
        }

        // An empty master file means the policy has not been approved and published yet.
        if (content.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Policy document '" + name + "' has not been published yet"
            );
        }

        return new PolicyDocumentDto(name, content);
    }
}
