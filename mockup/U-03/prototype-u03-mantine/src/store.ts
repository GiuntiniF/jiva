// PROTOTIPO USA E GETTA. Utenti d'esempio (gli stessi di U-01) e stato in memoria, mutabile: ogni azione chiama update().
import { createContext, useContext } from "react";
import { notifications } from "@mantine/notifications";
import { type Unit, pref, symbolOf } from "./units";

export type Role = "PT" | "Atleta";
export type User = { role: Role; name: string; initials: string; email: string; nav: string[] };
export const USERS: Record<Role, User> = {
  PT: { role: "PT", name: "Anna Neri", initials: "AN", email: "anna.neri@mail.it", nav: ["Atleti", "Schede", "Palestre", "Appuntamenti"] },
  Atleta: { role: "Atleta", name: "Mario Rossi", initials: "MR", email: "mario.rossi@mail.it", nav: ["Schede", "Palestre", "Appuntamenti"] },
};

/** Le preferenze sono per account: PT e atleta possono avere unità diverse. */
const initSaved = (): Record<Role, Unit> => ({ PT: "KG", Atleta: "KG" });
export const S = { role: "PT" as Role, saved: initSaved(), choice: "KG" as Unit, showState: false };

export const UpdateContext = createContext<(fn?: () => void) => void>(() => {});
export const useUpdate = () => useContext(UpdateContext);

export function signIn(role: Role) { S.role = role; S.choice = pref.unit = S.saved[role]; }
export function reset() { S.saved = initSaved(); signIn("PT"); }
export const isDirty = () => S.choice !== S.saved[S.role];
export const cancel = () => { S.choice = S.saved[S.role]; };
/** UserService.setPreferredWeightUnit. */
export function save() {
  S.saved[S.role] = pref.unit = S.choice;
  notifications.show({ title: "Unità di misura salvata", message: `Da ora vedi e inserisci tutti i pesi in ${symbolOf(S.choice)}.`, color: "green" });
}
