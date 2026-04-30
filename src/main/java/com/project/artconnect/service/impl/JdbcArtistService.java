package com.project.artconnect.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.project.artconnect.dao.ArtistDao;
import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.service.ArtistService;

/**
 * JDBC-backed implementation of ArtistService.
 * All discipline data is fetched from the database via ArtistDao,
 * replacing the previous in-memory discipline cache.
 */
public class JdbcArtistService implements ArtistService {
    private final ArtistDao artistDao;

    public JdbcArtistService(ArtistDao artistDao) {
        this.artistDao = artistDao;
    }

    @Override
    public List<Artist> getAllArtists() {
        return artistDao.findAll();
    }

    @Override
    public Optional<Artist> getArtistByName(String name) {
        return artistDao.findAll().stream()
                .filter(a -> a.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public void createArtist(Artist artist) {
        artistDao.save(artist);
        // Persist discipline associations if any were set
        if (artist.getDisciplines() != null && !artist.getDisciplines().isEmpty()) {
            artistDao.saveDisciplines(artist);
        }
    }

    @Override
    public void updateArtist(Artist artist) {
        artistDao.update(artist);
        // Always sync discipline associations on update
        artistDao.saveDisciplines(artist);
    }

    @Override
    public void deleteArtist(String name) {
        artistDao.delete(name);
    }

    /**
     * Returns all disciplines from the Discipline table.
     * Used to populate the filter ComboBox in the UI.
     */
    @Override
    public List<Discipline> getAllDisciplines() {
        return artistDao.getAllDisciplines();
    }

    /**
     * Searches artists by name and/or discipline and/or city.
     * The discipline filter is pushed to SQL (JOIN on Artist_Discipline).
     * Name and city filters are applied as in-memory predicates on the result.
     */
    @Override
    public List<Artist> searchArtists(String query, String disciplineName, String city) {
        // Use SQL JOIN to pre-filter by discipline when provided
        List<Artist> artists = (disciplineName != null && !disciplineName.isBlank())
                ? artistDao.findByDiscipline(disciplineName)
                : artistDao.findAll();

        return artists.stream()
                .filter(a -> query == null || query.isBlank()
                        || a.getName().toLowerCase().contains(query.toLowerCase()))
                .filter(a -> city == null || city.isBlank()
                        || (a.getCity() != null && a.getCity().equalsIgnoreCase(city)))
                .collect(Collectors.toList());
    }
}
