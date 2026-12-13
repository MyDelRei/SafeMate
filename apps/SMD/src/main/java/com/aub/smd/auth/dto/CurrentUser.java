package com.aub.smd.auth.dto;

/** The signed-in back office user, as the sidebar shows it. */
public record CurrentUser(String username) {

    /** First two letters, upper case ("admin" → "AD"). */
    public String initials() {
        String letters = username.replaceAll("[^\\p{L}\\p{N}]", "");
        return (letters.length() <= 2 ? letters : letters.substring(0, 2)).toUpperCase();
    }
}
