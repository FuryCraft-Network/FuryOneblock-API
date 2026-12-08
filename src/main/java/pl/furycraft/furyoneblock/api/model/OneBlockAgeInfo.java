package pl.furycraft.furyoneblock.api.model;

import java.util.List;

/**
 * Niemutowalny opis epoki (Age) wczytanej z konfiguracji wraz z przypisanymi do niej fazami.
 *
 * @param level        numer poziomu epoki (numeracja od 1)
 * @param id           identyfikator epoki (np. {@code "epoka_1"})
 * @param displayName  pełna nazwa wyświetlana epoki z kodami kolorów (np. {@code "&e&lEPOKA I: DREWNO"})
 * @param epochName    krótka nazwa samej epoki z kodami kolorów (np. {@code "&e&lDREWNO"})
 * @param plainName    czysta tekstowa nazwa epoki bez kodów kolorów
 * @param bossBarColor nazwa koloru paska BossBar przypisanego do epoki (np. {@code "YELLOW"})
 * @param minPhase     pierwsza faza należąca do tej epoki ({@code 0}, jeśli brak faz)
 * @param maxPhase     ostatnia faza należąca do tej epoki ({@code 0}, jeśli brak faz)
 * @param phases       niemutowalna lista faz przypisanych do tej epoki, posortowana rosnąco po poziomie
 */
public record OneBlockAgeInfo(
        int level,
        String id,
        String displayName,
        String epochName,
        String plainName,
        String bossBarColor,
        int minPhase,
        int maxPhase,
        List<OneBlockPhaseInfo> phases
) {

    public OneBlockAgeInfo {
        phases = phases != null ? List.copyOf(phases) : List.of();
    }
}

