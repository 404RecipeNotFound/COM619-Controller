package org.example.com619.com619controller.service.impl;

import org.example.com619.com619controller.dto.dto.policy.PolicyDocumentDto;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PolicyDocumentServiceTest {

    private static final String BASE = "classpath:docs/policies/public/";

    @Test
    void returnsPrivacyPolicyMarkdown() {
        PolicyDocumentService service = serviceWith(Map.of(
                BASE + "privacy_policy_master.md", "# Privacy Policy\n\nText."
        ));

        assertEquals(
                new PolicyDocumentDto("privacy-policy", "# Privacy Policy\n\nText."),
                service.getPrivacyPolicy()
        );
    }

    @Test
    void returnsTermsOfUseMarkdown() {
        PolicyDocumentService service = serviceWith(Map.of(
                BASE + "terms_of_use_master.md", "# Terms of Use"
        ));

        assertEquals(new PolicyDocumentDto("terms-of-use", "# Terms of Use"), service.getTermsOfUse());
    }

    @Test
    void returnsTheOnlineSafetyAssessments() {
        PolicyDocumentService service = serviceWith(Map.of(
                BASE + "illegal_content_risk_assessment_master.md", "# Illegal",
                BASE + "childrens_access_assessment_master.md", "# Access",
                BASE + "childrens_risk_assessment_master.md", "# Children"
        ));

        assertEquals(new PolicyDocumentDto("illegal-content-risk-assessment", "# Illegal"),
                service.getIllegalContentRiskAssessment());
        assertEquals(new PolicyDocumentDto("childrens-access-assessment", "# Access"),
                service.getChildrensAccessAssessment());
        assertEquals(new PolicyDocumentDto("childrens-risk-assessment", "# Children"),
                service.getChildrensRiskAssessment());
    }

    @Test
    void blankDocumentIsNotFound() {
        PolicyDocumentService service = serviceWith(Map.of(
                BASE + "privacy_policy_master.md", " \n"
        ));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, service::getPrivacyPolicy);
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void missingDocumentIsServerError() {
        PolicyDocumentService service = serviceWith(Map.of());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, service::getTermsOfUse);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
    }

    @Test
    void unreadableDocumentIsServerError() {
        ResourceLoader loader = new DefaultResourceLoader() {
            @Override
            public Resource getResource(String location) {
                return new ByteArrayResource(new byte[0]) {
                    @Override
                    public InputStream getInputStream() throws IOException {
                        throw new IOException("disk error");
                    }
                };
            }
        };
        PolicyDocumentService service = new PolicyDocumentService(loader);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, service::getPrivacyPolicy);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
        assertInstanceOf(IOException.class, exception.getCause());
    }

    @Test
    void packagedDocumentsAreOnTheClasspath() {
        ResourceLoader loader = new DefaultResourceLoader();

        assertEquals(true, loader.getResource(BASE + "privacy_policy_master.md").exists());
        assertEquals(true, loader.getResource(BASE + "terms_of_use_master.md").exists());
        assertEquals(true, loader.getResource(BASE + "illegal_content_risk_assessment_master.md").exists());
        assertEquals(true, loader.getResource(BASE + "childrens_access_assessment_master.md").exists());
        assertEquals(true, loader.getResource(BASE + "childrens_risk_assessment_master.md").exists());
    }

    private static PolicyDocumentService serviceWith(Map<String, String> files) {
        ResourceLoader loader = new DefaultResourceLoader() {
            @Override
            public Resource getResource(String location) {
                String content = files.get(location);
                if (content == null) {
                    return new ByteArrayResource(new byte[0]) {
                        @Override
                        public boolean exists() {
                            return false;
                        }
                    };
                }
                return new ByteArrayResource(content.getBytes(StandardCharsets.UTF_8));
            }
        };
        return new PolicyDocumentService(loader);
    }
}
