package com.zbank.creditscore.repository;

import com.zbank.creditscore.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, Long> {

    Optional<ProcessedEvent> findById(Long eventId);

    boolean existsById(Long eventId);

    boolean existsByEventId(Long aLong);
}
