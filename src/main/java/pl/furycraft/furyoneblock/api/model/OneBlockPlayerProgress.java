package pl.furycraft.furyoneblock.api.model;

import java.util.UUID;

/**
 * Niemutowalny obraz stanu progresu gracza na OneBlocku, zawierający szczegółowe informacje
 * o aktualnej epoce (w tym nazwy tekstowe i sformatowane), postępie faz oraz poziomie prestiżu.
 *
 * <p>W pluginie FuryOneblock progres jest powiązany z wyspą gracza. Po ukończeniu
 * ostatniej fazy ({@code currentPhase >= maxPhase}) i wykopaniu wymaganej liczby bloków
 * poziom prestiżu ({@code prestigeLevel}) wzrasta o {@code 1}, a numer fazy ({@code currentPhase})
 * resetuje się z powrotem do {@code 1}. Z tego powodu metoda {@link #hasUnlockedAllPhases()}
 * zwraca {@code true}, gdy {@code prestigeLevel > 0} lub gracz jest aktualnie na maksymalnej fazie,
 * natomiast {@link #atMaxPhaseInCurrentCycle()} określa wyłącznie, czy gracz znajduje się
 * na ostatniej fazie w bieżącym cyklu przed kolejnym prestiżem.</p>
 *
 * @param playerUuid                 UUID sprawdzanego gracza
 * @param islandUuid                 UUID wyspy OneBlock przypisanej do gracza
 * @param currentAge                 aktualnie odblokowany poziom epoki (numeracja od 1)
 * @param maxAge                     maksymalny skonfigurowany poziom epoki
 * @param currentAgeId               identyfikator aktualnej epoki (np. {@code "epoka_1"})
 * @param currentAgeName             pełna nazwa wyświetlana epoki z kodami kolorów (np. {@code "&e&lEPOKA I: DREWNO"})
 * @param currentAgeEpochName        krótka nazwa samej epoki z kodami kolorów (np. {@code "&e&lDREWNO"})
 * @param currentAgePlainName        czysta tekstowa nazwa epoki bez kodów kolorów (np. {@code "EPOKA I: DREWNO"})
 * @param currentPhase               aktualny poziom fazy w bieżącym cyklu prestiżu (numeracja od 1)
 * @param maxPhase                   maksymalny skonfigurowany poziom fazy przed prestiżem
 * @param maxPhaseForCurrentAge      maksymalna faza dostępna dla aktualnej epoki gracza
 * @param currentPhaseId             identyfikator aktualnej fazy (np. {@code "phase01_poczatki"})
 * @param currentPhaseName           wyświetlana nazwa aktualnej fazy z kodami kolorów
 * @param currentPhasePlainName      czysta tekstowa nazwa aktualnej fazy bez kodów kolorów
 * @param blocksMinedInPhase         liczba bloków wykopanych w bieżącej fazie
 * @param blocksRequiredForNextPhase liczba bloków wymagana do przejścia do kolejnej fazy (lub prestiżu)
 * @param lockedPhase                numer zamrożonej fazy ({@code 0}, jeśli faza nie jest zamrożona)
 * @param prestigeLevel              liczba zdobytych prestiży wyspy ({@code 0}, jeśli brak prestiżu)
 * @param hasUnlockedAllPhases       {@code true}, jeśli gracz odblokował wszystkie fazy (jest na maks. fazie lub ma już prestiż)
 * @param atMaxPhaseInCurrentCycle   {@code true}, jeśli {@code currentPhase >= maxPhase} w bieżącym cyklu
 */
public record OneBlockPlayerProgress(
        UUID playerUuid,
        UUID islandUuid,
        int currentAge,
        int maxAge,
        String currentAgeId,
        String currentAgeName,
        String currentAgeEpochName,
        String currentAgePlainName,
        int currentPhase,
        int maxPhase,
        int maxPhaseForCurrentAge,
        String currentPhaseId,
        String currentPhaseName,
        String currentPhasePlainName,
        int blocksMinedInPhase,
        int blocksRequiredForNextPhase,
        int lockedPhase,
        int prestigeLevel,
        boolean hasUnlockedAllPhases,
        boolean atMaxPhaseInCurrentCycle
) {

    /**
     * Sprawdza, czy gracz wszedł w prestiż co najmniej raz.
     *
     * @return {@code true}, jeśli {@code prestigeLevel > 0}
     */
    public boolean hasPrestiged() {
        return prestigeLevel > 0;
    }

    /**
     * Sprawdza, czy gracz odblokował najwyższą skonfigurowaną epokę.
     *
     * @return {@code true}, jeśli {@code currentAge >= maxAge}
     */
    public boolean hasUnlockedAllAges() {
        return currentAge >= maxAge;
    }

    /**
     * Sprawdza, czy faza gracza jest obecnie zamrożona.
     *
     * @return {@code true}, jeśli {@code lockedPhase > 0}
     */
    public boolean hasLockedPhase() {
        return lockedPhase > 0;
    }
}
