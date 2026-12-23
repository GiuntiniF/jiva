package jiva.domainmodel.user;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.valuetype.Weight;
import jiva.domainmodel.valuetype.WeightMeasureUnit;

/**
 * Atleta: l'utente che un PT registra e segue.
 *
 * <p>La data di nascita, l'altezza e il peso mancano fino al completamento del
 * profilo (A-01). L'altezza è in centimetri.
 */
public class Athlete extends User {

    private LocalDate birthDate;
    private Double height;
    private Weight weight;

    /**
     * Crea un atleta nuovo, con il profilo incompleto (PT-02).
     *
     * @param firstName il nome, non vuoto
     * @param lastName il cognome, non vuoto
     * @param email l'email, salvata in minuscolo
     * @param hashedPassword l'impronta della password temporanea
     * @throws DomainRuleException se il nome o il cognome è vuoto, o se
     *     l'email non è in un formato valido
     */
    public Athlete(String firstName, String lastName, String email, String hashedPassword) {
        super(firstName, lastName, email, hashedPassword);
    }

    private Athlete(UUID id, String firstName, String lastName, String email, String hashedPassword,
            WeightMeasureUnit preferredWeightUnit, LocalDate birthDate, Double height, Weight weight) {
        super(id, firstName, lastName, email, hashedPassword, preferredWeightUnit);
        this.birthDate = birthDate;
        this.height = height;
        this.weight = weight;
    }

    /**
     * Ricostruisce un atleta già salvato, senza riapplicare le regole di
     * creazione (ADR-0010). Lo chiamano solo i DAO.
     *
     * @param birthDate la data di nascita, {@code null} se manca
     * @param height l'altezza in centimetri, {@code null} se manca
     * @param weight il peso corporeo, {@code null} se manca
     */
    public static Athlete reconstitute(UUID id, String firstName, String lastName, String email,
            String hashedPassword, WeightMeasureUnit preferredWeightUnit, LocalDate birthDate,
            Double height, Weight weight) {
        return new Athlete(id, firstName, lastName, email, hashedPassword, preferredWeightUnit,
                birthDate, height, weight);
    }

    public Optional<LocalDate> getBirthDate() {
        return Optional.ofNullable(birthDate);
    }

    /**
     * Imposta la data di nascita (A-01, A-04).
     *
     * @param birthDate la data di nascita, non futura
     * @param today la data odierna
     * @throws DomainRuleException se la data di nascita è futura
     */
    public void setBirthDate(LocalDate birthDate, LocalDate today) {
        Objects.requireNonNull(birthDate, "birthDate");
        Objects.requireNonNull(today, "today");
        if (birthDate.isAfter(today)) {
            throw new DomainRuleException("La data di nascita non può essere futura.");
        }
        this.birthDate = birthDate;
    }

    /**
     * @return l'altezza in centimetri, se presente
     */
    public Optional<Double> getHeight() {
        return Optional.ofNullable(height);
    }

    /**
     * Imposta l'altezza (A-01, A-04).
     *
     * @param height l'altezza in centimetri, finita e positiva
     * @throws DomainRuleException se l'altezza non è un numero finito e positivo
     */
    public void setHeight(double height) {
        if (!Double.isFinite(height) || height <= 0) {
            throw new DomainRuleException("L'altezza deve essere un numero maggiore di zero.");
        }
        this.height = height;
    }

    public Optional<Weight> getWeight() {
        return Optional.ofNullable(weight);
    }

    /**
     * Imposta il peso corporeo (A-01, A-04).
     *
     * @param weight il peso, maggiore di zero
     * @throws DomainRuleException se il peso è zero
     */
    public void setWeight(Weight weight) {
        Objects.requireNonNull(weight, "weight");
        if (weight.kilograms() <= 0) {
            throw new DomainRuleException("Il peso dell'atleta deve essere maggiore di zero.");
        }
        this.weight = weight;
    }

    /**
     * Calcola gli anni compiuti alla data odierna.
     *
     * @param today la data odierna
     * @return l'età in anni
     * @throws IllegalStateException se manca la data di nascita: chi chiama
     *     controlla prima che il dato sia presente
     */
    public int getAge(LocalDate today) {
        Objects.requireNonNull(today, "today");
        if (birthDate == null) {
            throw new IllegalStateException("La data di nascita dell'atleta manca.");
        }
        return Period.between(birthDate, today).getYears();
    }

    /**
     * @return {@code true} se la data di nascita, l'altezza e il peso sono presenti
     */
    public boolean isProfileComplete() {
        return birthDate != null && height != null && weight != null;
    }
}
