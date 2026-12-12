package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.dto.policy.PolicyDocumentDto;
import org.example.com619.com619controller.service.PolicyDocumentServiceInterface;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves the public policy documents (Markdown) for the frontend to render.
 * Public: no authentication required.
 */
@RestController
@RequestMapping("/policies")
public class PolicyController {

    private final PolicyDocumentServiceInterface policyDocumentService;

    public PolicyController(PolicyDocumentServiceInterface policyDocumentService) {
        this.policyDocumentService = policyDocumentService;
    }

    /**
     * Returns the published privacy policy.
     *
     * @return the privacy policy as Markdown
     */
    @GetMapping("/privacy-policy")
    public PolicyDocumentDto getPrivacyPolicy() {
        return policyDocumentService.getPrivacyPolicy();
    }

    /**
     * Returns the published terms of use.
     *
     * @return the terms of use as Markdown
     */
    @GetMapping("/terms-of-use")
    public PolicyDocumentDto getTermsOfUse() {
        return policyDocumentService.getTermsOfUse();
    }

    /**
     * Returns the published Online Safety Act illegal content risk assessment.
     *
     * @return the assessment as Markdown, or {@code 404} until it has been published
     */
    @GetMapping("/illegal-content-risk-assessment")
    public PolicyDocumentDto getIllegalContentRiskAssessment() {
        return policyDocumentService.getIllegalContentRiskAssessment();
    }

    /**
     * Returns the published Online Safety Act children's access assessment.
     *
     * @return the assessment as Markdown, or {@code 404} until it has been published
     */
    @GetMapping("/childrens-access-assessment")
    public PolicyDocumentDto getChildrensAccessAssessment() {
        return policyDocumentService.getChildrensAccessAssessment();
    }

    /**
     * Returns the published Online Safety Act children's risk assessment.
     *
     * @return the assessment as Markdown, or {@code 404} until it has been published
     */
    @GetMapping("/childrens-risk-assessment")
    public PolicyDocumentDto getChildrensRiskAssessment() {
        return policyDocumentService.getChildrensRiskAssessment();
    }
}
