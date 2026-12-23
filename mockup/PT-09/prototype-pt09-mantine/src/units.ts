// PROTOTIPO USA E GETTA. Unità di misura dei pesi (U-03). Questo file è uguale in U-03, PT-05, PT-08 e PT-09.
// Lo stato dei prototipi tiene i pesi sempre in kg, senza arrotondarli: si converte solo a schermo e nei campi.

export type Unit = "KG" | "LB";
/** WeightMeasureUnit.kilogramsPerUnit. */
const KILOGRAMS_PER_UNIT: Record<Unit, number> = { KG: 1, LB: 0.45359237 };
/** User.preferredWeightUnit dell'utente che guarda la pagina. */
export const pref: { unit: Unit } = { unit: "KG" };

export const symbolOf = (u: Unit) => u.toLowerCase();
export const symbol = () => symbolOf(pref.unit);
/** Una cifra decimale, metà per eccesso. Il termine 1e-9 corregge i prodotti come 82,5 × 0,7 = 57,7499…. */
const round1 = (v: number) => Math.round(v * 10 + 1e-9) / 10;
/** Weight.valueIn(unit), arrotondato per la visualizzazione. */
export const shown = (kg: number, u: Unit = pref.unit) => round1(kg / KILOGRAMS_PER_UNIT[u]);
/** Weight.of(value, unit). */
export const toKg = (value: number, u: Unit = pref.unit) => value * KILOGRAMS_PER_UNIT[u];
export const weightLabel = (kg: number, u: Unit = pref.unit) => `${shown(kg, u).toLocaleString("it-IT", { maximumFractionDigits: 1 })} ${symbolOf(u)}`;
export const toggleUnit = () => { pref.unit = pref.unit === "KG" ? "LB" : "KG"; };
