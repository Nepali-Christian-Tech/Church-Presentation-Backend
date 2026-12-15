package net.nepalichristian.churchpresentationbackend.specification;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SongSpecificationTest {

  @Test
  void likePatternIsLowercasedTrimmedAndWrapped() {
    assertThat(SongSpecification.likePattern("  Amazing GRACE ")).isEqualTo("%amazing grace%");
  }

  @Test
  void likePatternEscapesWildcards() {
    assertThat(SongSpecification.likePattern("50%_off\\")).isEqualTo("%50\\%\\_off\\\\%");
  }

  @Test
  void likePatternKeepsNepaliText() {
    assertThat(SongSpecification.likePattern("येशू")).isEqualTo("%येशू%");
  }
}
