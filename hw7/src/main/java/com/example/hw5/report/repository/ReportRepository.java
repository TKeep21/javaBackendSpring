package com.example.hw5.report.repository;

import com.example.hw5.report.entity.ReportEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface ReportRepository extends ReactiveCrudRepository<ReportEntity, Long> {

    Mono<ReportEntity> findByPeriodStartAndPeriodEnd(LocalDate periodStart, LocalDate periodEnd);

    Flux<ReportEntity> findAllByOrderByPeriodStartDescPeriodEndDesc();

    @Modifying
    @Query("""
            update reports
            set status = :status,
                body = :body,
                error_message = :errorMessage,
                updated_at = :updatedAt
            where period_start = :periodStart
              and period_end = :periodEnd
              and request_id = :requestId
            """)
    Mono<Integer> updateCurrentRequest(@Param("periodStart") LocalDate periodStart,
                                       @Param("periodEnd") LocalDate periodEnd,
                                       @Param("requestId") String requestId,
                                       @Param("status") String status,
                                       @Param("body") String body,
                                       @Param("errorMessage") String errorMessage,
                                       @Param("updatedAt") LocalDateTime updatedAt);
}
