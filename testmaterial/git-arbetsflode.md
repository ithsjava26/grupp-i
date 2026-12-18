# Git-arbetsflöde och kodgranskning

För att undvika trasig kod på huvudgrenen och hålla historiken spårbar arbetar hela teamet utifrån en gemensam branch-strategi.

## Skapa en feature-branch
All ny funktionalitet och alla buggfixar ska utvecklas i en separat branch som utgår från senaste `main`. Döp branchen tydligt efter vad som byggs, till exempel `feature/vector-search` eller `fix/sha256-encoding`. Gör små, fokuserade commits med beskrivande meddelanden på engelska eller svenska – blanda inte i samma commit.

## Pull Requests och granskning
Innan kod slås ihop med `main` ska en Pull Request (PR) öppnas på GitHub. Minst en annan utvecklare i teamet måste granska koden, kontrollera att alla enhetstester passerar och lämna godkännande. Vid större ändringar i databasmodellen ska även en kort sammanfattning av ändrade fält skrivas i PR-beskrivningen.

## Hantera merge-konflikter
Om `main` har uppdaterats medan du jobbat i din branch ska du hämta hem ändringarna med `git pull origin main` och lösa eventuella konflikter lokalt i din utvecklingsmiljö innan du pushar upp för granskning.