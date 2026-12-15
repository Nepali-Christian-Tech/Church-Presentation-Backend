package net.nepalichristian.churchpresentationbackend.service;

import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.BibleVerseDTO;
import net.nepalichristian.churchpresentationbackend.dto.BookResponse;

public interface BibleService {

  /** All rows (verses, headings, intro) for a chapter, in stored order. Empty if none. */
  List<BibleVerseDTO> getChapter(int book, int chapter);

  List<BookResponse> getAllBooks();
}
