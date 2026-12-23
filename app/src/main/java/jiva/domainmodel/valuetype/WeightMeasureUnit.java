package jiva.domainmodel.valuetype;

/**
 * Unità di misura di un peso, con il fattore di conversione in chilogrammi.
 *
 * <p>Un {@link Weight} è sempre in chilogrammi: l'unità serve solo a creare un
 * peso da un valore inserito e a mostrarlo nell'unità preferita dall'utente.
 */
public enum WeightMeasureUnit {

    /** Chilogrammi. */
    KG(1.0),

    /** Libbre. 1 lb = 0,45359237 kg (valore esatto, accordo internazionale del 1959). */
    LB(0.45359237);

    private final double kilogramsPerUnit;

    WeightMeasureUnit(double kilogramsPerUnit) {
        this.kilogramsPerUnit = kilogramsPerUnit;
    }

    /**
     * @return i chilogrammi che corrispondono a una unità di misura
     */
    public double kilogramsPerUnit() {
        return kilogramsPerUnit;
    }
}
