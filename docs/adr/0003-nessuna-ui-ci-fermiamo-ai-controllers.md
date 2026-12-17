# Nessuna UI: l'implementazione si ferma ai Controllers

Per ora non c'è interfaccia utente. I controller sono classi Java che i test (ed eventualmente un `Main` dimostrativo) chiamano direttamente. I mockup Mantine della SRS restano documentazione. Una CLI o una UI web (uno strato HTTP sottile sopra i controller) si possono aggiungere dopo senza toccare gli strati sottostanti, quindi rimandarle non costa nulla. Per lo stesso motivo l'invio dell'email di U-02 passa da un'interfaccia `EmailSender` con un'implementazione fittizia: niente SMTP reale.
