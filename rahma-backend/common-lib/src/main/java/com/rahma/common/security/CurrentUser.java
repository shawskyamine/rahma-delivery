package com.rahma.common.security;

import java.util.UUID;

/**
 * Injected by the API Gateway as headers:
 *   X-User-Id, X-User-Role, X-Org-Id (nullable)
 * Downstream services never validate JWTs — they trust the gateway.
 */
public record CurrentUser(UUID userId, String role, UUID orgId) {
    public boolean isAdmin() {
        return "ASSOCIATION_ADMIN".equals(role) || "PLATFORM_ADMIN".equals(role);
    }
}
