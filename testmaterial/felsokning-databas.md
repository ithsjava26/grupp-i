# Felsökningsguide: MongoDB Atlas och Redis

Denna guide sammanfattar de vanligaste orsakerna till anslutningsproblem i utvecklingsmiljön och hur de åtgärdas.

## Timeout mot MongoDB Atlas
Om applikationen kastar ett `MongoTimeoutException` vid uppstart beror det nästan alltid på att din nuvarande IP-adress inte är tillåten i brandväggen. Logga in i MongoDB Atlas, gå till Network Access och kontrollera att din aktuella IP-adress ligger inlagd med grön status. Om du sitter på ett mobilt nätverk eller byter Wi-Fi behöver den nya IP-adressen läggas till.

## Autentiseringsfel
Felmeddelandet `Authentication failed` innebär att användarnamnet eller lösenordet i miljövariabeln `MONGODB_URI` inte stämmer. Kontrollera att inga specialtecken i lösenordet har blivit felaktigt URL-kodade och att databas-användaren har behörigheten `readWriteAnyDatabase` eller motsvarande för projektets databas.

## Redis svarar inte
Om cache-lagret inte kan nås på port 6379 behöver du verifiera att Docker-containern är igång. Kör kommandot `docker ps` i terminalen för att se om Redis-containern är aktiv, eller starta om den med `docker start redis-cache`.