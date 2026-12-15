package net.nepalichristian.churchpresentationbackend.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.BibleVerseDTO;
import net.nepalichristian.churchpresentationbackend.dto.BookResponse;
import net.nepalichristian.churchpresentationbackend.service.BibleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BibleController.class)
@TestPropertySource(properties = "app.admin-api-key=test-key")
class BibleControllerTest {

  @Autowired
  private MockMvc mvc;

  @MockitoBean
  private BibleService bibleService;

  private static BibleVerseDTO row(long id, int verse, String text, int isTitle) {
    return new BibleVerseDTO(id, 43, 3, verse, text, "New", "jhn", "यूहन्ना", "John", 1, isTitle);
  }

  @Test
  void chapterKeepsEntityShape() throws Exception {
    when(bibleService.getChapter(43, 3)).thenReturn(List.of(row(1, 16, "text", 0)));

    mvc.perform(get("/api/bible/43/3"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].book").value(43))
        .andExpect(jsonPath("$[0].chapter").value(3))
        .andExpect(jsonPath("$[0].verse").value(16))
        .andExpect(jsonPath("$[0].scripture").value("text"))
        .andExpect(jsonPath("$[0].testament").value("New"))
        .andExpect(jsonPath("$[0].bookShort").value("jhn"))
        .andExpect(jsonPath("$[0].bookNepali").value("यूहन्ना"))
        .andExpect(jsonPath("$[0].bookEnglish").value("John"))
        .andExpect(jsonPath("$[0].version").value(1))
        .andExpect(jsonPath("$[0].isTitle").value(0));
  }

  @Test
  void compactVersesShape() throws Exception {
    when(bibleService.getChapter(43, 3)).thenReturn(List.of(row(1, 16, "text", 0)));

    mvc.perform(get("/api/bible/verses/43/3"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].verseNumber").value(16))
        .andExpect(jsonPath("$[0].verseText").value("text"));
  }

  @Test
  void bookInfo() throws Exception {
    when(bibleService.getAllBooks()).thenReturn(
        List.of(new BookResponse(1, "Old", "उत्पत्ति", "Genesis", "gen", 51L)));

    mvc.perform(get("/api/bible/book-info"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].bookId").value(1))
        .andExpect(jsonPath("$[0].testament").value("Old"))
        .andExpect(jsonPath("$[0].bookEnglish").value("Genesis"))
        .andExpect(jsonPath("$[0].chapter").value(51));
  }

  @Test
  void nonNumericChapterIs404() throws Exception {
    // {chapter} only matches digits, so this is an unknown route
    mvc.perform(get("/api/bible/43/abc")).andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  @Test
  void uploadWithoutKeyIs401() throws Exception {
    mvc.perform(post("/api/bible/upload")).andExpect(status().isUnauthorized());
  }

  @Test
  void uploadWithKeyIs501() throws Exception {
    MockMultipartFile file = new MockMultipartFile("file", "bible.xml", "text/xml", "<x/>".getBytes());
    mvc.perform(multipart("/api/bible/upload").file(file).header("X-Admin-Key", "test-key"))
        .andExpect(status().isNotImplemented())
        .andExpect(jsonPath("$.status").value(501))
        .andExpect(jsonPath("$.error").value("Not Implemented"))
        .andExpect(jsonPath("$.message").value("Bible upload is not implemented yet"));
  }
}
