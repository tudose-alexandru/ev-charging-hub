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
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http){

        http
                .oauth2Login(oauth2 -> oauth2
                        .authenticationSuccessHandler(successHandler()))
                .oauth2Client(Customizer.withDefaults())
                .authorizeExchange(exchange -> exchange
                        .pathMatchers(HttpMethod.POST, "/billing/pricing-rules/**").hasAuthority("ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/billing/pricing-rules/**").hasAuthority("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/billing/pricing-rules/**").hasAuthority("ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/billing/pricing-rules/**").hasAuthority("ADMIN")
                        .pathMatchers(HttpMethod.GET, "/billing/invoices").hasAuthority("ADMIN")
                        .pathMatchers("/billing/**").hasAnyAuthority("USER","ADMIN")

                        .pathMatchers(HttpMethod.POST, "/station/stations").hasAuthority("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/station/stations/**").hasAuthority("ADMIN")
                        .pathMatchers(HttpMethod.POST, "/station/stations/*/connectors").hasAuthority("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/station/connectors/*/status").hasAuthority("ADMIN")
                        .pathMatchers("/station/**").hasAnyAuthority("USER", "ADMIN")

                        .pathMatchers(HttpMethod.GET, "/reservation/reservations/*/audit").hasAuthority("ADMIN")
                        .pathMatchers(HttpMethod.POST, "/reservation/reservation-holds/cleanup").hasAuthority("ADMIN")
                        .pathMatchers("/reservations/**").hasAnyAuthority("USER","ADMIN")
                        .pathMatchers("/reservation-holds/**").hasAnyAuthority("USER","ADMIN")

                        .anyExchange().authenticated())
                .csrf(csrf -> csrf.disable());
        return http.build();
    }

    @Bean
    public ServerAuthenticationSuccessHandler successHandler() {
        return (webFilterExchange, authentication) -> {
            System.out.println("Authenticated authorities at success: " + authentication.getAuthorities());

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
                        .map(oidcUser -> {
                            Set<GrantedAuthority> mappedAuthorities = new HashSet<>(oidcUser.getAuthorities());


                            try {
                                Set<GrantedAuthority> iamRoles = getIamRoles(userRequest, oidcUser);
                                mappedAuthorities.addAll(iamRoles);
                            } catch (GeneralSecurityException | IOException e) {
                                System.out.println("[IAM] Error while fetching IAM roles: " + e.getMessage());
                            }

                            System.out.println("Mapped authorities: " + mappedAuthorities);

                            return new DefaultOidcUser(mappedAuthorities, oidcUser.getIdToken(), oidcUser.getUserInfo());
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

        return policy.getBindings().stream()
                .filter(binding -> binding.getMembers() != null && binding.getMembers().contains(identifier))
                .map(Binding::getRole)
                .peek(role -> {
                    System.out.println("[IAM] Logged-in user email: " + email);
                    System.out.println("[IAM] Found role: " + role);
                })
                .map(this::mapIamRolesToApplicationRoles)
                .collect(Collectors.toSet());
    }

    private GrantedAuthority mapIamRolesToApplicationRoles(String role) {
        if ("roles/owner".equals(role) || "roles/resourcemanager.projectIamAdmin".equals(role)) {
            return new SimpleGrantedAuthority("ADMIN");
        }
        if ("roles/editor".equals(role)) {
            return new SimpleGrantedAuthority("ADMIN");
        }
        if ("roles/viewer".equals(role)) {
            return new SimpleGrantedAuthority("USER");
        }
        return new SimpleGrantedAuthority("USER");
    }
}