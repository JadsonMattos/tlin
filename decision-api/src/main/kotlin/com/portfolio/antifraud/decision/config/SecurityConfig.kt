package com.portfolio.antifraud.decision.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig(
    @Value("\${security.auth-enabled:false}") private val authEnabled: Boolean,
) {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http.csrf { it.disable() }
            .authorizeHttpRequests {
                if (authEnabled) {
                    it.requestMatchers("/actuator/**").permitAll()
                        .anyRequest().authenticated()
                } else {
                    it.anyRequest().permitAll()
                }
            }

        if (authEnabled) {
            http.oauth2ResourceServer { it.jwt(Customizer.withDefaults()) }
        }

        return http.build()
    }
}
