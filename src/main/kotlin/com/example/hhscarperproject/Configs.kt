package com.example.hhscarperproject

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpHeaders
import org.springframework.web.client.RestClient
import org.springframework.stereotype.Component
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info

@Configuration
class RestClientConfig {

    @Bean
    fun hhRestClient(): RestClient =
        RestClient.builder()
            .baseUrl("https://api.hh.ru")
            .defaultHeader(
                HttpHeaders.USER_AGENT,
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36"
            )
            .build()

}


@Component
class HhClient(
    private val hhRestClient: RestClient
) {

    fun searchVacancies(keyword: String, page: Int = 0, perPage: Int = 20): HhSearchResponse {
        return hhRestClient.get()
            .uri { uriBuilder ->
                uriBuilder
                    .path("/vacancies")
                    .queryParam("text", keyword)
                    .queryParam("page", page)
                    .queryParam("per_page", perPage)
                    .build()
            }
            .retrieve()
            .body(HhSearchResponse::class.java)
            ?: error("Empty response from HH API")
    }
}

@Configuration
class SecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {

        http
            .csrf { it.disable() }
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers(
                        "/login.html",
                        "/",
                        "/api/auth/telegram",
                        "/api/auth/me",
                        "/v3/api-docs/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**"
                    ).permitAll()
                    .anyRequest().authenticated()
            }
            .formLogin { it.disable() }
            .logout { }

        return http.build()
    }
}

@Configuration
class OpenApiConfig {

    @Bean
    fun customOpenAPI(): OpenAPI =
        OpenAPI()
            .info(
                Info()
                    .title("HH Scraper API")
                    .description("API for scraping and searching vacancies from HH.ru")
                    .version("1.0.0")
            )
}

