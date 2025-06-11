package ar.uba.fi.ingsoft1.todo_template.field;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.jpa.domain.Specification;

import ar.uba.fi.ingsoft1.todo_template.match.OpenMatch;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

public class FieldEspecification {
    public static Specification<Field> byZone(String zone) {
        return (root, query, criteriaBuilder) -> zone == null ? null : criteriaBuilder.equal(root.get("zone"), zone);
    }
    public static Specification<Field> priceLowerThan(Double price) {
        return (root, query, criteriaBuilder) -> price == null ? null : criteriaBuilder.lessThan(root.get("pricePerHour"), price);
    }

    public static Specification<Field> priceGreaterThan(Double price) {
        return (root, query, criteriaBuilder) -> price == null ? null : criteriaBuilder.greaterThan(root.get("pricePerHour"), price);
    }

    public static Specification<Field> isCovered(Boolean covered) {
        return (root, query, criteriaBuilder) -> covered == null ? null
                : criteriaBuilder.equal(root.get("covered"), covered);
    }

    public static Specification<Field> hasGrassType(GrassType grassType) {
        return (root, query, criteriaBuilder) -> grassType == null ? null
                : criteriaBuilder.equal(root.get("grass"), grassType);
    }

    public static Specification<Field> isActive() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("active"), true);
    }

    public static Specification<Field> hasIllumination(Boolean ilumination) {
        return (root, query, criteriaBuilder) -> ilumination == null ? null
                : criteriaBuilder.equal(root.get("ilumination"), ilumination);
    }

    public static Specification<Field> ratingHigherThan(Double rating) {
        return (root, query, criteriaBuilder) -> rating == null ? null
                : criteriaBuilder.greaterThanOrEqualTo(root.get("rating"), rating);
    }

    public static Specification<Field> ratingLowerThan(Double rating) {
        return (root, query, criteriaBuilder) -> rating == null ? null
                : criteriaBuilder.lessThanOrEqualTo(root.get("rating"), rating);
    }

    public static Specification<Field> byOwner(User owner) {
        return (root, query, criteriaBuilder) -> owner == null ? null
                : criteriaBuilder.equal(root.get("owner"), owner);
    }

    public static Specification<Field> hasOpenMatches(Boolean hasOpenMatches) {
        return (root, query, criteriaBuilder) -> {
            if (hasOpenMatches == null) {
                return null;
            }
            if (query != null) {
                query.distinct(true);
            }
            LocalDate today = LocalDate.now();
            LocalTime now = LocalTime.now();
            Join<Field, Reservation> reservationJoin = root.join("reservations", JoinType.INNER);
            Join<Reservation, OpenMatch> openMatchJoin = criteriaBuilder.treat(
                reservationJoin.join("match"), OpenMatch.class
            );

            Path<LocalDate> datePath = reservationJoin.get("date");
            Path<LocalTime> timePath = reservationJoin.get("startHour");

            Predicate futureDate = criteriaBuilder.greaterThan(datePath, today);
            Predicate sameDateFutureTime = criteriaBuilder.and(
                criteriaBuilder.equal(datePath, today),
                criteriaBuilder.greaterThan(timePath, now)
            );

            Predicate isInFuture = criteriaBuilder.or(futureDate, sameDateFutureTime);
            Expression<Integer> currentPlayers = criteriaBuilder.size(openMatchJoin.get("players"));
            Predicate isNotFull = criteriaBuilder.lessThan(currentPlayers, openMatchJoin.get("maxPlayers"));
            return criteriaBuilder.and(isInFuture, isNotFull);
        };
    }
}
