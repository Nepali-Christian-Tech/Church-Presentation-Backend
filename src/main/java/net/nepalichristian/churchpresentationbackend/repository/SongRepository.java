package net.nepalichristian.churchpresentationbackend.repository;

import java.util.List;
import java.util.Optional;
import net.nepalichristian.churchpresentationbackend.dto.SongSummaryDTO;
import net.nepalichristian.churchpresentationbackend.entity.Song;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface SongRepository extends JpaRepository<Song, Integer>, JpaSpecificationExecutor<Song> {

  List<Song> findAllByDeletedAtIsNull(Sort sort);

  Optional<Song> findByIdAndDeletedAtIsNull(Integer id);

  @Query("SELECT new net.nepalichristian.churchpresentationbackend.dto.SongSummaryDTO(s.id, s.songCode, s.title)"
      + " FROM Song s WHERE s.deletedAt IS NULL ORDER BY s.id")
  List<SongSummaryDTO> findAllSummaries();
}
