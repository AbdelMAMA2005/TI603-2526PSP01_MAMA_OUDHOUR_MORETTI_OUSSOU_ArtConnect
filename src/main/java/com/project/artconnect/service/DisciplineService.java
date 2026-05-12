package com.project.artconnect.service;

import java.util.List;

import com.project.artconnect.model.Discipline;

public interface DisciplineService {
    List<Discipline> getAllDisciplines();

    void addDiscipline(Discipline discipline);

    void removeDiscipline(String name);
}