package net.nepalichristian.churchpresentationbackend.service.impl;

import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.BibleVerseDTO;
import net.nepalichristian.churchpresentationbackend.dto.BookResponse;
import net.nepalichristian.churchpresentationbackend.repository.BibleRepository;
import net.nepalichristian.churchpresentationbackend.service.BibleService;
import net.nepalichristian.churchpresentationbackend.config.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class BibleServiceImpl implements BibleService {

  private final BibleRepository bibleRepository;

  public BibleServiceImpl(BibleRepository bibleRepository) {
    this.bibleRepository = bibleRepository;
  }

  @Override
  @Cacheable(CacheConfig.BIBLE_CHAPTER)
  public List<BibleVerseDTO> getChapter(int book, int chapter) {
    return bibleRepository.findByBookAndChapterOrderByIdAsc(book, chapter).stream()
        .map(BibleVerseDTO::from)
        .toList();
  }

  @Override
  @Cacheable(CacheConfig.BOOK_INFO)
  public List<BookResponse> getAllBooks() {
    return bibleRepository.getAllBooksInfo();
  }
}
