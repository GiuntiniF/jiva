package jiva.domainmodel.user;

import java.util.UUID;
import jiva.domainmodel.shared.DomainRuleException;
import jiva.domainmodel.valuetype.WeightMeasureUnit;

/**
 * Personal trainer: l'utente che segue gli atleti e assegna le schede.
 */
public class PT extends User {

    /**
     * Crea un PT nuovo (PT-01).
     *
     * @param firstName il nome, non vuoto
     * @param lastName il cognome, non vuoto
     * @param email l'email, salvata in minuscolo
     * @param hashedPassword l'impronta della password
     * @throws DomainRuleException se il nome o il cognome è vuoto, o se
     *     l'email non è in un formato valido
     */
    public PT(String firstName, String lastName, String email, String hashedPassword) {
        super(firstName, lastName, email, hashedPassword);
    }

    private PT(UUID id, String firstName, String lastName, String email, String hashedPassword,
            WeightMeasureUnit preferredWeightUnit) {
        super(id, firstName, lastName, email, hashedPassword, preferredWeightUnit);
    }

    /**
     * Ricostruisce un PT già salvato, senza riapplicare le regole di creazione
     * (ADR-0010). Lo chiamano solo i DAO.
     */
    public static PT reconstitute(UUID id, String firstName, String lastName, String email,
            String hashedPassword, WeightMeasureUnit preferredWeightUnit) {
        return new PT(id, firstName, lastName, email, hashedPassword, preferredWeightUnit);
    }
}
