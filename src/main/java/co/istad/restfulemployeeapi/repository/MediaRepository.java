package co.istad.restfulemployeeapi.repository;

import co.istad.restfulemployeeapi.domain.Media;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaRepository extends JpaRepository<Media, Long> {
}
