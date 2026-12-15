package net.nepalichristian.churchpresentationbackend.dto;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Compact verse ({verseNumber, verseText}) returned by the legacy
 * GET /api/bible/verses/{book}/{chapter} endpoint.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Verse implements Serializable {

  private static final long serialVersionUID = 1L;

  private Integer verseNumber;
  private String verseText;

  public static Verse from(BibleVerseDTO v) {
    return new Verse(v.verse(), v.scripture());
  }
}
