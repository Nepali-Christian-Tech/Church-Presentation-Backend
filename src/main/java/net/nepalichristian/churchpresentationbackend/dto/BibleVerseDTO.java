package net.nepalichristian.churchpresentationbackend.dto;

import java.io.Serializable;
import net.nepalichristian.churchpresentationbackend.entity.Bible;

/**
 * One row of Bible text. Field names match the JSON previously produced by serialising the
 * {@link Bible} entity directly, so GET /api/bible/{book}/{chapter} keeps its response shape.
 * Chapter 0 of each book holds the book introduction; rows with {@code isTitle == 1} are section
 * headings.
 */
public record BibleVerseDTO(
    Long id,
    Integer book,
    Integer chapter,
    Integer verse,
    String scripture,
    String testament,
    String bookShort,
    String bookNepali,
    String bookEnglish,
    Integer version,
    Integer isTitle) implements Serializable {

  private static final long serialVersionUID = 1L;

  public static BibleVerseDTO from(Bible b) {
    return new BibleVerseDTO(b.getId(), b.getBook(), b.getChapter(), b.getVerse(), b.getScripture(),
        b.getTestament(), b.getBookShort(), b.getBookNepali(), b.getBookEnglish(), b.getVersion(),
        b.getIsTitle());
  }
}
