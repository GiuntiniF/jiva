package jiva.domainmodel.valuetype;

import java.util.Objects;
import jiva.domainmodel.shared.DomainRuleException;

/**
 * Peso in chilogrammi: il carico di un esercizio.
 *
 * <p>Il valore è sempre in chilogrammi e non è mai arrotondato: l'unità di
 * misura dell'utente serve solo alla creazione ({@link #of}) e alla lettura
 * ({@link #valueIn}). Un {@code Weight} non cambia dopo la creazione.
 *
 * @param kilograms il peso in chilogrammi, finito e non negativo
 */
public record Weight(double kilograms) {

    /**
     * @throws DomainRuleException se il peso è negativo o non è un numero finito
     */
    public Weight {
        if (!Double.isFinite(kilograms) || kilograms < 0) {
            throw new DomainRuleException("Il peso deve essere un numero maggiore o uguale a zero.");
        }
    }

    /**
     * Crea un peso da un valore espresso in {@code unit}.
     *
     * @param value il valore nell'unità indicata, non negativo
     * @param unit l'unità di misura del valore
     * @return il peso in chilogrammi
     * @throws DomainRuleException se il valore è negativo o non è un numero finito
     */
    public static Weight of(double value, WeightMeasureUnit unit) {
        Objects.requireNonNull(unit, "unit");
        return new Weight(value * unit.kilogramsPerUnit());
    }

    /**
     * Restituisce il valore del peso in {@code unit}, senza arrotondamento.
     *
     * @param unit l'unità di misura richiesta
     * @return il valore nell'unità indicata
     */
    public double valueIn(WeightMeasureUnit unit) {
        Objects.requireNonNull(unit, "unit");
        return kilograms / unit.kilogramsPerUnit();
    }

    /**
     * Crea un nuovo peso con il valore moltiplicato per {@code multiplier}.
     * Il risultato non è arrotondato.
     *
     * @param multiplier il fattore, non negativo
     * @return il nuovo peso
     * @throws DomainRuleException se il fattore è negativo o non è un numero finito
     */
    public Weight scaledBy(double multiplier) {
        if (!Double.isFinite(multiplier) || multiplier < 0) {
            throw new DomainRuleException("Il fattore del peso deve essere un numero maggiore o uguale a zero.");
        }
        return new Weight(kilograms * multiplier);
    }
}
