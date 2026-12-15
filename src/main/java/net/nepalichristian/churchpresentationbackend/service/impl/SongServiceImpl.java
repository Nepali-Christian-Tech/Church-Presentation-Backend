package net.nepalichristian.churchpresentationbackend.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import net.nepalichristian.churchpresentationbackend.dto.SongDTO;
import net.nepalichristian.churchpresentationbackend.dto.SongSummaryDTO;
import net.nepalichristian.churchpresentationbackend.entity.Song;
import net.nepalichristian.churchpresentationbackend.exception.ResourceNotFoundException;
import net.nepalichristian.churchpresentationbackend.repository.SongRepository;
import net.nepalichristian.churchpresentationbackend.service.SongService;
import net.nepalichristian.churchpresentationbackend.specification.SongSpecification;
import net.nepalichristian.churchpresentationbackend.config.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SongServiceImpl implements SongService {

  private static final Sort BY_ID = Sort.by("id");

  private final SongRepository songRepository;

  public SongServiceImpl(SongRepository songRepository) {
    this.songRepository = songRepository;
  }

  @Override
  @Cacheable(CacheConfig.SONGS)
  public List<SongDTO> getAllSongs() {
    return songRepository.findAllByDeletedAtIsNull(BY_ID).stream().map(SongDTO::toDto).toList();
  }

  @Override
  @Cacheable(CacheConfig.SONG_SUMMARIES)
  public List<SongSummaryDTO> getSongSummaries() {
    return songRepository.findAllSummaries();
  }

  @Override
  @Cacheable(CacheConfig.SONG)
  public SongDTO getSong(int id) {
    return SongDTO.toDto(findActive(id));
  }

  @Override
  @Transactional
  @CacheEvict(cacheNames = {CacheConfig.SONGS, CacheConfig.SONG_SUMMARIES, CacheConfig.SONG,
      CacheConfig.SONG_SEARCH}, allEntries = true)
  public SongDTO createSong(SongDTO songDTO) {
    LocalDateTime now = LocalDateTime.now();
    Song song = new Song();
    applyFields(songDTO, song);
    song.setCreatedAt(now);
    song.setUpdatedAt(now);
    return SongDTO.toDto(songRepository.save(song));
  }

  @Override
  @Transactional
  @CacheEvict(cacheNames = {CacheConfig.SONGS, CacheConfig.SONG_SUMMARIES, CacheConfig.SONG,
      CacheConfig.SONG_SEARCH}, allEntries = true)
  public SongDTO updateSong(int id, SongDTO songDTO) {
    Song song = findActive(id);
    applyFields(songDTO, song);
    song.setUpdatedAt(LocalDateTime.now());
    return SongDTO.toDto(songRepository.save(song));
  }

  @Override
  @Transactional
  @CacheEvict(cacheNames = {CacheConfig.SONGS, CacheConfig.SONG_SUMMARIES, CacheConfig.SONG,
      CacheConfig.SONG_SEARCH}, allEntries = true)
  public void deleteSong(int id) {
    Song song = findActive(id);
    LocalDateTime now = LocalDateTime.now();
    song.setDeletedAt(now);
    song.setUpdatedAt(now);
    songRepository.save(song);
  }

  @Override
  @Cacheable(cacheNames = CacheConfig.SONG_SEARCH,
      key = "#root.methodName + T(java.util.Arrays).toString(#root.args)")
  public List<SongDTO> searchSongsByTitle(String title) {
    Specification<Song> spec = SongSpecification.notDeleted()
        .and(SongSpecification.titleContains(title));
    return songRepository.findAll(spec, BY_ID).stream().map(SongDTO::toDto).toList();
  }

  @Override
  @Cacheable(cacheNames = CacheConfig.SONG_SEARCH,
      key = "#root.methodName + T(java.util.Arrays).toString(#root.args)")
  public List<SongSummaryDTO> searchSongs(String query) {
    Specification<Song> spec = SongSpecification.notDeleted()
        .and(SongSpecification.anyFieldContains(query));
    return songRepository.findAll(spec, BY_ID).stream()
        .map(s -> new SongSummaryDTO(s.getId(), s.getSongCode(), s.getTitle()))
        .toList();
  }

  @Override
  @Cacheable(cacheNames = CacheConfig.SONG_SEARCH,
      key = "#root.methodName + T(java.util.Arrays).toString(#root.args)")
  public List<SongDTO> advancedSearch(String title, String songCode, String lyrics) {
    Specification<Song> spec = SongSpecification.notDeleted()
        .and(SongSpecification.titleContains(title))
        .and(SongSpecification.songCodeContains(songCode))
        .and(SongSpecification.lyricsContains(lyrics));
    return songRepository.findAll(spec, BY_ID).stream().map(SongDTO::toDto).toList();
  }

  private Song findActive(int id) {
    return songRepository.findByIdAndDeletedAtIsNull(id)
        .orElseThrow(() -> new ResourceNotFoundException("Song " + id + " not found"));
  }

  private static void applyFields(SongDTO source, Song target) {
    target.setSongCode(trimToNull(source.getSongCode()));
    target.setTitle(source.getTitle().trim());
    target.setUrl(trimToNull(source.getUrl()));
    target.setLyrics(source.getLyrics());
  }

  private static String trimToNull(String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}
