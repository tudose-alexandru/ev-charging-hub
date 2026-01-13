package com.example.gatewayserver.auth;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.cloudresourcemanager.CloudResourceManager;
import com.google.api.services.cloudresourcemanager.model.Binding;
import com.google.api.services.cloudresourcemanager.model.GetIamPolicyRequest;
import com.google.api.services.cloudresourcemanager.model.Policy;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcReactiveOAuth2UserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.userinfo.ReactiveOAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.io.FileInputStream;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
@Profile("!dev")
public class SecurityConfig {
    private final String idProject = "ev-charging-hub-480012";

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http, ReactiveOAuth2UserService<OidcUserRequest, OidcUser> oidcUserService){
        http
                .oauth2Login(oauth2 -> oauth2
                        .authenticationSuccessHandler(successHandler()))
                .oauth2Client(Customizer.withDefaults())
                .authorizeExchange(exchange -> exchange
                        .pathMatchers(HttpMethod.POST, "/billing/pricing-rules/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/billing/pricing-rules/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/billing/pricing-rules/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/billing/pricing-rules/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.GET, "/billing/invoices").hasRole("ADMIN")
                        .pathMatchers("/billing/**").hasAnyRole("USER","ADMIN")

                        .pathMatchers(HttpMethod.POST, "/station/stations").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/station/stations/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.POST, "/station/stations/*/connectors").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/station/connectors/*/status").hasRole("ADMIN")
                        .pathMatchers("/station/**").hasAnyRole("USER", "ADMIN")

                        .pathMatchers(HttpMethod.GET, "/reservation/reservations/*/audit").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.POST, "/reservation/reservation-holds/cleanup").hasRole("ADMIN")
                        .pathMatchers("/reservations/**").hasAnyRole("USER","ADMIN")
                        .pathMatchers("/reservation-holds/**").hasAnyRole("USER","ADMIN")

                        .anyExchange().authenticated())
                .csrf(csrf -> csrf.disable());
        return http.build();
    }

    @Bean
    public ServerAuthenticationSuccessHandler successHandler() {
        return (webFilterExchange, authentication) -> {
            webFilterExchange
                    .getExchange()
                    .getResponse()
                    .setStatusCode(org.springframework.http.HttpStatus.FOUND);

            webFilterExchange
                    .getExchange()
                    .getResponse()
                    .getHeaders().set("Location", "/");

            return webFilterExchange.getExchange().getResponse().setComplete();
        };
    }

    @Bean
    public ReactiveOAuth2UserService<OidcUserRequest, OidcUser> oidcUserService() {
        OidcReactiveOAuth2UserService delegate = new OidcReactiveOAuth2UserService();

        return new ReactiveOAuth2UserService<OidcUserRequest, OidcUser>() {
            @Override
            public Mono<OidcUser> loadUser(OidcUserRequest userRequest) {
                return delegate.loadUser(userRequest)
                        .flatMap(oidcUser -> {
                            Set<GrantedAuthority> mappedAuthorities = new HashSet<>(oidcUser.getAuthorities());

                            return Mono.fromCallable(() -> getIamRoles(userRequest, oidcUser))
                                    .map(iamRoles -> {
                                        mappedAuthorities.addAll(iamRoles);
                                        return (OidcUser) new DefaultOidcUser(mappedAuthorities, oidcUser.getIdToken(), oidcUser.getUserInfo());
                                    })
                                    .onErrorResume(e -> {
                                        return Mono.just((OidcUser) new DefaultOidcUser(mappedAuthorities, oidcUser.getIdToken(), oidcUser.getUserInfo()));
                                    });
                        });
            }
        };
    }

    private Set<GrantedAuthority> getIamRoles(OidcUserRequest userRequest, OidcUser oidcUser) throws GeneralSecurityException, IOException {
        GoogleCredentials credentials = GoogleCredentials
                .fromStream(new FileInputStream("/secrets/gateway-backend.json"))
                .createScoped("https://www.googleapis.com/auth/cloud-platform");

        CloudResourceManager handler = new CloudResourceManager.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName("GatewayServer")
                .build();

        GetIamPolicyRequest policyRequest = new GetIamPolicyRequest();
        Policy policy = handler.projects().getIamPolicy(idProject, policyRequest).execute();

        String email = oidcUser.getEmail();
        String identifier = "user:" + email;

        if (policy.getBindings() == null) {
            return new HashSet<>();
        }

        Set<GrantedAuthority> roles = policy.getBindings().stream()
                .filter(binding -> binding.getMembers() != null && binding.getMembers().contains(identifier))
                .map(Binding::getRole)
                .map(this::mapIamRolesToApplicationRoles)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());

        if (roles.isEmpty()) {
            roles.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        return roles;
    }

    private GrantedAuthority mapIamRolesToApplicationRoles(String role) {
        if ("roles/owner".equals(role) || "roles/resourcemanager.projectIamAdmin".equals(role)) {
            return new SimpleGrantedAuthority("ROLE_ADMIN");
        }
        if ("roles/editor".equals(role)) {
            return new SimpleGrantedAuthority("ROLE_ADMIN");
        }
        if ("roles/viewer".equals(role)) {
            return new SimpleGrantedAuthority("ROLE_USER");
        }
        return null;
    }
}