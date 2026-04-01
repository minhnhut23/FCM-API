package com.project.fcm.event_service.repositories;

import com.project.fcm.event_service.models.Event;
import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.models.enums.OrganizerStatus;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
        @EntityGraph(attributePaths = { "images", "organizers" })
        Page<Event> findAllByIdIn(List<UUID> ids, Pageable pageable);

        Page<Event> findAllByOrderByStartDateDesc(Pageable pageable);

        @EntityGraph(attributePaths = { "images", "organizers" })
        Optional<Event> findWithDetailById(UUID id);

        @EntityGraph(attributePaths = { "organizers", "images" })
        Page<Event> findAllByOrganizers_ClubId(UUID clubId, Pageable pageable);

        boolean existsByName(String name);

        boolean existsByNameIgnoreCaseAndOrganizers_ClubIdAndEndDateGreaterThanEqual(
                        String name,
                        UUID clubId,
                        LocalDate date);

        @Query("""
                        SELECT CASE WHEN COUNT(e) > 0 THEN TRUE ELSE FALSE END
                        FROM Event e
                        JOIN e.organizers o
                        WHERE LOWER(e.name) = LOWER(:name)
                          AND o.clubId IN :clubIds
                          AND e.endDate >= :today
                        """)
        boolean existsByNameInAnyClub(
                        @Param("name") String name,
                        @Param("clubIds") List<UUID> clubIds,
                        @Param("today") LocalDate today);

        @Query("""
                            select distinct e
                            from Event e
                            join e.organizers o
                            where o.clubId in :clubIds
                              and o.status <> :excludedStatus
                              and (:eventStatus is null or e.status = :eventStatus)
                        """)
        Page<Event> findEventsByClubAndEventStatus(
                        @Param("clubIds") List<UUID> clubIds,
                        @Param("excludedStatus") OrganizerStatus excludedStatus,
                        @Param("eventStatus") EventStatus eventStatus,
                        Pageable pageable);

        @Query("""
                            select count(e) > 0
                            from Event e
                            join e.organizers o
                            where lower(e.name) = lower(:name)
                              and o.clubId = :clubId
                        """)
        boolean existsByNameAndClubId(
                        @Param("name") String name,
                        @Param("clubId") UUID clubId);

        @Query("""
                            select count(e) > 0
                            from Event e
                            join e.organizers o
                            where o.clubId = :clubId
                              and lower(trim(e.name)) = lower(trim(:name))
                              and e.endDate >= :today
                        """)
        boolean existsActiveEventInClub(
                        @Param("clubId") UUID clubId,
                        @Param("name") String name,
                        @Param("today") LocalDate today);

        @Query("""
                            select e
                            from Event e
                            where
                                (:keyword is null or :keyword = '' or
                                    lower(e.name) like lower(concat('%', :keyword, '%')) or
                                    lower(e.introduction) like lower(concat('%', :keyword, '%')) or
                                    lower(e.content) like lower(concat('%', :keyword, '%'))
                                )
                            and
                                (:status is null or :status = '' or e.status = :status)
                            and
                                (:fromDate is null or e.startDate >= :fromDate)
                            and
                                (:toDate is null or e.endDate <= :toDate)
                        """)
        Page<Event> getAllEventWithFilter(
                        @Param("keyword") String keyword,
                        @Param("status") EventStatus status,
                        @Param("fromDate") LocalDate fromDate,
                        @Param("toDate") LocalDate toDate,
                        Pageable pageable);

        @Modifying
        @Query("""
                            update Event e
                            set e.status = :ongoing
                            where e.status = :active
                              and (
                                   e.startDate < :today
                                   or (e.startDate = :today and e.startTime <= :now)
                              )
                        """)
        void autoStartEvents(
                        @Param("ongoing") EventStatus ongoing,
                        @Param("active") EventStatus active,
                        @Param("today") LocalDate today,
                        @Param("now") LocalTime now);

        @Modifying
        @Query("""
                            update Event e
                            set e.status = :ended
                            where e.status <> :ended
                              and (
                                e.endDate < :today
                                or (e.endDate = :today and e.endTime < :now)
                              )
                        """)
        void autoEndEvents(
                        @Param("ended") EventStatus ended,
                        @Param("today") LocalDate today,
                        @Param("now") LocalTime now);

        @Query("""
                            select e.id
                            from Event e
                            where e.status = :ended
                        """)
        List<UUID> findEndedEventIds(@Param("ended") EventStatus ended);

}
