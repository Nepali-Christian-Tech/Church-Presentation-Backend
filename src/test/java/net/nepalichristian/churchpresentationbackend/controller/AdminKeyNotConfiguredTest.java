package net.nepalichristian.churchpresentationbackend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import net.nepalichristian.churchpresentationbackend.service.BibleService;
import net.nepalichristian.churchpresentationbackend.service.SongService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** With no admin key configured, every write is refused with 403 even if a key is sent. */
@WebMvcTest({SongController.class, BibleController.class})
@TestPropertySource(properties = "app.admin-api-key=")
class AdminKeyNotConfiguredTest {

  @Autowired
  private MockMvc mvc;

  @MockitoBean
  private SongService songService;

  @MockitoBean
  private BibleService bibleService;

  @Test
  void writesAreForbidden() throws Exception {
    mvc.perform(post("/api/songs").header("X-Admin-Key", "")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"t\",\"lyrics\":\"l\"}"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403))
        .andExpect(jsonPath("$.error").value("Forbidden"));
    mvc.perform(delete("/api/songs/1").header("X-Admin-Key", "anything"))
        .andExpect(status().isForbidden());
    mvc.perform(post("/api/bible/upload")).andExpect(status().isForbidden());
    verify(songService, never()).createSong(any());
    verify(songService, never()).deleteSong(1);
  }

  @Test
  void readsStillWork() throws Exception {
    mvc.perform(get("/api/songs/summary")).andExpect(status().isOk());
    mvc.perform(get("/api/bible/book-info")).andExpect(status().isOk());
  }
}
