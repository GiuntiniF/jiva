package jiva.domainmodel.coaching;

/** Stato di un {@link Appointment}. */
public enum BookingStatus {

    /** Richiesta in attesa: il PT non ha ancora risposto. */
    PENDING,

    /** Richiesta confermata dal PT. */
    CONFIRMED,

    /** Richiesta rifiutata dal PT. */
    REJECTED
}
