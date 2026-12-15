package net.nepalichristian.churchpresentationbackend.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.SongDTO;
import net.nepalichristian.churchpresentationbackend.dto.SongSummaryDTO;
import net.nepalichristian.churchpresentationbackend.exception.ResourceNotFoundException;
import net.nepalichristian.churchpresentationbackend.service.SongService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SongController.class)
@TestPropertySource(properties = {
    "app.admin-api-key=test-key",
    "app.cors.allowed-origins=http://localhost:4200,https://slides.example.org"
})
class SongControllerTest {

  private static final String KEY_HEADER = "X-Admin-Key";
  private static final String VALID_BODY =
      "{\"songCode\":\"b1\",\"title\":\"Amazing Grace\",\"url\":null,\"lyrics\":\"la la\"}";

  @Autowired
  private MockMvc mvc;

  @MockitoBean
  private SongService songService;

  private static SongDTO song(int id) {
    return SongDTO.builder().id(id).songCode("b" + id).title("Song " + id).lyrics("lyrics " + id)
        .build();
  }

  // ---- reads ----

  @Test
  void listAllSongsKeepsFullShape() throws Exception {
    when(songService.getAllSongs()).thenReturn(List.of(song(1), song(2)));

    mvc.perform(get("/api/songs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(2)))
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].songCode").value("b1"))
        .andExpect(jsonPath("$[0].title").value("Song 1"))
        .andExpect(jsonPath("$[0].lyrics").value("lyrics 1"))
        .andExpect(jsonPath("$[0].url").hasJsonPath());
  }

  @Test
  void summaryHasNoLyrics() throws Exception {
    when(songService.getSongSummaries())
        .thenReturn(List.of(new SongSummaryDTO(1, "b1", "Song 1")));

    mvc.perform(get("/api/songs/summary"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].songCode").value("b1"))
        .andExpect(jsonPath("$[0].title").value("Song 1"))
        .andExpect(jsonPath("$[0].lyrics").doesNotExist());
  }

  @Test
  void getSongById() throws Exception {
    when(songService.getSong(5)).thenReturn(song(5));

    mvc.perform(get("/api/songs/5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(5))
        .andExpect(jsonPath("$.lyrics").value("lyrics 5"));
  }

  @Test
  void missingSongReturnsJson404() throws Exception {
    when(songService.getSong(99)).thenThrow(new ResourceNotFoundException("Song 99 not found"));

    mvc.perform(get("/api/songs/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.error").value("Not Found"))
        .andExpect(jsonPath("$.message").value("Song 99 not found"));
  }

  @Test
  void unknownEndpointReturnsJson404() throws Exception {
    mvc.perform(get("/api/songs/does-not-exist/at-all"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  @Test
  void searchWithQReturnsSummaries() throws Exception {
    when(songService.searchSongs("grace"))
        .thenReturn(List.of(new SongSummaryDTO(1, "b1", "Amazing Grace")));

    mvc.perform(get("/api/songs/search").param("q", "grace"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Amazing Grace"))
        .andExpect(jsonPath("$[0].lyrics").doesNotExist());
  }

  @Test
  void legacyTitleSearchStillReturnsFullSongs() throws Exception {
    when(songService.searchSongsByTitle("song")).thenReturn(List.of(song(1)));

    mvc.perform(get("/api/songs/search").param("title", "song"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].lyrics").value("lyrics 1"));
  }

  @Test
  void searchWithoutParamsIs400() throws Exception {
    mvc.perform(get("/api/songs/search"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void advancedSearchPassesParams() throws Exception {
    when(songService.advancedSearch("a", null, "b")).thenReturn(List.of(song(3)));

    mvc.perform(get("/api/songs/search/advanced").param("title", "a").param("lyrics", "b"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(3));
  }

  @Test
  void readsDoNotNeedAdminKey() throws Exception {
    when(songService.getAllSongs()).thenReturn(List.of());
    mvc.perform(get("/api/songs")).andExpect(status().isOk());
  }

  // ---- writes + admin key ----

  @Test
  void createWithoutKeyIs401() throws Exception {
    mvc.perform(post("/api/songs").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.message").value("Missing X-Admin-Key header"));
    verify(songService, never()).createSong(any());
  }

  @Test
  void createWithWrongKeyIs401() throws Exception {
    mvc.perform(post("/api/songs").header(KEY_HEADER, "nope")
            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.message").value("Invalid X-Admin-Key header"));
    verify(songService, never()).createSong(any());
  }

  @Test
  void createWithKeyIs201() throws Exception {
    when(songService.createSong(any())).thenReturn(song(10));

    mvc.perform(post("/api/songs").header(KEY_HEADER, "test-key")
            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(10));
  }

  @Test
  void createWithMissingTitleAndLyricsIs400() throws Exception {
    mvc.perform(post("/api/songs").header(KEY_HEADER, "test-key")
            .contentType(MediaType.APPLICATION_JSON).content("{\"songCode\":\"x\",\"title\":\" \"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value("Bad Request"))
        .andExpect(jsonPath("$.message").value("lyrics: is required; title: is required"));
    verify(songService, never()).createSong(any());
  }

  @Test
  void createWithMalformedJsonIs400() throws Exception {
    mvc.perform(post("/api/songs").header(KEY_HEADER, "test-key")
            .contentType(MediaType.APPLICATION_JSON).content("{not json"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void updateWithKey() throws Exception {
    when(songService.updateSong(eq(4), any())).thenReturn(song(4));

    mvc.perform(put("/api/songs/4").header(KEY_HEADER, "test-key")
            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(4));
  }

  @Test
  void updateMissingSongIs404() throws Exception {
    when(songService.updateSong(eq(4), any()))
        .thenThrow(new ResourceNotFoundException("Song 4 not found"));

    mvc.perform(put("/api/songs/4").header(KEY_HEADER, "test-key")
            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Song 4 not found"));
  }

  @Test
  void deleteWithoutKeyIs401() throws Exception {
    mvc.perform(delete("/api/songs/4")).andExpect(status().isUnauthorized());
    verify(songService, never()).deleteSong(4);
  }

  @Test
  void deleteWithKeyIs204() throws Exception {
    mvc.perform(delete("/api/songs/4").header(KEY_HEADER, "test-key"))
        .andExpect(status().isNoContent());
    verify(songService).deleteSong(4);
  }

  @Test
  void deleteMissingSongIs404() throws Exception {
    doThrow(new ResourceNotFoundException("Song 7 not found")).when(songService).deleteSong(7);

    mvc.perform(delete("/api/songs/7").header(KEY_HEADER, "test-key"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  // ---- CORS ----

  @Test
  void corsPreflightAllowsConfiguredOriginAndAdminHeader() throws Exception {
    mvc.perform(options("/api/songs/1")
            .header("Origin", "https://slides.example.org")
            .header("Access-Control-Request-Method", "DELETE")
            .header("Access-Control-Request-Headers", "X-Admin-Key"))
        .andExpect(status().isOk())
        .andExpect(header().string("Access-Control-Allow-Origin", "https://slides.example.org"));
  }

  @Test
  void corsPreflightRejectsUnknownOrigin() throws Exception {
    mvc.perform(options("/api/songs")
            .header("Origin", "https://evil.example.com")
            .header("Access-Control-Request-Method", "POST"))
        .andExpect(status().isForbidden());
  }
}
