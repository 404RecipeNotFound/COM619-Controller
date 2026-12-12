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
    private static final PolicyDocumentDto ILLEGAL_CONTENT_RISK_ASSESSMENT =
            new PolicyDocumentDto("illegal-content-risk-assessment", "# Illegal Content Risk Assessment");
    private static final PolicyDocumentDto CHILDRENS_ACCESS_ASSESSMENT =
            new PolicyDocumentDto("childrens-access-assessment", "# Children's Access Assessment");
    private static final PolicyDocumentDto CHILDRENS_RISK_ASSESSMENT =
            new PolicyDocumentDto("childrens-risk-assessment", "# Children's Risk Assessment");

    private final PolicyController policyController = new PolicyController(new StubPolicyDocumentService());

    @Test
    void returnsPrivacyPolicy() {
        assertEquals(PRIVACY_POLICY, policyController.getPrivacyPolicy());
    }

    @Test
    void returnsTermsOfUse() {
        assertEquals(TERMS_OF_USE, policyController.getTermsOfUse());
    }

    @Test
    void returnsTheOnlineSafetyAssessments() {
        assertEquals(ILLEGAL_CONTENT_RISK_ASSESSMENT, policyController.getIllegalContentRiskAssessment());
        assertEquals(CHILDRENS_ACCESS_ASSESSMENT, policyController.getChildrensAccessAssessment());
        assertEquals(CHILDRENS_RISK_ASSESSMENT, policyController.getChildrensRiskAssessment());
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

        @Override
        public PolicyDocumentDto getIllegalContentRiskAssessment() {
            return ILLEGAL_CONTENT_RISK_ASSESSMENT;
        }

        @Override
        public PolicyDocumentDto getChildrensAccessAssessment() {
            return CHILDRENS_ACCESS_ASSESSMENT;
        }

        @Override
        public PolicyDocumentDto getChildrensRiskAssessment() {
            return CHILDRENS_RISK_ASSESSMENT;
        }
    }
}
