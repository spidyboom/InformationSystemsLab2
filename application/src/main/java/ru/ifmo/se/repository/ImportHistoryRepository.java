package ru.ifmo.se.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ifmo.se.model.ImportHistory;
import ru.ifmo.se.model.User;
import java.util.List;

public interface ImportHistoryRepository extends JpaRepository<ImportHistory, Long> {
    List<ImportHistory> findByUserOrderByStartedAtDesc(User user);
    List<ImportHistory> findAllByOrderByStartedAtDesc();
}