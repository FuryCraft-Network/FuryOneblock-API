# FuryOneblock-API

Publiczne API dla pluginu **FuryOneblock** (Paper 26.2+, Java 25), udostępniane jako lekki, samodzielny plik JAR bez kodu implementacyjnego i wewnętrznych zależności pluginu.

---

## Wymagania

- **Java:** 25+
- **Silnik serwera:** Paper `26.2+`
- **Na serwerze:** zainstalowany i włączony plugin `FuryOneblock`

---

## Budowanie pliku JAR API

Aby zbudować sam moduł API (wraz z plikami `-javadoc.jar` oraz `-sources.jar`), uruchom w katalogu głównym projektu:

```bash
./gradlew :FuryOneblock-API:build
```

Gotowe pliki pojawią się w katalogu `FuryOneblock-API/build/libs/`:
- `FuryOneblock-API-1.0-SNAPSHOT.jar`
- `FuryOneblock-API-1.0-SNAPSHOT-javadoc.jar`
- `FuryOneblock-API-1.0-SNAPSHOT-sources.jar`

---

## Podpięcie API do własnego projektu

Zewnętrzny plugin powinien używać JAR-a API wyłącznie na etapie kompilacji (`compileOnly` / `provided`). Na serwerze implementację dostarcza plugin **FuryOneblock**.

### 1. Gradle (Kotlin DSL)

Skopiuj `FuryOneblock-API-1.0-SNAPSHOT.jar` np. do katalogu `libs/` w swoim projekcie i dodaj w `build.gradle.kts`:

```kotlin
dependencies {
    compileOnly(files("libs/FuryOneblock-API-1.0-SNAPSHOT.jar"))
}
```

### 2. Gradle (Groovy)

```groovy
dependencies {
    compileOnly files('libs/FuryOneblock-API-1.0-SNAPSHOT.jar')
}
```

### 3. Maven

```xml
<dependency>
    <groupId>pl.furycraft</groupId>
    <artifactId>FuryOneblock-API</artifactId>
    <version>1.0-SNAPSHOT</version>
    <scope>system</scope>
    <systemPath>${project.basedir}/libs/FuryOneblock-API-1.0-SNAPSHOT.jar</systemPath>
</dependency>
```

### 4. Konfiguracja `plugin.yml` / `paper-plugin.yml`

Dodaj `FuryOneblock` jako zależność, aby mieć pewność, że usługa API zostanie zarejestrowana przed uruchomieniem Twojego pluginu:

**`plugin.yml`:**
```yaml
depend: [FuryOneblock]
# lub jeśli integracja jest opcjonalna:
# softdepend: [FuryOneblock]
```

**`paper-plugin.yml`:**
```yaml
dependencies:
  server:
    FuryOneblock:
      load: BEFORE
      required: true # lub false przy opcjonalnej integracji
```

---

## Pobieranie instancji API

Plugin rejestruje `FuryOneblockAPI` w `ServicesManager` Bukkita. Możesz pobrać instancję za pomocą wygodnej metody `FuryOneblockAPI.get()` lub bezpośrednio przez `ServicesManager`:

```java
import pl.furycraft.furyoneblock.api.FuryOneblockAPI;

// Sposób 1: metoda pomocnicza
FuryOneblockAPI api = FuryOneblockAPI.get().orElse(null);
if (api == null) {
    // FuryOneblock nie jest zainstalowany lub nie został jeszcze włączony
    return;
}

// Sposób 2: bezpośrednio przez Bukkit ServicesManager
var registration = Bukkit.getServicesManager().getRegistration(FuryOneblockAPI.class);
if (registration != null) {
    FuryOneblockAPI service = registration.getProvider();
}
```

---

## Przykłady użycia

### 1. Stan progresu gracza (epoki, fazy, prestiż)

Progres w FuryOneblock jest powiązany z wyspą gracza. Jeśli gracz jest nowy lub nie ma aktywnego OneBlocka, metoda zwraca `Optional.empty()`.

```java
import org.bukkit.entity.Player;
import pl.furycraft.furyoneblock.api.FuryOneblockAPI;
import pl.furycraft.furyoneblock.api.model.OneBlockPlayerProgress;

public void showProgress(Player player) {
    FuryOneblockAPI.get().ifPresent(api -> {
        api.getPlayerProgress(player).ifPresentOrElse(progress -> {
            player.sendMessage("Epoka: " + progress.currentAgePlainName()
                    + " (" + progress.currentAge() + "/" + progress.maxAge() + ")");
            player.sendMessage("Faza: " + progress.currentPhasePlainName()
                    + " (" + progress.currentPhase() + "/" + progress.maxPhase() + ")");
            player.sendMessage("Postęp bloków: " + progress.blocksMinedInPhase()
                    + "/" + progress.blocksRequiredForNextPhase());
            player.sendMessage("Prestiż: " + progress.prestigeLevel());

            if (progress.hasUnlockedAllPhases()) {
                player.sendMessage("Gracz ukończył już wszystkie fazy!");
            }
        }, () -> {
            player.sendMessage("Nie posiadasz jeszcze aktywnej wyspy OneBlock.");
        });
    });
}
```

> **Uwaga o mechanice prestiżu:**  
> Po ukończeniu ostatniej fazy (`currentPhase >= maxPhase`) poziom prestiżu (`prestigeLevel`) rośnie o `1`, a `currentPhase` resetuje się do `1`.  
> Dlatego:
> - `progress.hasUnlockedAllPhases()` zwraca `true`, gdy gracz ukończył wszystkie fazy przynajmniej raz (`prestigeLevel > 0 || currentPhase >= maxPhase`).
> - `progress.atMaxPhaseInCurrentCycle()` informuje, czy gracz jest obecnie na maksymalnej fazie w bieżącym cyklu przed kolejnym prestiżem.

---

### 2. Wycena przedmiotów w sklepie

API udostępnia metody wyceny sprzedaży (`getShopSellPrice`) i zakupu (`getShopBuyPrice`) — zarówno globalnie (bez sprawdzania gracza), jak i z weryfikacją epoki konkretnego gracza.

```java
import org.bukkit.Material;
import org.bukkit.entity.Player;
import pl.furycraft.furyoneblock.api.FuryOneblockAPI;

public void checkPrices(Player player, Material material, int amount) {
    FuryOneblockAPI api = FuryOneblockAPI.get().orElse(null);
    if (api == null) return;

    // Wycena sprzedaży z uwzględnieniem epoki gracza
    double sellValue = api.getShopSellPrice(player, material, amount);

    if (sellValue == FuryOneblockAPI.PRICE_LOCKED_BY_AGE) {
        // -10.0: przedmiot istnieje w sklepie, ale wymaga wyższej epoki niż ma gracz
        player.sendMessage("Ten przedmiot jest zablokowany dla Twojej epoki!");
    } else if (sellValue == FuryOneblockAPI.PRICE_UNAVAILABLE) {
        // -1.0: brak przedmiotu w sklepie, cena <= 0, count <= 0 lub brak danych gracza
        player.sendMessage("Tego przedmiotu nie można sprzedać w sklepie.");
    } else {
        player.sendMessage("Wartość sprzedaży " + amount + "x " + material.name() + ": $" + sellValue);
    }

    // Wycena globalna (bez sprawdzania epoki gracza)
    double baseBuyPrice = api.getShopBuyPrice(material, 64);
}
```

#### Kody zwracane przez metody wyceny
| Wartość / Stała | Znaczenie |
|---|---|
| `> 0.0` | Łączna cena (`cenaJednostkowa * count`) |
| `FuryOneblockAPI.PRICE_UNAVAILABLE` (`-1.0`) | Przedmiot nie występuje w sklepie, ma cenę `<= 0`, `count <= 0` lub gracz nie ma danych OneBlock |
| `FuryOneblockAPI.PRICE_LOCKED_BY_AGE` (`-10.0`) | Przedmiot istnieje w sklepie, ale gracz nie odblokował jeszcze wymaganej epoki |

---

### 3. Pobieranie listy wszystkich epok i faz z konfiguracji

Możesz pobrać pełną konfigurację epok (`ages.yml`) oraz faz (`phases/*.yml`):

```java
import pl.furycraft.furyoneblock.api.FuryOneblockAPI;
import pl.furycraft.furyoneblock.api.model.OneBlockAgeInfo;
import pl.furycraft.furyoneblock.api.model.OneBlockPhaseInfo;

public void listAgesAndPhases() {
    FuryOneblockAPI.get().ifPresent(api -> {
        for (OneBlockAgeInfo age : api.getAllAges()) {
            System.out.println("Epoka " + age.level() + ": " + age.plainName()
                    + " (fazy " + age.minPhase() + "-" + age.maxPhase() + ")");

            for (OneBlockPhaseInfo phase : age.phases()) {
                System.out.println("  - Faza " + phase.level() + ": " + phase.plainName()
                        + " | bloki: " + phase.requiredBlocks()
                        + " | biom: " + phase.biome());
            }
        }
    });
}
```

---

## Historia zmian

Pełna lista zmian znajduje się w pliku [CHANGELOG.md](CHANGELOG.md).

