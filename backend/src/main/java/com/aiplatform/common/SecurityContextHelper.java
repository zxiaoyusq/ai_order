package com.aiplatform.common;

public final class SecurityContextHelper {

    private SecurityContextHelper() {}

    public static AuthUser current() {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthUser u)) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return u;
    }

    public static Long currentUserId() {
        return current().userId();
    }

    public static String currentRole() {
        return current().role();
    }

    public static void requireRole(String... roles) {
        String r = current().role();
        for (String x : roles) {
            if (x.equals(r)) return;
        }
        throw new BizException(ErrorCode.FORBIDDEN);
    }
}
