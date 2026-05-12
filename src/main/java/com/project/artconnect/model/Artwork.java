package com.project.artconnect.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Artwork entity representing a piece created by an artist.
 */
public class Artwork {
    private String title;
    private Integer creationYear;
    private Discipline discipline; // linked to Discipline table
    private String medium; // oil, watercolor, etc.
    private String dimensions;
    private String description;
    private double price;
    private Status status; // FOR_SALE, SOLD, EXHIBITED
    private Artist artist;
    private List<ArtworkTag> tags = new ArrayList<>();

    public enum Status {
        FOR_SALE, SOLD, EXHIBITED
    }

    public Artwork() {
    }

    public Artwork(String title, Integer creationYear, Discipline discipline, double price, Artist artist) {
        this.title = title;
        this.creationYear = creationYear;
        this.discipline = discipline;
        this.price = price;
        this.artist = artist;
        this.status = Status.FOR_SALE;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getCreationYear() {
        return creationYear;
    }

    public void setCreationYear(Integer creationYear) {
        this.creationYear = creationYear;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    // For backward compatibility
    public String getType() {
        return discipline != null ? discipline.getName() : null;
    }

    public void setType(String type) {
        this.discipline = type != null ? new Discipline(type) : null;
    }

    public String getMedium() {
        return medium;
    }

    public void setMedium(String medium) {
        this.medium = medium;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    public List<ArtworkTag> getTags() {
        return tags;
    }

    public void setTags(List<ArtworkTag> tags) {
        this.tags = tags;
    }

    @Override
    public String toString() {
        return title;
    }
}
