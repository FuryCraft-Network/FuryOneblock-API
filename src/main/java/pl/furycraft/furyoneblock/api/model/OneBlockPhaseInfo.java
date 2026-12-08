package pl.furycraft.furyoneblock.api.model;

/**
 * Niemutowalny opis pojedynczej fazy OneBlocka wczytanej z konfiguracji.
 *
 * @param level          numer poziomu fazy (numeracja od 1)
 * @param id             identyfikator fazy (np. {@code "phase01_poczatki"})
 * @param displayName    wyświetlana nazwa fazy z kodami kolorów
 * @param plainName      czysta tekstowa nazwa fazy bez kodów kolorów
 * @param requiredBlocks liczba bloków wymagana do ukończenia tej fazy
 * @param biome          nazwa biomu przypisanego do fazy (np. {@code "PLAINS"})
 * @param requiredAge    minimalny poziom epoki wymagany do odblokowania tej fazy
 */
public record OneBlockPhaseInfo(
        int level,
        String id,
        String displayName,
        String plainName,
        int requiredBlocks,
        String biome,
        int requiredAge
) {
}

