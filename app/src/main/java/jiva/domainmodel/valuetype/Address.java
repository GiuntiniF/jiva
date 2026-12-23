package jiva.domainmodel.valuetype;

/**
 * Indirizzo di una palestra.
 *
 * @param street la via e il numero civico
 * @param city la città
 * @param postalCode il codice postale
 */
public record Address(String street, String city, String postalCode) {
}
