package ar.uba.fi.ingsoft1.todo_template.field;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

public interface FieldRepository extends JpaRepository<Field, Long>, JpaSpecificationExecutor<Field> {

    boolean existsByNameAndZoneAndAddress(String name, String zone, String address);
    Optional<Field> findByNameAndZoneAndAddress(String name, String zone, String address);
    @Query("""
    SELECT f FROM Field f
    WHERE NOT EXISTS (
        SELECT 1 FROM Reservation r
        WHERE r.field = f AND r.date = :date AND (
            :startHour < r.endHour AND :endHour > r.startHour
        )
    )
""")
Page<Field> findAvailableFields(
        @Param("date") LocalDate date,
        @Param("startHour") LocalTime startHour,
        @Param("endHour") LocalTime endHour,
        Pageable pageable
);

    Page<Field> findAllByActiveTrue(Pageable pageable);
}
