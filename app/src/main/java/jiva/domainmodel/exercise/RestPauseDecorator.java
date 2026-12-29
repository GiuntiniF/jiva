package jiva.domainmodel.exercise;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;

/**
 * Attività con il rest-pause.
 *
 * <p>L'atleta arriva al cedimento, fa una breve pausa e continua con lo stesso
 * carico, di nuovo fino al cedimento. Ogni ripresa è una miniserie. Le
 * miniserie non aggiungono volume. La classe è immutabile.
 */
public class RestPauseDecorator extends WorkoutActivityDecorator {

    private static final Duration MIN_REST_TIME_BETWEEN_REPS = Duration.ofSeconds(1);

    private final Duration restTimeBetweenReps;

    /**
     * Crea un rest-pause nuovo (PT-04, variazione 9a).
     *
     * @param activity l'attività a cui si applica il rest-pause
     * @param restTimeBetweenReps la pausa tra una miniserie e l'altra
     * @throws DomainRuleException se la pausa dura meno di un secondo
     */
    RestPauseDecorator(WorkoutActivity activity, Duration restTimeBetweenReps) {
        super(activity);
        this.restTimeBetweenReps = requireValid(restTimeBetweenReps);
    }

    private RestPauseDecorator(UUID id, WorkoutActivity activity, Duration restTimeBetweenReps) {
        super(id, activity);
        this.restTimeBetweenReps = Objects.requireNonNull(restTimeBetweenReps, "restTimeBetweenReps");
    }

    /**
     * Ricostruisce un rest-pause già salvato, senza riapplicare le regole di
     * creazione (ADR-0010). Lo chiamano solo i DAO.
     */
    public static RestPauseDecorator reconstitute(UUID id, WorkoutActivity activity, Duration restTimeBetweenReps) {
        return new RestPauseDecorator(id, activity, restTimeBetweenReps);
    }

    private static Duration requireValid(Duration restTimeBetweenReps) {
        Objects.requireNonNull(restTimeBetweenReps, "restTimeBetweenReps");
        if (restTimeBetweenReps.compareTo(MIN_REST_TIME_BETWEEN_REPS) < 0) {
            throw new DomainRuleException("La pausa tra le miniserie deve durare almeno un secondo.");
        }
        return restTimeBetweenReps;
    }

    /**
     * Restituisce la pausa tra una miniserie e l'altra. È diversa da
     * {@link #getRestTime()}, che è il recupero tra le serie.
     */
    public Duration getRestTimeBetweenReps() {
        return restTimeBetweenReps;
    }

    /**
     * Aggiunge la pausa al testo dell'attività, per esempio
     * {@code 3 × 8 (rest-pause, 15 s tra le miniserie)}. La pausa è sempre in
     * secondi.
     */
    @Override
    public String getVolumeText() {
        return super.getVolumeText() + " (rest-pause, " + restTimeBetweenReps.toSeconds() + " s tra le miniserie)";
    }

    /** Chiama solo {@code visitRestPause}. È il visitor che visita l'attività contenuta. */
    @Override
    public void accept(WorkoutActivityVisitor visitor) {
        visitor.visitRestPause(this);
    }
}
