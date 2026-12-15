package net.nepalichristian.churchpresentationbackend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Set;
import net.nepalichristian.churchpresentationbackend.exception.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protects write requests (POST/PUT/PATCH/DELETE) with a shared admin API key sent in the
 * {@value #HEADER} header. If no key is configured, write requests are rejected with 403. Reads
 * (GET/HEAD/OPTIONS) are always allowed.
 */
public class AdminApiKeyInterceptor implements HandlerInterceptor {

  public static final String HEADER = "X-Admin-Key";

  private static final Set<String> WRITE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

  private final byte[] expectedKeyDigest;
  private final ObjectMapper objectMapper;

  public AdminApiKeyInterceptor(String adminApiKey, ObjectMapper objectMapper) {
    this.expectedKeyDigest =
        adminApiKey == null || adminApiKey.isBlank() ? null : sha256(adminApiKey.trim());
    this.objectMapper = objectMapper;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws IOException {
    if (!WRITE_METHODS.contains(request.getMethod())) {
      return true;
    }
    if (expectedKeyDigest == null) {
      reject(response, HttpStatus.FORBIDDEN,
          "Write operations are disabled: no admin API key is configured on the server");
      return false;
    }
    String provided = request.getHeader(HEADER);
    if (provided == null || provided.isBlank()) {
      reject(response, HttpStatus.UNAUTHORIZED, "Missing " + HEADER + " header");
      return false;
    }
    // Compare fixed-length digests in constant time so neither content nor length leaks.
    if (!MessageDigest.isEqual(expectedKeyDigest, sha256(provided.trim()))) {
      reject(response, HttpStatus.UNAUTHORIZED, "Invalid " + HEADER + " header");
      return false;
    }
    return true;
  }

  private void reject(HttpServletResponse response, HttpStatus status, String message)
      throws IOException {
    response.setStatus(status.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    objectMapper.writeValue(response.getOutputStream(),
        new ApiError(status.value(), status.getReasonPhrase(), message));
  }

  private static byte[] sha256(String value) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 not available", e);
    }
  }
}
