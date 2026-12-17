# Riktlinjer för molninfrastruktur, containerdrift och säkerhetskopiering

Detta dokument beskriver hur organisationens molnmiljöer är uppbyggda, hur applikationer paketeras och skalas samt vilka rutiner som gäller för kontinuerlig övervakning och katastrofåterställning. Samtliga team som driftsätter tjänster i produktion ansvarar för att följa dessa standarder.

## 1. Containerisering och orkestrering
Alla bakgrundstjänster och webbapplikationer ska paketeras som oföränderliga container-avbildningar (Docker images) innan de driftsätts i test- eller produktionsmiljö. Varje avbildning ska byggas från en godkänd och minimal basavbildning för att hålla storleken nere och minska attackytan mot kända sårbarheter. Applikationerna får aldrig köras som root-användare inuti containern, utan ska alltid använda en dedikerad systemanvändare med begränsade rättigheter.

I produktionsmiljön orkestreras containrarna automatiskt för att säkerställa hög tillgänglighet och jämn lastfördelning. Varje tjänst måste tillhandahålla två hälsokontroller via HTTP: en liveness-kontroll som verifierar att processen inte har låst sig, samt en readiness-kontroll som säkerställer att tjänsten har upprättat anslutning mot databaser och externa beroenden innan den börjar ta emot skarp trafik. Om en container slutar svara på liveness-kontrollen startas den automatiskt om av orkestreraren utan manuell handpåläggning.

## 2. Automatisk skalning och resurshantering
För att hantera varierande belastning över dygnet och under kampanjperioder konfigureras samtliga kritiska tjänster med horisontell autoskalning. Nya instanser startas automatiskt när den genomsnittliga processoranvändningen eller minnesförbrukningen överstiger 70 procent under en sammanhängande period av tre minuter. På motsvarande sätt skalas antalet instanser ner när belastningen återgår till normala nivåer, dock aldrig under det definierade minimiantalet på två aktiva instanser i olika tillgänglighetszoner.

Varje container ska ha tydligt definierade gränser för minne och processorresurser i sin driftsättningskonfiguration. Detta förhindrar att en enskild tjänst med en minnesläcka kan förbruka hela värdserverns arbetsminne och därmed påverka andra tjänster som körs på samma underliggande hårdvara.

## 3. Loggning, spårning och realtidsövervakning
Eftersom containrar är flyktiga och kan ersättas när som helst får ingen applikationsloggning sparas permanent på containerns lokala filsystem. Istället skrivs all loggdata strukturerat i JSON-format direkt till standardutmatningen (stdout och stderr), varifrån en central logginsamlare strömmar informationen vidare till vårt sökbara loggsystem i realtid. Varje loggrad ska innehålla tidsstämpel i UTC, allvarlighetsgrad, tjänstens namn samt ett unikt spårnings-ID (correlation ID) som följer ett anrop genom hela systemkedjan.

Utöver loggning samlas tekniska mätvärden in var femtonde sekund, inklusive svarstider, antal anrop per sekund, databasfördröjningar och andel HTTP-fel. Automatiska larm skickas till jourhavande tekniker om andelen serverfel (HTTP 5xx) överstiger en procent under fem minuter eller om den nittionde percentilen för svarstider överskrider två sekunder.

## 4. Säkerhetskopiering och katastrofåterställning
Samtliga produktionsdatabaser konfigureras med kontinuerlig punktåterställning (Point-in-Time Recovery) samt automatiska fullständiga ögonblicksbilder (snapshots) en gång per dygn klockan 02:00 UTC. Säkerhetskopiorna lagras krypterat i en geografiskt åtskild molnregion för att skydda verksamheten även vid omfattande regionala strömavbrott eller nätverksstörningar. Dagliga säkerhetskopior sparas i 30 dagar, medan månatliga arkivkopior sparas i tolv månader.

För att säkerställa att säkerhetskopiorna faktiskt fungerar när det väl gäller genomför driftteamet ett schemalagt återställningstest en gång per kvartal. Under testet läses en slumpvis vald produktionskopia in i en isolerad verifieringsmiljö, varefter dataintegritet, index och applikationsanslutningar kontrolleras. Resultatet av varje återställningstest dokumenteras och granskas i samband med den kvartalsvisa säkerhetsgenomgången.