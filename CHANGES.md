# Änderungen – EmailBot

## 1.1.1 (25.12.2026)

### Behoben
- **Eine verschobene Mail ging trotzdem sofort raus, sobald wieder Internet da war:** Beim Speichern wird der wartende alte Versand abgebrochen. ([MainViewModel.kt](app/src/main/java/com/example/emailbot/ui/main/MainViewModel.kt), [EmailSendWorker.kt](app/src/main/java/com/example/emailbot/scheduler/EmailSendWorker.kt))
- **Nach einem Handywechsel oder erzwungenem Beenden standen Aufträge auf „aktiv“, sendeten aber nichts mehr:** Beim Öffnen der App werden alle Termine neu gestellt. ([EmailScheduler.kt](app/src/main/java/com/example/emailbot/scheduler/EmailScheduler.kt))
- **War das Handy zur Sendezeit aus, fiel die Mail ohne Hinweis weg:** Bis 12 Stunden später wird sie einmal nachgeholt, danach meldet die App sie als verpasst. ([EmailScheduler.kt](app/src/main/java/com/example/emailbot/scheduler/EmailScheduler.kt))
- **Zweimal importierte Aufträge schickten jede Mail doppelt:** Schon vorhandene Aufträge werden beim Import übersprungen. ([MainViewModel.kt](app/src/main/java/com/example/emailbot/ui/main/MainViewModel.kt), [EmailTask.kt](app/src/main/java/com/example/emailbot/data/EmailTask.kt))
- **Das Warten auf genug Akku verbrauchte die Sendeversuche:** Gezählt werden jetzt nur noch echte Versuche. ([EmailSendWorker.kt](app/src/main/java/com/example/emailbot/scheduler/EmailSendWorker.kt))
- **Brach die Verbindung direkt nach dem Senden ab, konnte die Mail doppelt ankommen:** Ein neuer Versuch trägt jetzt dieselbe Kennung, damit Mailserver die Dublette erkennen können. ([SmtpClient.kt](app/src/main/java/com/example/emailbot/mail/SmtpClient.kt))
- **Große Anhänge ließen die App einfrieren:** Sie werden jetzt im Hintergrund geladen, der Knopf zeigt das an. ([TaskEditor.kt](app/src/main/java/com/example/emailbot/ui/main/TaskEditor.kt))
- **Eine unlesbare Auftragsliste wurde beim nächsten Speichern überschrieben:** Der alte Inhalt wird vorher gesichert. ([EmailTaskRepository.kt](app/src/main/java/com/example/emailbot/data/EmailTaskRepository.kt))

### Noch offen
- Ob ein Mailserver eine doppelt gesendete Mail aussortiert, hängt vom Anbieter ab.
