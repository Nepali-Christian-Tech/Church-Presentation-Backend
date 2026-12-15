package net.nepalichristian.churchpresentationbackend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Global CORS policy and admin-key protection for the REST API.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

  private final List<String> allowedOrigins;
  private final String adminApiKey;
  private final ObjectMapper objectMapper;

  public WebConfig(
      @Value("${app.cors.allowed-origins:http://localhost:4200}") String allowedOrigins,
      @Value("${app.admin-api-key:}") String adminApiKey,
      ObjectMapper objectMapper) {
    this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .toList();
    this.adminApiKey = adminApiKey;
    this.objectMapper = objectMapper;
  }

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    // allowedOriginPatterns accepts both exact origins and patterns such as "*" or
    // "https://*.example.org".
    registry.addMapping("/api/**")
        .allowedOriginPatterns(allowedOrigins.toArray(String[]::new))
        .allowedMethods("GET", "HEAD", "POST", "PUT", "DELETE", "OPTIONS")
        .allowedHeaders("Content-Type", "Accept", AdminApiKeyInterceptor.HEADER)
        .maxAge(3600);
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new AdminApiKeyInterceptor(adminApiKey, objectMapper))
        .addPathPatterns("/api/**");
  }
}
