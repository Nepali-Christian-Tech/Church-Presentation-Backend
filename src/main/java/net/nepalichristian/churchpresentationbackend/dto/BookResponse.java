package net.nepalichristian.churchpresentationbackend.dto;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Book metadata. {@code chapter} is the number of distinct chapters stored for the book, which
 * includes chapter 0 (the book introduction).
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class BookResponse implements Serializable {

  private static final long serialVersionUID = 1L;

  private Integer bookId;
  private String testament;
  private String bookNepali;
  private String bookEnglish;
  private String bookShort;
  private Long chapter;
}
