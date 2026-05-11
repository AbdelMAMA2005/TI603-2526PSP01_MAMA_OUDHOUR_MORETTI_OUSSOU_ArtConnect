package com.project.artconnect.service;

import com.project.artconnect.model.Exhibition;
import java.util.List;

public interface ExhibitionService {
    List<Exhibition> getAllExhibitions();

    void saveExhibition(Exhibition exhibition);

    void updateExhibition(Exhibition exhibition);

    void deleteExhibition(String title);

    List<Exhibition> searchExhibitions(String query);
}
