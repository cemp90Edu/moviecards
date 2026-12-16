package com.lauracercas.moviecards.controller;

import com.lauracercas.moviecards.model.Actor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

public class ActorForm {
    private Integer id;
    private String name;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthDate;

    private String country;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Actor toActor() {
        Actor actor = new Actor();
        actor.setId(id);
        actor.setName(name);
        actor.setBirthDate(birthDate);
        actor.setCountry(country);
        return actor;
    }
}
