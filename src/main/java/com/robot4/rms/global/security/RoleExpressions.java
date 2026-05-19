package com.robot4.rms.global.security;

public final class RoleExpressions {

    private RoleExpressions() {
    }

    public static final String ADMIN =
            "hasAuthority('ROLE_ADMIN')";

    public static final String ADMIN_OR_MANAGEMENT =
            "hasAnyAuthority('ROLE_ADMIN', 'ROLE_MANAGEMENT_MANAGER')";

    public static final String ADMIN_OR_MANAGEMENT_OR_RENTAL =
            "hasAnyAuthority('ROLE_ADMIN', 'ROLE_MANAGEMENT_MANAGER', 'ROLE_RENTAL_MANAGER')";

    public static final String ADMIN_OR_MANAGEMENT_OR_CENTER =
            "hasAnyAuthority('ROLE_ADMIN', 'ROLE_MANAGEMENT_MANAGER', 'ROLE_CENTER_MANAGER')";

    public static final String NOT_VIEWER =
            "hasAnyAuthority('ROLE_ADMIN', 'ROLE_MANAGEMENT_MANAGER', 'ROLE_RENTAL_MANAGER', 'ROLE_CENTER_MANAGER')";
}