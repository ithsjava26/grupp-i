# DataScout

Java-CLI som importerar `.txt`- och `.md`-filer till MongoDB och söker i dem med fulltext- och vektorsökning. Redis används för cache, räknare och sökhistorik.

## Starta

Kräver JDK 27, Maven, Docker och en API-nyckel från OpenRouter.

## Design

- **MongoDB Atlas** är databasen: `documents` (innehåll och metadata) och `chunks` (text och embeddings).
- **Redis** cachar sökresultat (TTL 1 timme), räknar sökningar, träffar och inga träffar (`INCR`) och sparar de 10 senaste sökningarna (`LPUSH`/`LTRIM`).
- **Chunking:** högst 1000 tecken med 100 teckens överlapp (10 %), helst brutet vid menings- eller radslut. Små chunks ger mer precisa träffar, och överlappet bevarar sammanhanget mellan dem.
- **Embeddings:** `openai/text-embedding-3-small` (1536 dimensioner) via OpenRouter. Filernas innehåll skickas alltså till en extern tjänst.

## Gruppmedlemmar

Alexander, Jonatan Å och Tove.