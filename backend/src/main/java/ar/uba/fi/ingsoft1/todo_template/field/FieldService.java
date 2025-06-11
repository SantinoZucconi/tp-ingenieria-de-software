package ar.uba.fi.ingsoft1.todo_template.field;

import ar.uba.fi.ingsoft1.todo_template.common.exception.InsufficientPermitionException;
import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import ar.uba.fi.ingsoft1.todo_template.user.User;
import lombok.AllArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.time.temporal.ChronoUnit;
@Service
@Transactional
@AllArgsConstructor
public class FieldService {

    private final FieldRepository fieldRepository;
    private final ReservationRepository reservationRepository;
    private final FieldMapper fieldMapper;

    Page<Field> getActiveFields(Pageable pageable) {
        return fieldRepository.findAll(pageable);
    }

    public Field getField(Long id) throws ItemNotFoundException {
        return fieldRepository.findById(id).orElseThrow(() -> new ItemNotFoundException("field"));
    }

    public Page<Field> getFieldsByFreeTimes(Pageable pageable, LocalDate date, LocalTime startHour, LocalTime endHour) {
        return fieldRepository
                .findAvailableFields(date,startHour, endHour, pageable);
    }

    Field createField(FieldCreateDTO fieldCreate, User user) throws ItemNotFoundException {
        boolean exists = fieldRepository.existsByNameAndZoneAndAddress(fieldCreate.name(), fieldCreate.zone(), fieldCreate.address());
        if (!exists) {
            return fieldRepository.save(fieldCreate.asField(user));
        } else {
            throw new IllegalArgumentException("Field with the same name and direction already exists");
        }
    }


    Field updateField(long id, FieldUpdateDTO fieldUpdate, User user) throws ItemNotFoundException, InsufficientPermitionException {
        Optional<Field> maybeField = fieldRepository.findById(id);
        if (maybeField.isEmpty()) {
            throw new ItemNotFoundException("Field");
        }
        Field field = maybeField.get();
        if (!field.getOwner().equals(user)) {
            throw new InsufficientPermitionException("Only the field owner can update the field");
        }
        Optional<Field> maybeExistingField = fieldRepository.findByNameAndZoneAndAddress(fieldUpdate.name(), 
                fieldUpdate.zone(), fieldUpdate.address());
        if (maybeExistingField.isPresent() && !maybeExistingField.get().getId().equals(id)) {
            throw new IllegalArgumentException("Field with the same name and direction already exists");
        }
        fieldMapper.toField(fieldUpdate, field);
        return fieldRepository.save(field);
    }

    
    void deleteField(long id, User user) throws ItemNotFoundException, InsufficientPermitionException {
        Optional<Field> maybeField = fieldRepository.findById(id);
        if (maybeField.isEmpty()) {
            throw new ItemNotFoundException("Field");
        }
        Field field = maybeField.get();
        if (!field.getOwner().equals(user)) {
            throw new InsufficientPermitionException("Only the field owner can delete the field");
        }
        if (field.hasFutureReservations()) {
            throw new IllegalArgumentException("Cannot delete field with future reservations");
        }
        fieldRepository.deleteById(id);
    }

    public void removeGame(Field field, LocalDate date, LocalTime startHour, LocalTime endHour) throws ItemNotFoundException {
       Reservation reservedTimes = new Reservation(date, startHour, endHour);
        field.removeGame(reservedTimes);
        fieldRepository.save(field);
    }

    public byte[] getFieldImage(Long id) throws ItemNotFoundException {
        Field field = getField(id);
        return field.getImage() != null ? field.getImage() : new byte[0];
        
    }

    public List<LocalTime[]> getAvailableTimes(long id, LocalDate date, int duratio) throws ItemNotFoundException {
        Field field = getField(id);
        Duration duration = Duration.of(duratio, ChronoUnit.HOURS);
        List<Reservation> reservationsToday = reservationRepository.findByFieldIdAndDate(id, date);
        return field.getAvailableTimes(date, reservationsToday, duration);
    }

    public Page<Field> getFieldsByCriteria(
            Pageable pageable,
            String zone,
            Double priceLowerThan,
            Double priceGreaterThan,
            Boolean covered,
            GrassType grassType,
            Boolean ilumination,
            Double ratingHigherThan,
            Double ratingLowerThan,
            Boolean hasOpenMatches
    ) {
        Specification<Field> spec = FieldEspecification.isActive()
                .and(FieldEspecification.byZone(zone))
                .and(FieldEspecification.priceLowerThan(priceLowerThan))
                .and(FieldEspecification.priceGreaterThan(priceGreaterThan))
                .and(FieldEspecification.isCovered(covered))
                .and(FieldEspecification.hasGrassType(grassType))
                .and(FieldEspecification.hasIllumination(ilumination))
                .and(FieldEspecification.ratingHigherThan(ratingHigherThan))
                .and(FieldEspecification.ratingLowerThan(ratingLowerThan))
                .and(FieldEspecification.hasOpenMatches(hasOpenMatches));
        return fieldRepository.findAll(spec, pageable);
    }

    public Page<Field> getFieldsOwnedByAdmin(Pageable pageable , User user) {
        Specification<Field> spec = FieldEspecification.byOwner(user);
        return fieldRepository.findAll(spec, pageable);
    }
}