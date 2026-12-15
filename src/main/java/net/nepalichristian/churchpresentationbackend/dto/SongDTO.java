package net.nepalichristian.churchpresentationbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.nepalichristian.churchpresentationbackend.entity.Song;

/**
 * Full song representation (including lyrics). Used for GET /api/songs, GET /api/songs/{id} and as
 * the request body for POST/PUT. The {@code id} is ignored on input.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SongDTO implements Serializable {

  private static final long serialVersionUID = 1L;

  private Integer id;

  @Size(max = 50, message = "must be at most 50 characters")
  private String songCode;

  @NotBlank(message = "is required")
  @Size(max = 500, message = "must be at most 500 characters")
  private String title;

  @Size(max = 2000, message = "must be at most 2000 characters")
  private String url;

  @NotBlank(message = "is required")
  private String lyrics;

  public static SongDTO toDto(Song song) {
    return SongDTO.builder()
        .id(song.getId())
        .songCode(song.getSongCode())
        .title(song.getTitle())
        .url(song.getUrl())
        .lyrics(song.getLyrics())
        .build();
  }
}
