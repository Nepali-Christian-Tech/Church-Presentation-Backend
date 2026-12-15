package net.nepalichristian.churchpresentationbackend.controller;

import jakarta.validation.Valid;
import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.SongDTO;
import net.nepalichristian.churchpresentationbackend.dto.SongSummaryDTO;
import net.nepalichristian.churchpresentationbackend.service.SongService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/songs")
public class SongController {

  private final SongService songService;

  public SongController(SongService songService) {
    this.songService = songService;
  }

  /** All songs with lyrics (kept for compatibility; prefer /summary + /{id}). */
  @GetMapping
  public List<SongDTO> getAllSongs() {
    return songService.getAllSongs();
  }

  /** All songs without lyrics: [{id, songCode, title}]. */
  @GetMapping("/summary")
  public List<SongSummaryDTO> getSongSummaries() {
    return songService.getSongSummaries();
  }

  @GetMapping("/{id:\\d+}")
  public SongDTO getSong(@PathVariable int id) {
    return songService.getSong(id);
  }

  @PostMapping
  public ResponseEntity<SongDTO> createSong(@Valid @RequestBody SongDTO songDTO) {
    return ResponseEntity.status(HttpStatus.CREATED).body(songService.createSong(songDTO));
  }

  @PutMapping("/{id:\\d+}")
  public SongDTO updateSong(@PathVariable int id, @Valid @RequestBody SongDTO songDTO) {
    return songService.updateSong(id, songDTO);
  }

  @DeleteMapping("/{id:\\d+}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteSong(@PathVariable int id) {
    songService.deleteSong(id);
  }

  /**
   * {@code ?q=} searches title, song code and lyrics and returns summaries. The legacy
   * {@code ?title=} parameter still returns full songs matching the title.
   */
  @GetMapping("/search")
  public List<?> search(@RequestParam(required = false) String q,
      @RequestParam(required = false) String title) {
    if (q != null && !q.isBlank()) {
      return songService.searchSongs(q);
    }
    if (title != null) {
      return songService.searchSongsByTitle(title);
    }
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
        "Provide a 'q' (or legacy 'title') query parameter");
  }

  @GetMapping("/search/advanced")
  public List<SongDTO> advancedSearch(
      @RequestParam(required = false) String title,
      @RequestParam(required = false) String songCode,
      @RequestParam(required = false) String lyrics) {
    return songService.advancedSearch(title, songCode, lyrics);
  }
}
