package com.project.artconnect.util;

import com.project.artconnect.model.Role;

/**
 * Utility class for role-based permissions
 */
public class PermissionUtil {

    /**
     * Check if the given role can edit artworks
     */
    public static boolean canEditArtwork(Role role) {
        return role == Role.ADMIN || role == Role.ARTIST;
    }

    /**
     * Check if the given role can manage users (artists, members, etc.)
     */
    public static boolean canManageUsers(Role role) {
        return role == Role.ADMIN;
    }

    /**
     * Check if the given role can access community features
     */
    public static boolean canAccessCommunity(Role role) {
        return role == Role.ADMIN || role == Role.MEMBER;
    }

    /**
     * Check if the given role can manage galleries
     */
    public static boolean canManageGalleries(Role role) {
        return role == Role.ADMIN;
    }

    /**
     * Check if the given role can manage workshops
     */
    public static boolean canManageWorkshops(Role role) {
        return role == Role.ADMIN || role == Role.ARTIST;
    }

    /**
     * Check if the given role can manage exhibitions
     */
    public static boolean canManageExhibitions(Role role) {
        return role == Role.ADMIN || role == Role.ARTIST;
    }

    /**
     * Check if the given role can view all artists
     */
    public static boolean canViewAllArtists(Role role) {
        return role == Role.ADMIN || role == Role.ARTIST;
    }

    /**
     * Check if the given role can delete content
     */
    public static boolean canDelete(Role role) {
        return role == Role.ADMIN;
    }
}