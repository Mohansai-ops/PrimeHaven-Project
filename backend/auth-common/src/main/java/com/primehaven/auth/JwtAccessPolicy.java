package com.primehaven.auth;

public final class JwtAccessPolicy {

    private JwtAccessPolicy() {
    }

    public static boolean isAllowed(String service, String method, String path, String role) {
        if ("property-service".equals(service)
                && "GET".equals(method)
                && isAtOrBelow(path, "/api/properties")) {
            return true;
        }

        if ("ADMIN".equals(role)) {
            return isKnownServicePath(service, path);
        }

        return "USER".equals(role)
                && "POST".equals(method)
                && ("/api/inquiries".equals(path) || "/api/visits".equals(path));
    }

    public static String serviceForPath(String path) {
        if (isAtOrBelow(path, "/api/properties")) {
            return "property-service";
        }
        if (isAtOrBelow(path, "/api/inquiries")) {
            return "inquiry-service";
        }
        if (isAtOrBelow(path, "/api/visits")) {
            return "visit-service";
        }
        return null;
    }

    private static boolean isKnownServicePath(String service, String path) {
        return switch (service) {
            case "property-service" -> isAtOrBelow(path, "/api/properties");
            case "inquiry-service" -> isAtOrBelow(path, "/api/inquiries");
            case "visit-service" -> isAtOrBelow(path, "/api/visits");
            default -> false;
        };
    }

    private static boolean isAtOrBelow(String path, String basePath) {
        return path.equals(basePath) || path.startsWith(basePath + "/");
    }
}
