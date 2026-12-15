package net.nepalichristian.churchpresentationbackend.specification;

import java.util.Locale;
import net.nepalichristian.churchpresentationbackend.entity.Song;
import org.springframework.data.jpa.domain.Specification;

/**
 * Case-insensitive "contains" filters for songs. Blank values match everything. LIKE wildcards in
 * user input are escaped so they are matched literally.
 */
public final class SongSpecification {

  private static final char ESCAPE = '\\';

  private SongSpecification() {
  }

  public static Specification<Song> notDeleted() {
    return (root, query, cb) -> cb.isNull(root.get("deletedAt"));
  }

  public static Specification<Song> titleContains(String title) {
    return fieldContains("title", title);
  }

  public static Specification<Song> songCodeContains(String songCode) {
    return fieldContains("songCode", songCode);
  }

  public static Specification<Song> lyricsContains(String lyrics) {
    return fieldContains("lyrics", lyrics);
  }

  /** Matches songs whose title, song code or lyrics contain the term. */
  public static Specification<Song> anyFieldContains(String term) {
    if (isBlank(term)) {
      return (root, query, cb) -> cb.conjunction();
    }
    return Specification.anyOf(titleContains(term), songCodeContains(term), lyricsContains(term));
  }

  static String likePattern(String value) {
    String escaped = value.trim().toLowerCase(Locale.ROOT)
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_");
    return "%" + escaped + "%";
  }

  private static Specification<Song> fieldContains(String field, String value) {
    return (root, query, cb) -> {
      if (isBlank(value)) {
        return cb.conjunction();
      }
      return cb.like(cb.lower(root.get(field)), likePattern(value), ESCAPE);
    };
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
