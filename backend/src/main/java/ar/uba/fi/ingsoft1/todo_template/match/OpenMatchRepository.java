package ar.uba.fi.ingsoft1.todo_template.match;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.uba.fi.ingsoft1.todo_template.user.User;

import org.springframework.data.domain.Pageable;

public interface OpenMatchRepository extends JpaRepository<OpenMatch, Long> {
    @Query("SELECT m FROM open_matches m JOIN FETCH m.reservation r JOIN FETCH m.players WHERE m.reservation = r AND SIZE(m.players) < m.maxPlayers AND r.date > :currentDate OR (r.date = :currentDate AND r.startHour >= :currentTime)")
    Page<OpenMatch> findAllAvailableMatches(@Param("currentDate") LocalDate currentDate,
            @Param("currentTime") LocalTime currentTime, Pageable pageable);
    
    @Query("SELECT DISTINCT m FROM open_matches m " +
            "JOIN FETCH m.players p " + 
            "JOIN FETCH m.reservation r " +
            "WHERE :player MEMBER OF m.players " + 
            "AND r.date > :currentDate " +
            "OR (r.date = :currentDate AND r.startHour >= :currentTime)")
    Page<OpenMatch> findFutureMatchesByPlayer(User player, Pageable pageable,
            @Param("currentDate") LocalDate currentDate, @Param("currentTime") LocalTime currentTime);
    
    @Query("SELECT m FROM open_matches m JOIN FETCH m.players p WHERE :player MEMBER OF m.players ORDER BY m.reservation.date, m.reservation.startHour")
    Page<OpenMatch> findAllMatchesByPlayer(User player, Pageable pageable);

    
        
    
}
