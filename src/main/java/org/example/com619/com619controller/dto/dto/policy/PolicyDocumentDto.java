package org.example.com619.com619controller.dto.dto.policy;

/**
 * A public policy document for the frontend to render.
 *
 * @param name    kebab-case identifier of the document (e.g. {@code privacy-policy})
 * @param content the document body as Markdown
 */
public record PolicyDocumentDto(
        String name,
        String content
) {
}
