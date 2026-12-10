package com.example.airportManager.web;

/**
 * Shared base path for every versioned REST endpoint, so the version segment lives in
 * exactly one place instead of being copy-pasted into each controller's
 * {@code @RequestMapping} (and into {@code SecurityConfig}'s path rules, where it must
 * stay in sync).
 */
public final class ApiPaths {

    /**
     * Base path for version 1 of the API, e.g. {@code ApiPaths.V1 + "/flights"}.
     */
    public static final String V1 = "/api/v1";

    private ApiPaths() {
    }
}
