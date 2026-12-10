package dev.liaskarllate.finmathly.registry.index;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IndexRepository extends JpaRepository<Index, UUID> {
}
