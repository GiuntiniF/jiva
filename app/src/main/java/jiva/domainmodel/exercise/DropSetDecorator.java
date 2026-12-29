package jiva.domainmodel.exercise;

import java.math.BigDecimal;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.valuetype.Weight;

/**
 * Attività con un drop-set.
 *
 * <p>Alla fine dell'ultima serie l'atleta riduce il carico e continua senza
 * pausa fino al cedimento. La parte con il carico ridotto è la discesa. Un
 * drop-set ha una sola discesa: per avere più discese si annidano più
 * {@code DropSetDecorator}. La discesa non aggiunge volume. La classe è
 * immutabile.
 */
public class DropSetDecorator extends WorkoutActivityDecorator {

    private final double weightMultiplier;

    /**
     * Crea un drop-set nuovo (PT-04, variazione 9a).
     *
     * @param activity l'attività a cui si applica il drop-set
     * @param weightMultiplier il moltiplicatore del carico
     * @throws DomainRuleException se il moltiplicatore non è un numero
     *     maggiore di 0 e minore di 1
     */
    DropSetDecorator(WorkoutActivity activity, double weightMultiplier) {
        super(activity);
        this.weightMultiplier = requireValid(weightMultiplier);
    }

    private DropSetDecorator(UUID id, WorkoutActivity activity, double weightMultiplier) {
        super(id, activity);
        this.weightMultiplier = weightMultiplier;
    }

    /**
     * Ricostruisce un drop-set già salvato, senza riapplicare le regole di
     * creazione (ADR-0010). Lo chiamano solo i DAO.
     */
    public static DropSetDecorator reconstitute(UUID id, WorkoutActivity activity, double weightMultiplier) {
        return new DropSetDecorator(id, activity, weightMultiplier);
    }

    private static double requireValid(double weightMultiplier) {
        // La condizione è negata per rifiutare anche NaN.
        if (!(weightMultiplier > 0 && weightMultiplier < 1)) {
            throw new DomainRuleException(
                    "Il moltiplicatore del drop-set deve essere un numero maggiore di 0 e minore di 1.");
        }
        return weightMultiplier;
    }

    public double getWeightMultiplier() {
        return weightMultiplier;
    }

    /**
     * Restituisce il carico della discesa (PT-05, Nota 2). Il risultato non è
     * arrotondato.
     *
     * @param weight il carico da ridurre. Con drop-set annidati è il carico
     *     della discesa precedente
     */
    public Weight getDropWeight(Weight weight) {
        return weight.scaledBy(weightMultiplier);
    }

    /**
     * Aggiunge la discesa al testo dell'attività, per esempio
     * {@code 4 × 6 (drop-set × 0,7 al cedimento)}.
     */
    @Override
    public String getVolumeText() {
        return super.getVolumeText() + " (drop-set × " + multiplierText() + " al cedimento)";
    }

    /** Usa sempre la virgola decimale. Non usa mai la notazione scientifica. */
    private String multiplierText() {
        return BigDecimal.valueOf(weightMultiplier).stripTrailingZeros().toPlainString().replace('.', ',');
    }

    /** Chiama solo {@code visitDropSet}. È il visitor che visita l'attività contenuta. */
    @Override
    public void accept(WorkoutActivityVisitor visitor) {
        visitor.visitDropSet(this);
    }
}
