package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.policy.PolicyDocumentDto;

public interface PolicyDocumentServiceInterface {

    PolicyDocumentDto getPrivacyPolicy();

    PolicyDocumentDto getTermsOfUse();

    PolicyDocumentDto getIllegalContentRiskAssessment();

    PolicyDocumentDto getChildrensAccessAssessment();

    PolicyDocumentDto getChildrensRiskAssessment();
}
