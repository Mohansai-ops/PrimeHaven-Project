package com.primehaven.auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JwtAccessPolicyTest {

    @Test
    void allowsPublicPropertyReads() {
        assertTrue(JwtAccessPolicy.isAllowed("property-service", "GET", "/api/properties", null));
        assertTrue(JwtAccessPolicy.isAllowed("property-service", "GET", "/api/properties/search", null));
        assertFalse(JwtAccessPolicy.isAllowed("property-service", "POST", "/api/properties", null));
    }

    @Test
    void limitsCustomerAccessToCreatingInquiriesAndVisits() {
        assertTrue(JwtAccessPolicy.isAllowed("inquiry-service", "POST", "/api/inquiries", "USER"));
        assertTrue(JwtAccessPolicy.isAllowed("visit-service", "POST", "/api/visits", "USER"));
        assertFalse(JwtAccessPolicy.isAllowed("inquiry-service", "GET", "/api/inquiries", "USER"));
        assertFalse(JwtAccessPolicy.isAllowed("property-service", "POST", "/api/properties", "USER"));
    }

    @Test
    void allowsAdminsToManageKnownServiceRoutesOnly() {
        assertTrue(JwtAccessPolicy.isAllowed("property-service", "DELETE", "/api/properties/1", "ADMIN"));
        assertTrue(JwtAccessPolicy.isAllowed("inquiry-service", "GET", "/api/inquiries", "ADMIN"));
        assertFalse(JwtAccessPolicy.isAllowed("other-service", "GET", "/api/users", "ADMIN"));
    }
}
