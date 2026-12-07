package dev.liaskarllate.finmathly.registry.index;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import dev.liaskarllate.finmathly.registry.outbox.Outbox;

public interface IndexValueHistoryRepository extends JpaRepository<IndexValueHistory, UUID>, Outbox {

    @Override
    @Query(nativeQuery = true, value = """
            SELECT * FROM index_value_history WHERE published_at IS NULL
            ORDER BY created_at LIMIT :batch FOR UPDATE SKIP LOCKED
            """)
    List<IndexValueHistory> findPendingToPublish(int batch);

    List<IndexValueHistory> findByIndexValueOrderByVersionDesc(IndexValue indexValue);
}
