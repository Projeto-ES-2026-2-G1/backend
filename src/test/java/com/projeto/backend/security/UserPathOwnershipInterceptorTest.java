package com.projeto.backend.security;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerMapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserPathOwnershipInterceptorTest {

    private final UserPathOwnershipInterceptor interceptor = new UserPathOwnershipInterceptor();
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @Test
    void shouldAllowWhenUserIdVariableIsMissing() throws Exception {
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, Map.of());

        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void shouldAllowWhenUriTemplateVariablesNotAMap() throws Exception {
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, "not-a-map");

        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void shouldAllowWhenAuthenticatedUserMatchesPathUserId() throws Exception {
        UUID userId = UUID.randomUUID();
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, Map.of("userId", userId.toString()));
        request.setAttribute(AuthenticatedPrincipal.REQUEST_ATTRIBUTE,
                new AuthenticatedPrincipal(userId, UUID.randomUUID()));

        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void shouldRejectWhenAuthenticatedUserDiffersFromPathUserId() throws Exception {
        UUID pathUserId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, Map.of("userId", pathUserId.toString()));
        request.setAttribute(AuthenticatedPrincipal.REQUEST_ATTRIBUTE,
                new AuthenticatedPrincipal(otherUserId, UUID.randomUUID()));

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(404, response.getStatus());
        assertTrue(response.getContentAsString().contains("Not found"));
    }

    @Test
    void shouldRejectWhenPrincipalAttributeMissing() throws Exception {
        UUID pathUserId = UUID.randomUUID();
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, Map.of("userId", pathUserId.toString()));

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(404, response.getStatus());
    }

    @Test
    void shouldRejectWhenPrincipalIsNotAuthenticatedPrincipal() throws Exception {
        UUID pathUserId = UUID.randomUUID();
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, Map.of("userId", pathUserId.toString()));
        request.setAttribute(AuthenticatedPrincipal.REQUEST_ATTRIBUTE, "some-string-principal");

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(404, response.getStatus());
    }

    @Test
    void shouldRejectWhenPathUserIdIsInvalidUuid() throws Exception {
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, Map.of("userId", "not-a-uuid"));
        request.setAttribute(AuthenticatedPrincipal.REQUEST_ATTRIBUTE,
                new AuthenticatedPrincipal(UUID.randomUUID(), UUID.randomUUID()));

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(404, response.getStatus());
    }
}
