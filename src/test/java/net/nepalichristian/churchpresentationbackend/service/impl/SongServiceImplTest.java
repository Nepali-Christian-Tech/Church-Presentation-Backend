package net.nepalichristian.churchpresentationbackend.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import net.nepalichristian.churchpresentationbackend.dto.SongDTO;
import net.nepalichristian.churchpresentationbackend.dto.SongSummaryDTO;
import net.nepalichristian.churchpresentationbackend.entity.Song;
import net.nepalichristian.churchpresentationbackend.exception.ResourceNotFoundException;
import net.nepalichristian.churchpresentationbackend.repository.SongRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class SongServiceImplTest {

  @Mock
  private SongRepository songRepository;

  private SongServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new SongServiceImpl(songRepository);
  }

  private static Song existing(int id) {
    LocalDateTime created = LocalDateTime.of(2024, 1, 1, 0, 0);
    return Song.builder().id(id).songCode("b" + id).title("Old").url("http://old").lyrics("old")
        .createdAt(created).updatedAt(created).build();
  }

  @Test
  void createSongMapsAllFieldsAndSetsTimestamps() {
    when(songRepository.save(any(Song.class))).thenAnswer(inv -> {
      Song s = inv.getArgument(0);
      s.setId(42);
      return s;
    });
    SongDTO input = SongDTO.builder().id(999).songCode(" b100 ").title("  Amazing Grace ")
        .url("https://example.org/s").lyrics("Verse 1\nline").build();
    LocalDateTime before = LocalDateTime.now();

    SongDTO result = service.createSong(input);

    ArgumentCaptor<Song> captor = ArgumentCaptor.forClass(Song.class);
    verify(songRepository).save(captor.capture());
    Song saved = captor.getValue();
    assertThat(saved.getSongCode()).isEqualTo("b100");
    assertThat(saved.getTitle()).isEqualTo("Amazing Grace");
    assertThat(saved.getUrl()).isEqualTo("https://example.org/s");
    assertThat(saved.getLyrics()).isEqualTo("Verse 1\nline");
    assertThat(saved.getCreatedAt()).isNotNull().isAfterOrEqualTo(before);
    assertThat(saved.getUpdatedAt()).isEqualTo(saved.getCreatedAt());
    assertThat(saved.getDeletedAt()).isNull();

    // client-supplied id is ignored; the generated one is returned
    assertThat(result.getId()).isEqualTo(42);
    assertThat(result.getTitle()).isEqualTo("Amazing Grace");
  }

  @Test
  void createSongStoresBlankOptionalFieldsAsNull() {
    when(songRepository.save(any(Song.class))).thenAnswer(inv -> inv.getArgument(0));

    service.createSong(SongDTO.builder().songCode("  ").url("").title("t").lyrics("l").build());

    ArgumentCaptor<Song> captor = ArgumentCaptor.forClass(Song.class);
    verify(songRepository).save(captor.capture());
    assertThat(captor.getValue().getSongCode()).isNull();
    assertThat(captor.getValue().getUrl()).isNull();
  }

  @Test
  void updateSongChangesFieldsKeepsCreatedAt() {
    Song song = existing(3);
    when(songRepository.findByIdAndDeletedAtIsNull(3)).thenReturn(Optional.of(song));
    when(songRepository.save(any(Song.class))).thenAnswer(inv -> inv.getArgument(0));

    SongDTO result = service.updateSong(3,
        SongDTO.builder().songCode("b3").title("New").lyrics("new").build());

    assertThat(result.getTitle()).isEqualTo("New");
    assertThat(song.getLyrics()).isEqualTo("new");
    assertThat(song.getUrl()).isNull();
    assertThat(song.getCreatedAt()).isEqualTo(LocalDateTime.of(2024, 1, 1, 0, 0));
    assertThat(song.getUpdatedAt()).isAfter(song.getCreatedAt());
  }

  @Test
  void updateMissingSongThrowsNotFound() {
    when(songRepository.findByIdAndDeletedAtIsNull(8)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.updateSong(8,
        SongDTO.builder().title("t").lyrics("l").build()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Song 8 not found");
    verify(songRepository, never()).save(any());
  }

  @Test
  void deleteSongIsSoftDelete() {
    Song song = existing(5);
    when(songRepository.findByIdAndDeletedAtIsNull(5)).thenReturn(Optional.of(song));

    service.deleteSong(5);

    assertThat(song.getDeletedAt()).isNotNull();
    verify(songRepository).save(song);
    verify(songRepository, never()).delete(any(Song.class));
    verify(songRepository, never()).deleteById(any());
  }

  @Test
  void deleteAlreadyDeletedSongThrowsNotFound() {
    when(songRepository.findByIdAndDeletedAtIsNull(6)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.deleteSong(6)).isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void getSongOnlyReturnsActiveSongs() {
    when(songRepository.findByIdAndDeletedAtIsNull(1)).thenReturn(Optional.of(existing(1)));
    when(songRepository.findByIdAndDeletedAtIsNull(2)).thenReturn(Optional.empty());

    assertThat(service.getSong(1).getTitle()).isEqualTo("Old");
    assertThatThrownBy(() -> service.getSong(2)).isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void getAllSongsUsesNonDeletedQuery() {
    when(songRepository.findAllByDeletedAtIsNull(any(Sort.class)))
        .thenReturn(List.of(existing(1), existing(2)));

    assertThat(service.getAllSongs()).extracting(SongDTO::getId).containsExactly(1, 2);
    verify(songRepository, never()).findAll();
  }

  @Test
  void summariesComeFromRepository() {
    List<SongSummaryDTO> summaries = List.of(new SongSummaryDTO(1, "b1", "t"));
    when(songRepository.findAllSummaries()).thenReturn(summaries);

    assertThat(service.getSongSummaries()).isEqualTo(summaries);
  }
}
