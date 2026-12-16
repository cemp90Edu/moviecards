package com.lauracercas.moviecards.util;

import com.lauracercas.moviecards.controller.ActorForm;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class ActorDateValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return ActorForm.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        ActorForm actor = (ActorForm) target;
        if (actor.getDeathDate() == null) {
            return;
        }

        LocalDate deathDate = toLocalDate(actor.getDeathDate());
        if (deathDate.isAfter(LocalDate.now())) {
            errors.rejectValue("deathDate", "deathDate.future",
                    "La fecha de fallecimiento no puede ser posterior a hoy.");
        }
        if (actor.getBirthDate() != null && deathDate.isBefore(toLocalDate(actor.getBirthDate()))) {
            errors.rejectValue("deathDate", "deathDate.beforeBirth",
                    "La fecha de fallecimiento no puede ser anterior a la fecha de nacimiento.");
        }
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
