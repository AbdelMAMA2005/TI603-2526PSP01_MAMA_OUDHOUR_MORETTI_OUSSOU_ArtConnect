package com.project.artconnect.service.impl;

import java.util.List;

import com.project.artconnect.dao.DisciplineDao;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.service.DisciplineService;

public class DisciplineServiceImpl implements DisciplineService {

    private final DisciplineDao disciplineDao;

    public DisciplineServiceImpl(DisciplineDao disciplineDao) {
        this.disciplineDao = disciplineDao;
    }

    @Override
    public List<Discipline> getAllDisciplines() {
        return disciplineDao.findAll();
    }

    @Override
    public void addDiscipline(Discipline discipline) {
        disciplineDao.save(discipline);
    }

    @Override
    public void removeDiscipline(String name) {
        disciplineDao.delete(name);
    }
}