package com.lauracercas.moviecards.integrationtest.repositories;

import com.lauracercas.moviecards.model.Actor;
import com.lauracercas.moviecards.repositories.ActorJPA;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Autor: Laura Cercas Ramos
 * Proyecto: TFM Integración Continua con GitHub Actions
 * Fecha: 04/06/2024
 */
@DataJpaTest
public class ActorJPAIT {

    @Autowired
    private ActorJPA actorJPA;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void testSaveActor() {
        Actor actor = new Actor();
        actor.setName("actor");
        actor.setBirthDate(date(1970, 1, 2));
        Date deathDate = date(2000, 2, 3);
        actor.setDeathDate(deathDate);
        actor.setCountry("spain");

        Actor savedActor = actorJPA.save(actor);

        assertNotNull(savedActor.getId());
        Integer id = savedActor.getId();
        entityManager.flush();
        entityManager.clear();

        Optional<Actor> foundActor = actorJPA.findById(id);

        assertTrue(foundActor.isPresent());
        assertEquals(savedActor, foundActor.get());
        assertEquals(deathDate, foundActor.get().getDeathDate());
    }

    @Test
    public void testFindById() {
        Actor actor = new Actor();
        actor.setName("actor");
        actor.setBirthDate(new Date());
        Actor savedActor = actorJPA.save(actor);
        Integer id = savedActor.getId();
        entityManager.flush();
        entityManager.clear();

        Optional<Actor> foundActor = actorJPA.findById(id);

        assertTrue(foundActor.isPresent());
        assertEquals(savedActor, foundActor.get());
        assertNull(foundActor.get().getDeathDate());
    }

    @Test
    public void shouldUpdateAndClearDeathDate() {
        Actor actor = new Actor();
        actor.setName("actor");
        actor.setDeathDate(date(2000, 2, 3));
        Integer id = actorJPA.saveAndFlush(actor).getId();
        entityManager.clear();

        Actor savedActor = actorJPA.findById(id).orElseThrow();
        Date updatedDate = date(2001, 3, 4);
        savedActor.setDeathDate(updatedDate);
        actorJPA.saveAndFlush(savedActor);
        entityManager.clear();

        Actor updatedActor = actorJPA.findById(id).orElseThrow();
        assertEquals(updatedDate, updatedActor.getDeathDate());
        updatedActor.setDeathDate(null);
        actorJPA.saveAndFlush(updatedActor);
        entityManager.clear();

        assertNull(actorJPA.findById(id).orElseThrow().getDeathDate());
    }

    private Date date(int year, int month, int day) {
        return Date.from(LocalDate.of(year, month, day).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
