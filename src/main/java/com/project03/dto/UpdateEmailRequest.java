package com.project03.dto;

/**
 * Body for {@code PATCH /api/me}. Either or both fields may be present:
 * {@code email} (Settings inbox) and/or {@code tutorialSeen: true} (mark walkthrough done).
 */
public class UpdateEmailRequest {

    private String email;

    /** When {@code true}, marks the new-user tutorial as seen. Absent/false is ignored. */
    private Boolean tutorialSeen;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getTutorialSeen() {
        return tutorialSeen;
    }

    public void setTutorialSeen(Boolean tutorialSeen) {
        this.tutorialSeen = tutorialSeen;
    }
}
