package net.nepalichristian.churchpresentationbackend.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.BibleVerseDTO;
import net.nepalichristian.churchpresentationbackend.entity.Bible;
import net.nepalichristian.churchpresentationbackend.repository.BibleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BibleServiceImplTest {

  @Mock
  private BibleRepository bibleRepository;

  private static Bible verse(long id, int verse) {
    return row(id, verse, 0, "v" + verse);
  }

  private static Bible heading(long id, String text) {
    return row(id, 0, 1, text);
  }

  private static Bible row(long id, int verse, int isTitle, String text) {
    Bible b = new Bible();
    b.setId(id);
    b.setBook(43);
    b.setChapter(3);
    b.setVerse(verse);
    b.setIsTitle(isTitle);
    b.setScripture(text);
    return b;
  }

  private static List<String> texts(List<Bible> rows) {
    return rows.stream().map(Bible::getScripture).toList();
  }

  @Test
  void displacedVerseIsMovedIntoPlaceAndHeadingsStayWithTheirVerse() {
    // Mirrors John 3 in the seed data: verse 24 has a lower id than the rest of the chapter.
    List<Bible> byId = List.of(verse(1, 3), heading(2, "H1"), verse(3, 1), verse(4, 2),
        heading(5, "H4"), verse(6, 4));

    assertThat(texts(BibleServiceImpl.readingOrder(byId)))
        .containsExactly("H1", "v1", "v2", "v3", "H4", "v4");
  }

  @Test
  void alreadyOrderedChapterIsUnchanged() {
    List<Bible> byId = List.of(heading(1, "H"), verse(2, 1), verse(3, 2), heading(4, "H3"),
        verse(5, 3));

    assertThat(BibleServiceImpl.readingOrder(byId)).containsExactlyElementsOf(byId);
  }

  @Test
  void trailingHeadingAndIntroRowsKeepIdOrder() {
    List<Bible> intro = List.of(heading(1, "Intro"), row(2, 0, 0, "a"), row(3, 0, 0, "b"),
        heading(4, "tail"));

    assertThat(texts(BibleServiceImpl.readingOrder(intro)))
        .containsExactly("Intro", "a", "b", "tail");
  }

  @Test
  void getChapterMapsToDtos() {
    when(bibleRepository.findByBookAndChapterOrderByIdAsc(43, 3))
        .thenReturn(List.of(verse(9, 2), verse(10, 1)));

    List<BibleVerseDTO> result = new BibleServiceImpl(bibleRepository).getChapter(43, 3);

    assertThat(result).extracting(BibleVerseDTO::verse).containsExactly(1, 2);
    assertThat(result.get(0).id()).isEqualTo(10L);
    assertThat(result.get(0).book()).isEqualTo(43);
  }
}
