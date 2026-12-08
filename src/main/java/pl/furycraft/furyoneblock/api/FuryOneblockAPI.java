package pl.furycraft.furyoneblock.api;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import pl.furycraft.furyoneblock.api.model.OneBlockAgeInfo;
import pl.furycraft.furyoneblock.api.model.OneBlockPhaseInfo;
import pl.furycraft.furyoneblock.api.model.OneBlockPlayerProgress;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Publiczne API pluginu FuryOneblock.
 *
 * <p>Usługa jest rejestrowana w {@link org.bukkit.plugin.ServicesManager}.
 * Zewnętrzne pluginy mogą pobrać instancję API poprzez {@link #get()} lub bezpośrednio przez
 * {@code Bukkit.getServicesManager().getRegistration(FuryOneblockAPI.class)}.</p>
 */
public interface FuryOneblockAPI {

    /**
     * Wartość zwracana przez metody wyceny sklepu, gdy przedmiot nie istnieje w sklepie,
     * nie ma ustawionej ceny ({@code <= 0}), ilość jest nieprawidłowa ({@code count <= 0})
     * lub gracz nie posiada danych OneBlock.
     */
    double PRICE_UNAVAILABLE = -1.0;

    /**
     * Wartość zwracana przez metody wyceny sklepu dla konkretnego gracza, gdy przedmiot
     * istnieje w sklepie, ale wymaga wyższej epoki niż aktualna epoka gracza.
     */
    double PRICE_LOCKED_BY_AGE = -10.0;

    /**
     * Wygodna metoda pomocnicza pobierająca zarejestrowaną instancję {@link FuryOneblockAPI}
     * z Bukkita ({@link org.bukkit.plugin.ServicesManager}).
     *
     * @return {@link Optional} z instancją API, jeśli FuryOneblock jest włączony i zarejestrowany,
     *         lub {@link Optional#empty()} w przeciwnym razie
     */
    static Optional<FuryOneblockAPI> get() {
        RegisteredServiceProvider<FuryOneblockAPI> provider =
                Bukkit.getServicesManager().getRegistration(FuryOneblockAPI.class);
        return provider != null ? Optional.of(provider.getProvider()) : Optional.empty();
    }

    /**
     * Pobiera stan progresu OneBlock dla gracza online.
     *
     * @param player gracz do sprawdzenia (może być {@code null})
     * @return {@link Optional} z obiektem {@link OneBlockPlayerProgress}, lub {@link Optional#empty()},
     *         gdy {@code player} jest {@code null}, nie ma wyspy lub nie ma załadowanych danych OneBlock
     */
    Optional<OneBlockPlayerProgress> getPlayerProgress(Player player);

    /**
     * Pobiera stan progresu OneBlock dla gracza na podstawie jego UUID.
     *
     * @param playerUuid UUID gracza do sprawdzenia (może być {@code null})
     * @return {@link Optional} z obiektem {@link OneBlockPlayerProgress}, lub {@link Optional#empty()},
     *         gdy {@code playerUuid} jest {@code null}, gracz nie ma wyspy lub nie ma załadowanych danych OneBlock
     */
    Optional<OneBlockPlayerProgress> getPlayerProgress(UUID playerUuid);

    /**
     * Zwraca listę wszystkich epok wczytanych z konfiguracji, posortowaną rosnąco po poziomie,
     * wraz z ich nazwami oraz przypisanymi fazami.
     *
     * @return niemutowalna lista wszystkich skonfigurowanych epok
     */
    List<OneBlockAgeInfo> getAllAges();

    /**
     * Zwraca informacje o konkretnej epoce na podstawie jej poziomu.
     *
     * @param ageLevel numer poziomu epoki (np. {@code 1})
     * @return {@link Optional} z {@link OneBlockAgeInfo} lub {@link Optional#empty()}, jeśli epoka nie istnieje
     */
    Optional<OneBlockAgeInfo> getAge(int ageLevel);

    /**
     * Zwraca listę wszystkich faz OneBlocka wczytanych z konfiguracji, posortowaną rosnąco po poziomie.
     *
     * @return niemutowalna lista wszystkich skonfigurowanych faz
     */
    List<OneBlockPhaseInfo> getAllPhases();

    /**
     * Wylicza łączną wartość sprzedaży przedmiotu w sklepie dla podanej ilości,
     * bez sprawdzania wymagań epoki gracza.
     *
     * @param material materiał przedmiotu do wyceny
     * @param count    liczba sztuk (musi być {@code > 0})
     * @return łączna cena sprzedaży ({@code cenaJednostkowa * count}) lub {@link #PRICE_UNAVAILABLE} ({@code -1.0}),
     *         gdy {@code material} jest {@code null}, powietrzem, nie ma go w sklepie, nie można go sprzedać
     *         ({@code sellPrice <= 0}) lub {@code count <= 0}
     */
    double getShopSellPrice(Material material, long count);

    /**
     * Wylicza łączną wartość sprzedaży przedmiotu w sklepie dla podanego gracza i ilości,
     * z uwzględnieniem ograniczeń epoki gracza.
     *
     * @param player   gracz, którego epoka jest weryfikowana
     * @param material materiał przedmiotu do wyceny
     * @param count    liczba sztuk (musi być {@code > 0})
     * @return łączna cena sprzedaży ({@code cenaJednostkowa * count}), {@link #PRICE_LOCKED_BY_AGE} ({@code -10.0}),
     *         gdy przedmiot jest zablokowany dla aktualnej epoki gracza, albo {@link #PRICE_UNAVAILABLE} ({@code -1.0}),
     *         gdy gracz nie ma danych OneBlock, materiał jest niedostępny w sklepie lub {@code count <= 0}
     */
    double getShopSellPrice(Player player, Material material, long count);

    /**
     * Wylicza łączną wartość sprzedaży przedmiotu w sklepie dla gracza o podanym UUID i ilości,
     * z uwzględnieniem ograniczeń epoki gracza.
     *
     * @param playerUuid UUID gracza, którego epoka jest weryfikowana
     * @param material   materiał przedmiotu do wyceny
     * @param count      liczba sztuk (musi być {@code > 0})
     * @return łączna cena sprzedaży ({@code cenaJednostkowa * count}), {@link #PRICE_LOCKED_BY_AGE} ({@code -10.0}),
     *         gdy przedmiot jest zablokowany dla aktualnej epoki gracza, albo {@link #PRICE_UNAVAILABLE} ({@code -1.0}),
     *         gdy gracz nie ma danych OneBlock, materiał jest niedostępny w sklepie lub {@code count <= 0}
     */
    double getShopSellPrice(UUID playerUuid, Material material, long count);

    /**
     * Wylicza łączny koszt zakupu przedmiotu w sklepie dla podanej ilości,
     * bez sprawdzania wymagań epoki gracza.
     *
     * @param material materiał przedmiotu do wyceny
     * @param count    liczba sztuk (musi być {@code > 0})
     * @return łączna cena kupna ({@code cenaJednostkowa * count}) lub {@link #PRICE_UNAVAILABLE} ({@code -1.0}),
     *         gdy {@code material} jest {@code null}, powietrzem, nie ma go w sklepie, nie można go kupić
     *         ({@code buyPrice <= 0}) lub {@code count <= 0}
     */
    double getShopBuyPrice(Material material, long count);

    /**
     * Wylicza łączny koszt zakupu przedmiotu w sklepie dla podanego gracza i ilości,
     * z uwzględnieniem ograniczeń epoki gracza.
     *
     * @param player   gracz, którego epoka jest weryfikowana
     * @param material materiał przedmiotu do wyceny
     * @param count    liczba sztuk (musi być {@code > 0})
     * @return łączna cena kupna ({@code cenaJednostkowa * count}), {@link #PRICE_LOCKED_BY_AGE} ({@code -10.0}),
     *         gdy przedmiot jest zablokowany dla aktualnej epoki gracza, albo {@link #PRICE_UNAVAILABLE} ({@code -1.0}),
     *         gdy gracz nie ma danych OneBlock, materiał jest niedostępny w sklepie lub {@code count <= 0}
     */
    double getShopBuyPrice(Player player, Material material, long count);

    /**
     * Wylicza łączny koszt zakupu przedmiotu w sklepie dla gracza o podanym UUID i ilości,
     * z uwzględnieniem ograniczeń epoki gracza.
     *
     * @param playerUuid UUID gracza, którego epoka jest weryfikowana
     * @param material   materiał przedmiotu do wyceny
     * @param count      liczba sztuk (musi być {@code > 0})
     * @return łączna cena kupna ({@code cenaJednostkowa * count}), {@link #PRICE_LOCKED_BY_AGE} ({@code -10.0}),
     *         gdy przedmiot jest zablokowany dla aktualnej epoki gracza, albo {@link #PRICE_UNAVAILABLE} ({@code -1.0}),
     *         gdy gracz nie ma danych OneBlock, materiał jest niedostępny w sklepie lub {@code count <= 0}
     */
    double getShopBuyPrice(UUID playerUuid, Material material, long count);
}
