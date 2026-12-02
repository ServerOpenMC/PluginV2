package fr.openmc.core.lifecycle.integration.restart;

public record RestartData(String reason, Runnable action) {
    public RestartData(String reason) {
        this(reason, null);
    }
}
