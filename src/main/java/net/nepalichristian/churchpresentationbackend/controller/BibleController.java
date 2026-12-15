package net.nepalichristian.churchpresentationbackend.controller;

import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.BibleVerseDTO;
import net.nepalichristian.churchpresentationbackend.dto.BookResponse;
import net.nepalichristian.churchpresentationbackend.dto.Verse;
import net.nepalichristian.churchpresentationbackend.service.BibleService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/bible")
public class BibleController {

  private final BibleService bibleService;

  public BibleController(BibleService bibleService) {
    this.bibleService = bibleService;
  }

  /** Full rows for a chapter (same JSON shape as before). Chapter 0 is the book introduction. */
  @GetMapping("/{book:\\d+}/{chapter:\\d+}")
  public List<BibleVerseDTO> getChapter(@PathVariable int book, @PathVariable int chapter) {
    return bibleService.getChapter(book, chapter);
  }

  @GetMapping("/book-info")
  public List<BookResponse> getBookInfo() {
    return bibleService.getAllBooks();
  }

  /** Compact [{verseNumber, verseText}] list for a chapter. */
  @GetMapping("/verses/{book:\\d+}/{chapter:\\d+}")
  public List<Verse> getVerses(@PathVariable int book, @PathVariable int chapter) {
    return bibleService.getChapter(book, chapter).stream().map(Verse::from).toList();
  }

  /**
   * Placeholder: no Bible importer exists yet. Previously this wrote the upload to a temp file,
   * deleted it and reported success, which was misleading.
   */
  @PostMapping("/upload")
  public void uploadBible() {
    throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED,
        "Bible upload is not implemented yet");
  }
}
