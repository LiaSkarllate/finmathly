package dev.liaskarllate.finmathly.registry.modality;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ModalityRepository extends JpaRepository<Modality, UUID> {
}
