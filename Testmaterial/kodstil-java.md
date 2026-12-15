# Kodstandard och namngivning i Java

För att hålla vår kodbas enhetlig och lättläst följer hela utvecklingsteamet nedanstående regler vid all nyutveckling i Java.

## Namngivning
Klasser och gränssnitt (interfaces) ska alltid skrivas i PascalCase, till exempel `DocumentRepository` eller `SearchService`. Metoder och lokala variabler ska skrivas i camelCase, som `calculateSha256` eller `chunkSize`. Konstanter som deklareras med `static final` ska skrivas med versaler och understreck, exempelvis `MAX_RETRY_COUNT`.

## Felhantering och loggning
Undvik att fånga generella `Exception` utan att logga orsaken. Använd aldrig `e.printStackTrace()` i produktionskod. Vid databasfel ska meningsfulla felmeddelanden skickas vidare till CLI-lagret så att användaren förstår om problemet beror på nätverksanslutningen eller ogiltig inmatning.

## Beroenden och arkitektur
All konfiguration som API-nycklar och databas-URI:er måste hämtas via miljövariabler och får aldrig hårdkodas i källkoden eller checkas in i Git. Databasanslutningar ska initieras en gång vid programstart och skickas vidare via konstruktorn (Dependency Injection).