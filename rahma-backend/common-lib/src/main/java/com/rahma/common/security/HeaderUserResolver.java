package com.rahma.common.security;

import java.util.UUID;

public final class HeaderUserResolver {

    public static final String USER_ID_HEADER   = "X-User-Id";
    public static final String USER_ROLE_HEADER = "X-User-Role";
    public static final String ORG_ID_HEADER    = "X-Org-Id";

    private HeaderUserResolver() {}

    public static CurrentUser fromHeaders(String userId, String role, String orgId) {
        UUID userUuid = userId == null || userId.isBlank() ? null : UUID.fromString(userId);
        UUID orgUuid  = orgId  == null || orgId.isBlank()  ? null : UUID.fromString(orgId);
        return new CurrentUser(userUuid, role, orgUuid);
    }
}
