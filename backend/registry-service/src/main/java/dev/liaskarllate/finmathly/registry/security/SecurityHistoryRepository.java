package dev.liaskarllate.finmathly.registry.security;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityHistoryRepository extends JpaRepository<SecurityHistory, UUID> {
}
