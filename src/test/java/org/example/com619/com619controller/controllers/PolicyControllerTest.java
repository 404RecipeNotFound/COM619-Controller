package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.dto.policy.PolicyDocumentDto;
import org.example.com619.com619controller.service.PolicyDocumentServiceInterface;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PolicyControllerTest {

    private static final PolicyDocumentDto PRIVACY_POLICY =
            new PolicyDocumentDto("privacy-policy", "# Privacy Policy");
    private static final PolicyDocumentDto TERMS_OF_USE =
            new PolicyDocumentDto("terms-of-use", "# Terms of Use");

    private final PolicyController policyController = new PolicyController(new StubPolicyDocumentService());

    @Test
    void returnsPrivacyPolicy() {
        assertEquals(PRIVACY_POLICY, policyController.getPrivacyPolicy());
    }

    @Test
    void returnsTermsOfUse() {
        assertEquals(TERMS_OF_USE, policyController.getTermsOfUse());
    }

    private static class StubPolicyDocumentService implements PolicyDocumentServiceInterface {

        @Override
        public PolicyDocumentDto getPrivacyPolicy() {
            return PRIVACY_POLICY;
        }

        @Override
        public PolicyDocumentDto getTermsOfUse() {
            return TERMS_OF_USE;
        }
    }
}
