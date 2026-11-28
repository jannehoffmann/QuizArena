# QuizArena

QuizArena ist eine Android-App für Quizduelle. Zwei Spieler treten gegeneinander an und beantworten Fragen aus einer von verschiedenen Quizkategorien.

## UI-Mockups

![QuizArena UI-Mockups](docs/UI-Mocks.png)

| Nr. | Screen |
|-----|--------|
| 0 | Neues Konto erstellen |
| 1 | Anmelden |
| 2 | Startseite (Duell erstellen / beitreten) |
| 3 | Kategorie wählen |
| 4 | Duell erstellt (Raumcode, Code kopieren) |
| 5 | Duell beitreten |
| 6 | Duell (Frage, Antworten, Punktestand, Timer) |
| 7 | Duellergebnis |

## Funktionen der App

### Konto
- Beim ersten Start meldet sich der Nutzer an oder legt ein neues Konto an.

### Duell erstellen
1. Der Nutzer wählt eine von vier festen Quizkategorien aus.
2. Die App zeigt einen vierstelligen Raumcode an.
3. Der Nutzer kann den Code in die Zwischenablage kopieren und an den Gegenspieler weitergeben.

### Duell beitreten
- Der Gegenspieler tritt dem Duell durch Eingabe des vierstelligen Codes bei.

### Spielablauf
- Ein Duell hat genau **zwei Spieler** und startet, sobald beide beigetreten sind.
- Ein Duell besteht aus 10 Fragen mit jeweils 4 Antwortmöglichkeiten. Pro Kategorie gibt es zehn **statische** Fragen mit statischen Antworten.
- Pro Frage bleiben maximal 30 Sekunden Zeit.
- Der Spieler, der als Erster die richtige Antwort wählt, erhält **10 Punkte**. Der Gegenspieler erhält 0 Punkte. Eine falsche oder fehlende Antwort gibt keine Punkte.
- Angezeigt werden die aktuelle Frage, die Antworten, die Punktestände beider Spieler, die Kategorie und die Restzeit.

### Ergebnis
- Nach 10 Fragen zeigt die App den Gewinner und die Punkte beider Spieler an.
- Danach kehrt der Nutzer zur Startseite zurück. Eine Revanche gibt es im MVP nicht. Für ein neues Duell muss der Nutzer ein Duell neu erstellen.


## Tech-Stack

- Plattform: Android
- Sprache und Framework: Kotlin und Jetpack Compose
- Backend: Supabase

## Build und Start

1. Repository klonen: `git clone <repo-url>`
2. Projekt in Android Studio öffnen.
3. Gradle synchronisieren und App auf Emulator oder Gerät starten.