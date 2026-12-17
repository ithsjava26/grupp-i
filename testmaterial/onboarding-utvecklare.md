# Checklista för nya utvecklare i projektet

Välkommen till teamet! Denna guide hjälper dig att sätta upp din lokala utvecklingsmiljö och komma igång med kodbasen under din första dag.

## Steg 1: Verktyg och installation
Säkerställ att du har Java 21 (eller minst Java 17), Maven och Git installerade på din dator. Vi använder IntelliJ IDEA som primär utvecklingsmiljö. För lokala tjänster som cache-lagring krävs även att Docker Desktop är installerat och igång i bakgrunden.

## Steg 2: Klona repot och konfigurera miljövariabler
Klona projektets repository från GitHub och öppna det som ett Maven-projekt i IntelliJ. Gå därefter in under Run Configurations och lägg in din personliga anslutningssträng under miljövariabeln `MONGODB_URI`. Fråga teamets databasansvarige om din IP-adress ännu inte har lagts till i vitlistan i MongoDB Atlas.

## Steg 3: Verifiera med testsviten
Kör kommandot `mvn test` i terminalen eller starta testerna direkt inifrån IntelliJ. Samtliga enhetstester ska passera med grönt resultat innan du börjar skriva ny kod. Om ett test fallerar på grund av saknad miljövariabel behöver du kontrollera att variabeln är satt i rätt körkonfiguration.

## Steg 4: Vem frågar jag om vad?
Vid frågor om databasstruktur, indexering och BSON-mappning vänder du dig i första hand till backend-ansvarig. Gäller det gränssnitt i terminalen, felmeddelanden till användaren eller inläsning av testdata tar vi det i teamets dagliga avstämning klockan 10:00.