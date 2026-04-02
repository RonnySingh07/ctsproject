package com.financegov.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutHandler;

import com.financegov.exceptions.GlobalExceptionHandler;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtFilter jwtAuthFilter;
	private final AuthenticationProvider authenticationProvider;
	private final LogoutHandler logoutHandler;
	private final GlobalExceptionHandler globalExceptionHandler;

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http
				// JWT → disable CSRF
				.csrf(AbstractHttpConfigurer::disable)

				// Custom 401 / 403 handling
				.exceptionHandling(ex -> ex.authenticationEntryPoint(globalExceptionHandler).accessDeniedHandler(
						globalExceptionHandler))

				.authorizeHttpRequests(auth -> auth

						/* ================= PUBLIC ================= */
						.requestMatchers("/api/auth/**","/swagger-ui/**","/v3/**").permitAll()

						/* ================= COMPLIANCE ================= */
						.requestMatchers("/compliance", "/compliance/{id}", "/compliance/entity/{entityId}",
								"/compliance/summary")
						.hasAnyAuthority("ROLE_COMPLIANCE_OFFICER", "ROLE_FINANCIAL_OFFICER", "ROLE_ADMIN")
						.requestMatchers("/api/reports/compliance").hasAuthority("ROLE_COMPLIANCE_OFFICER")
						.requestMatchers("/api/reports/tax").hasAuthority("ROLE_COMPLIANCE_OFFICER")
						.requestMatchers("/taxation/taxrecords/{entityId}/verify")
						.hasAuthority("ROLE_COMPLIANCE_OFFICER").requestMatchers("/taxation/taxrecords/{taxId}")
						.hasAuthority("ROLE_COMPLIANCE_OFFICER")

						// Compliance Officer exclusive write access
						.requestMatchers("/compliance/**").hasAuthority("ROLE_COMPLIANCE_OFFICER")

						/* ================= AUDIT ================= */
						.requestMatchers("/audit", "/audit/{id}", "/audit/officer/{officerId}")
						.hasAuthority("ROLE_GOVERNMENT_AUDITOR")

						.requestMatchers("/audit/summary")
						.hasAnyAuthority("ROLE_GOVERNMENT_AUDITOR", "ROLE_PROGRAM_MANAGER", "ROLE_ADMIN")

						/* ================= FINANCIAL_OFFICER ================= */
						.requestMatchers("/subsidy/*").hasAuthority("ROLE_FINANCIAL_OFFICER")
						.requestMatchers("/applications/fetchAll").hasAuthority("ROLE_FINANCIAL_OFFICER")
						.requestMatchers("/applications/fetchByProgram").hasAuthority("ROLE_FINANCIAL_OFFICER")
						.requestMatchers("/applications/approve").hasAuthority("ROLE_FINANCIAL_OFFICER")
						.requestMatchers("/applications/reject").hasAuthority("ROLE_FINANCIAL_OFFICER")
						.requestMatchers("/taxation/taxrecords/{entityId}/verify")
						.hasAuthority("ROLE_FINANCIAL_OFFICER").requestMatchers("/taxation/taxrecords/{taxId}/verify")
						.hasAuthority("ROLE_FINANCIAL_OFFICER").requestMatchers("/disclosure/{disclosureId}")
						.hasAuthority("ROLE_FINANCIAL_OFFICER")
						.requestMatchers("/disclosure/{enitityId}/validate-disclosure")
						.hasAuthority("ROLE_FINANCIAL_OFFICER").requestMatchers("/disclosure/{disclosureId}/validate")
						.hasAuthority("ROLE_FINANCIAL_OFFICER")

						/* ================= PROGRAM MANAGER ================= */
						.requestMatchers("/api/resources/**", "/api/budget-allocations/**", "/programs/**")
						.hasAuthority("ROLE_PROGRAM_MANAGER").requestMatchers("/api/reports/program")
						.hasAuthority("ROLE_PROGRAM_MANAGER").requestMatchers("/api/reports/subsidy")
						.hasAuthority("ROLE_PROGRAM_MANAGER")

						/* ================= ANALYTICS ================= */
						.requestMatchers("/api/analytics/reports", "/api/analytics/dashboard")
						.hasAnyAuthority("ROLE_ADMIN", "ROLE_GOVERNMENT_AUDITOR")

						/* ================= CITIZEN ================= */
						.requestMatchers("/compliance/entity/{entityId}").hasAuthority("ROLE_CITIZEN")
						.requestMatchers("/entities/createCitizen").hasAuthority("ROLE_CITIZEN")
						.requestMatchers("/entities/updateCitizenById").hasAuthority("ROLE_CITIZEN")
						.requestMatchers("/applications/fetchByEntity").hasAuthority("ROLE_CITIZEN")
						.requestMatchers("/programs/fetchAll").hasAuthority("ROLE_CITIZEN")
						.requestMatchers("/documents/uploadDoc", "/documents/updateDoc").hasAuthority("ROLE_CITIZEN")

						/* ================= ADMIN ================= */
						.requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN")
						.requestMatchers("/entities/createCitizen").hasAuthority("ROLE_ADMIN")
						.requestMatchers("/entities/getAllEntity").hasAuthority("ROLE_ADMIN")
						.requestMatchers("/entities/getCitizenById").hasAuthority("ROLE_ADMIN")
						.requestMatchers("/entities/deleteById").hasAuthority("ROLE_ADMIN")
						.requestMatchers("/entities/approveCitizen").hasAuthority("ROLE_ADMIN")
						.requestMatchers("/api/reports").hasAuthority("ROLE_ADMIN").requestMatchers("/disclosure/all")
						.hasAuthority("ROLE_ADMIN").requestMatchers("/taxation/admin/all-taxrecords")
						.hasAuthority("ROLE_ADMIN").requestMatchers("/documents/getAllDocument")
						.hasAuthority("ROLE_ADMIN").requestMatchers("/documents/getAllDocument")
						.hasAuthority("ROLE_ADMIN").requestMatchers("/documents/verify").hasAuthority("ROLE_ADMIN")
						.requestMatchers("/documents/reject").hasAuthority("ROLE_ADMIN")

						/* ================= FALLBACK ================= */
						.anyRequest().authenticated())

				// Stateless JWT session
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				.authenticationProvider(authenticationProvider)

				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

				.logout(logout -> logout.logoutUrl("/api/auth/logout").addLogoutHandler(logoutHandler)
						.logoutSuccessHandler((req, res, auth) -> {
							SecurityContextHolder.clearContext();
							res.setStatus(200);
							res.setContentType("application/json");
							res.getWriter().write("{\"message\":\"Logout successful\"}");
						}));

		return http.build();
	}
}