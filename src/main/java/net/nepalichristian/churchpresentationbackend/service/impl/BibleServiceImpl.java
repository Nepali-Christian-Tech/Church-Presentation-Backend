package net.nepalichristian.churchpresentationbackend.service.impl;

import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.BibleVerseDTO;
import net.nepalichristian.churchpresentationbackend.dto.BookResponse;
import net.nepalichristian.churchpresentationbackend.repository.BibleRepository;
import net.nepalichristian.churchpresentationbackend.service.BibleService;
import org.springframework.stereotype.Service;

@Service
public class BibleServiceImpl implements BibleService {

  private final BibleRepository bibleRepository;

  public BibleServiceImpl(BibleRepository bibleRepository) {
    this.bibleRepository = bibleRepository;
  }

  @Override
  public List<BibleVerseDTO> getChapter(int book, int chapter) {
    return bibleRepository.findByBookAndChapterOrderByIdAsc(book, chapter).stream()
        .map(BibleVerseDTO::from)
        .toList();
  }

  @Override
  public List<BookResponse> getAllBooks() {
    return bibleRepository.getAllBooksInfo();
  }
}
