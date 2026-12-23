# ♜ Schach

Schach im Browser gegen einen selbst geschriebenen Computergegner. Zugregeln und Zugsuche sind reines Java, ohne Schachbibliothek.

**[▶️ Live spielen](https://chess-app-ue6y.onrender.com/)** (der erste Aufruf kann etwas dauern, bis der Server wach ist)

<p align="center">
  <img src="docs/screenshot.png" width="760" alt="Schachbrett mit markierten möglichen Zügen, Bot-Einstellungen und Zughistorie">
</p>

## Funktionen

- **Zugregeln:** Rochade, En passant, Bauernumwandlung, Schach, Matt und Patt
- **Computergegner:** drei Stufen (Leicht, Mittel, Schwer), abschaltbar
- **Eigenes Spiel:** jeder Besucher hat sein eigenes Brett
- **Oberfläche:** mögliche Züge, geschlagene Figuren und Zughistorie, auch auf dem Handy

## 🚀 Starten

Mit Docker:

```bash
docker build -t chess-app .
docker run --rm -p 8080:8080 chess-app
```

Oder mit Java 17:

```bash
./mvnw spring-boot:run
```

Danach <http://localhost:8080> öffnen. Eine Datenbank ist nicht nötig.

## 🧠 So sucht der Computergegner

1. **Negamax mit Alpha-Beta-Schnitt** durchsucht die Züge und lässt Äste weg, die das Ergebnis nicht mehr ändern können.
2. **Iterative Vertiefung** sucht erst flach, dann tiefer: bis zu 2, 3 oder 4 Halbzüge, je nach Stufe. Nach 8 Sekunden oder 500.000 Stellungen ist Schluss.
3. **Ruhesuche** rechnet Schlagabtausche zu Ende, damit die Suche nicht mitten in einem Abtausch bewertet.
4. **Bewertung** nach Material, Figurenposition, Bauernstruktur und Sicherheit des Königs.

## ✅ Tests

```bash
./mvnw test
```

Die Tests prüfen Sonderzüge, Matt und Patt, den Computergegner und die REST-API. Ein Perft-Test zählt außerdem alle Zugfolgen ab der Startstellung (20, 400 und 8.902 nach 1, 2 und 3 Halbzügen) und vergleicht sie mit den bekannten Werten.

## 🔌 REST-API

| Methode | Pfad | Zweck |
| --- | --- | --- |
| GET | `/api/chess/board` | aktuelle Stellung |
| GET | `/api/chess/moves?row=6&col=4` | mögliche Züge einer Figur |
| POST | `/api/chess/move` | eigenen Zug ausführen |
| POST | `/api/chess/bot-move` | Computer ziehen lassen |
| POST | `/api/chess/bot/settings` | Stufe wählen, Computer an oder aus |
| POST | `/api/chess/reset` | neues Spiel |

## 📁 Aufbau

```
src/main/java/.../domain      Brett, Zugregeln und Computergegner
src/main/java/.../service     Spielablauf
src/main/java/.../controller  REST-API
src/main/resources/static     gebaute React-Oberfläche
```

## Grenzen

- Spiele liegen nur im Speicher. Nach einem Neustart oder zwei Stunden ohne Zug beginnt ein neues Spiel.
- Remis durch Stellungswiederholung oder die 50-Züge-Regel wird nicht erkannt.

## Technik

Java 17 · Spring Boot 3 · React · JUnit 5 · Docker
