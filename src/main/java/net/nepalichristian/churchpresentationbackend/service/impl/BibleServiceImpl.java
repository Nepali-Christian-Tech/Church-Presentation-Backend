package net.nepalichristian.churchpresentationbackend.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.nepalichristian.churchpresentationbackend.config.CacheConfig;
import net.nepalichristian.churchpresentationbackend.dto.BibleVerseDTO;
import net.nepalichristian.churchpresentationbackend.dto.BookResponse;
import net.nepalichristian.churchpresentationbackend.entity.Bible;
import net.nepalichristian.churchpresentationbackend.repository.BibleRepository;
import net.nepalichristian.churchpresentationbackend.service.BibleService;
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
    return readingOrder(bibleRepository.findByBookAndChapterOrderByIdAsc(book, chapter)).stream()
        .map(BibleVerseDTO::from)
        .toList();
  }

  @Override
  @Cacheable(CacheConfig.BOOK_INFO)
  public List<BookResponse> getAllBooks() {
    return bibleRepository.getAllBooksInfo();
  }

  /**
   * Puts the rows of one chapter (given in id order) into reading order.
   *
   * <p>Section headings ({@code isTitle == 1}, stored with verse 0) have no position of their own:
   * they belong to the verse that follows them by id. In the seed data some verses were stored
   * out of id order (e.g. John 3:24 before 3:1), so the rows are grouped as "headings + verse"
   * and the groups are sorted (stably) by verse number. Headings after the last verse stay last.
   */
  static List<Bible> readingOrder(List<Bible> rowsById) {
    record Group(int verse, List<Bible> rows) {
    }

    List<Group> groups = new ArrayList<>();
    List<Bible> pending = new ArrayList<>();
    for (Bible row : rowsById) {
      pending.add(row);
      if (!isHeading(row)) {
        groups.add(new Group(row.getVerse() == null ? 0 : row.getVerse(), pending));
        pending = new ArrayList<>();
      }
    }
    groups.sort(Comparator.comparingInt(Group::verse));

    List<Bible> ordered = new ArrayList<>(rowsById.size());
    groups.forEach(g -> ordered.addAll(g.rows()));
    ordered.addAll(pending);
    return ordered;
  }

  private static boolean isHeading(Bible row) {
    return row.getIsTitle() != null && row.getIsTitle() == 1;
  }
}
