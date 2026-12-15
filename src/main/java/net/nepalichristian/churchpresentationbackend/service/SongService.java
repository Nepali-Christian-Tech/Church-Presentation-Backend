package net.nepalichristian.churchpresentationbackend.service;

import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.SongDTO;
import net.nepalichristian.churchpresentationbackend.dto.SongSummaryDTO;

public interface SongService {

  /** All non-deleted songs including lyrics. */
  List<SongDTO> getAllSongs();

  /** All non-deleted songs without lyrics. */
  List<SongSummaryDTO> getSongSummaries();

  SongDTO getSong(int id);

  SongDTO createSong(SongDTO songDTO);

  SongDTO updateSong(int id, SongDTO songDTO);

  /** Soft-deletes the song by setting {@code deletedAt}. */
  void deleteSong(int id);

  List<SongDTO> searchSongsByTitle(String title);

  /** Case-insensitive search across title, song code and lyrics. */
  List<SongSummaryDTO> searchSongs(String query);

  List<SongDTO> advancedSearch(String title, String songCode, String lyrics);
}
