package com.lauracercas.moviecards.unittest.util;

import com.lauracercas.moviecards.controller.ActorForm;
import com.lauracercas.moviecards.util.ActorDateValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ActorDateValidatorTest {

    private final ActorDateValidator validator = new ActorDateValidator();

    @Test
    void shouldAcceptActorWithoutDeathDate() {
        ActorForm actor = actorWithDates(LocalDate.now().minusYears(20), null);

        assertFalse(validate(actor).hasErrors());
    }

    @ParameterizedTest
    @MethodSource("validDeathDates")
    void shouldAcceptDeathDateBetweenBirthAndToday(LocalDate deathDate) {
        ActorForm actor = actorWithDates(LocalDate.now().minusYears(20), deathDate);

        assertFalse(validate(actor).hasErrors());
    }

    private static Stream<LocalDate> validDeathDates() {
        return Stream.of(LocalDate.now().minusYears(20), LocalDate.now().minusDays(1), LocalDate.now());
    }

    @Test
    void shouldAcceptDeathDateWhenBirthDateIsUnknown() {
        ActorForm actor = actorWithDates(null, LocalDate.now());

        assertFalse(validate(actor).hasErrors());
    }

    @Test
    void shouldRejectDeathDateBeforeBirth() {
        LocalDate birthDate = LocalDate.now().minusYears(20);
        Errors errors = validate(actorWithDates(birthDate, birthDate.minusDays(1)));

        assertEquals(1, errors.getErrorCount());
        assertEquals("deathDate.beforeBirth", errors.getFieldError("deathDate").getCode());
    }

    @Test
    void shouldRejectDeathDateAfterToday() {
        Errors errors = validate(actorWithDates(LocalDate.now().minusYears(20), LocalDate.now().plusDays(1)));

        assertEquals(1, errors.getErrorCount());
        assertEquals("deathDate.future", errors.getFieldError("deathDate").getCode());
    }

    private Errors validate(ActorForm actor) {
        Errors errors = new BeanPropertyBindingResult(actor, "actor");
        validator.validate(actor, errors);
        return errors;
    }

    private ActorForm actorWithDates(LocalDate birthDate, LocalDate deathDate) {
        ActorForm actor = new ActorForm();
        actor.setBirthDate(toDate(birthDate));
        actor.setDeathDate(toDate(deathDate));
        return actor;
    }

    private Date toDate(LocalDate date) {
        return date == null ? null : Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
