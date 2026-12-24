package org.recipes.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.recipes.auth.service.UserDetailsServiceImpl;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {

    private static final String USER_EMAIL = "user@example.com";

    @Mock JwtHelper jwtHelper;
    @Mock UserDetailsServiceImpl userDetailsService;

    private JwtAuthFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthFilter(jwtHelper, userDetailsService);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = mock(FilterChain.class);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void request_without_bearer_token_continues_down_filter_chain() throws Exception {
        // given, when
        filter.doFilterInternal(request, response, filterChain);
        // then
        verify(filterChain).doFilter(request, response);
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void valid_token_authenticates_user_and_continues_down_filter_chain() throws Exception {
        // given
        request.addHeader("Authorization", "Bearer valid-token");
        final Claims claims = mock(Claims.class);
        final UserDetails userDetails = User.withUsername(USER_EMAIL).password("unused").authorities("USER").build();

        when(jwtHelper.parseToken("valid-token")).thenReturn(claims);
        when(claims.getSubject()).thenReturn(USER_EMAIL);
        when(userDetailsService.loadUserByUsername(USER_EMAIL)).thenReturn(userDetails);
        when(jwtHelper.isValidForUser(claims, userDetails)).thenReturn(true);

        // when
        filter.doFilterInternal(request, response, filterChain);

        // then
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(userDetails);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void invalid_token_returns_unauthorized_without_continuing_down_filter_chain() throws Exception {
        // given
        request.addHeader("Authorization", "Bearer invalid-token");
        when(jwtHelper.parseToken("invalid-token")).thenThrow(new JwtException("Invalid token"));

        // when
        filter.doFilterInternal(request, response, filterChain);

        // then
        assertThat(response.getStatus()).isEqualTo(401);
        verify(filterChain, never()).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void downstream_io_exception_is_propagated() throws Exception {
        // given
        final IOException downstreamException = new IOException("downstream failure");
        doThrow(downstreamException).when(filterChain).doFilter(request, response);

        // when, then
        assertThatThrownBy(() -> filter.doFilterInternal(request, response, filterChain))
                .isSameAs(downstreamException);
        assertThat(response.getStatus()).isEqualTo(200);
    }
}
