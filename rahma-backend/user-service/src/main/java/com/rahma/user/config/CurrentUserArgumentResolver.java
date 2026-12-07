package com.rahma.user.config;

import com.rahma.common.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.UUID;

/**
 * Injects a CurrentUser parameter into controller methods.
 * Reads the gateway-injected headers (X-User-Id / X-User-Role / X-Org-Id).
 * If no X-User-Id header → returns null (controller decides to reject).
 */
@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(CurrentUser.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter,
                                   ModelAndViewContainer mavContainer,
                                   NativeWebRequest webRequest,
                                   WebDataBinderFactory binderFactory) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (request == null) return null;

        String userId = request.getHeader("X-User-Id");
        String role = request.getHeader("X-User-Role");
        String orgId = request.getHeader("X-Org-Id");

        if (userId == null || userId.isBlank()) {
            return null;
        }

        UUID userUuid;
        try {
            userUuid = UUID.fromString(userId);
        } catch (IllegalArgumentException e) {
            return null;
        }

        UUID orgUuid = (orgId == null || orgId.isBlank()) ? null : UUID.fromString(orgId);
        return new CurrentUser(userUuid, role, orgUuid);
    }
}