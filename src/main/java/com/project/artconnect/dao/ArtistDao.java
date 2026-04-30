package com.project.artconnect.dao;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Discipline;
import java.util.List;

/**
 * Data Access Object for Artist entity.
 */
public interface ArtistDao {
    List<Artist> findAll();

    void save(Artist artist);

    void update(Artist artist);

    void delete(String artistName);

    List<Artist> findByCity(String city);

    /** Returns all distinct disciplines stored in the Discipline table. */
    List<Discipline> getAllDisciplines();

    /**
     * Returns artists linked to the given discipline name via Artist_Discipline.
     * If disciplineName is null or empty, behaves like findAll().
     */
    List<Artist> findByDiscipline(String disciplineName);

    /**
     * Replaces the disciplines of an artist (delete + re-insert in Artist_Discipline).
     * Called on save/update when the artist has disciplines set.
     */
    void saveDisciplines(Artist artist);
}
