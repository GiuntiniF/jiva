# L'utente autenticato è una `Session` passata ai controller

Il login (U-01) restituisce un oggetto `Session` con l'id e il ruolo dell'utente. I controller lo ricevono come parametro e ne leggono, per esempio, il `ptId` da passare ai service. È la "sessione" da cui, secondo la SRS, il controller legge l'id. Non usiamo uno stato globale dell'utente loggato: non funzionerebbe con più utenti contemporanei. Così una futura UI web (ADR-0003) dovrà solo ricostruire la `Session` dal cookie o dal token, e i controller resteranno invariati.
