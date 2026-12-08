# Changelog

## [1.0.0] - 2026-12-08

### Zmiany
- Wyodrębniono samodzielny moduł `FuryOneblock-API` budowany do niezależnego pliku JAR (`FuryOneblock-API-1.0-SNAPSHOT.jar`, `-javadoc.jar`, `-sources.jar`).
- Dodano główny interfejs usługi `FuryOneblockAPI` rejestrowany przez Bukkit `ServicesManager` oraz metodę pomocniczą `FuryOneblockAPI.get()`.
- Dodano rekord `OneBlockPlayerProgress` z informacjami o progresie gracza:
  - aktualna i maksymalna epoka (`currentAge`, `maxAge`, `currentAgeId`, `currentAgeName`, `currentAgeEpochName`, `currentAgePlainName`),
  - aktualna i maksymalna faza (`currentPhase`, `maxPhase`, `maxPhaseForCurrentAge`, `currentPhaseId`, `currentPhaseName`, `currentPhasePlainName`, `blocksMinedInPhase`, `blocksRequiredForNextPhase`, `lockedPhase`),
  - poziom prestiżu i obsługa resetu faz (`prestigeLevel`, `hasUnlockedAllPhases`, `atMaxPhaseInCurrentCycle`, `hasPrestiged()`, `hasUnlockedAllAges()`, `hasLockedPhase()`).
- Dodano metody wyceny sklepu:
  - `getShopSellPrice` i `getShopBuyPrice` (globalne oraz z weryfikacją epoki gracza przez `Player` / `UUID`),
  - stałe statusów wyceny: `PRICE_UNAVAILABLE` (`-1.0`) oraz `PRICE_LOCKED_BY_AGE` (`-10.0`).
- Dodano metody odczytu konfiguracji epok i faz:
  - `getAllAges()`, `getAge(int)`, `getAllPhases()`,
  - rekordy `OneBlockAgeInfo` oraz `OneBlockPhaseInfo`.
- Dodano dokumentację `README.md` oraz `CHANGELOG.md` w języku polskim.

