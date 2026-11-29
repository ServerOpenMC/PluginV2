package fr.openmc.core.bootstrap.integration.restart;

public record RestartData(String reason, Runnable action) {
    public RestartData(String reason) {
        this(reason, null);
    }
}
