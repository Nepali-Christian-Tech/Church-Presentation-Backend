package net.nepalichristian.churchpresentationbackend.dto;

import java.io.Serializable;

/**
 * Lightweight song representation without lyrics, used for lists and search results.
 */
public record SongSummaryDTO(Integer id, String songCode, String title) implements Serializable {

  private static final long serialVersionUID = 1L;
}
