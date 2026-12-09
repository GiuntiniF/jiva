#!/usr/bin/env -S uv run
"""Applica le operazioni di questa spec a una COPIA del modello Gaphor.

Adattamento di .scratch/controllers/genera_controllers.py (da cui riusa il
caricamento del modello): lì si creavano classi nuove, qui si lavora solo su
classi che esistono già.

Legge spec.md (in questa cartella). Ogni "## N. <Sezione>, diagramma ..."
indica il package sotto "App PT" (Domain Model, Controllers); sotto, ogni voce
con un blocco ``` è una modifica:
  - "- [ ] **`Classe`**: ..."            accoda le operazioni del blocco a
                                         quelle che la classe ha già;
  - "- [ ] **`Classe.operazione`**: ..." riscrive sul posto la firma di quella
                                         operazione (stesso id, stessa
                                         posizione nella lista).
Le voci già barrate (~~...~~) si leggono come le altre.

Le firme passano allo stesso parser della scheda Operazioni di Gaphor. Se
qualcosa non torna (classe assente o non unica, operazione da riscrivere
assente, operazione da accodare già presente con un'altra firma, firma non
letta per intero dal parser) lo script si ferma senza scrivere niente.
Rilanciarlo su un modello già aggiornato è innocuo: salta ciò che c'è già.

Cosa NON fa: note, diagrammi, sequenze, dimensioni delle viste. Le operazioni
nuove compaiono da sole dove la classe è già disegnata.

Il file originale non viene mai scritto. La copia va accanto all'originale:
    docs/softwarereqspec/src/diagrams/class/domain_model.pt09-superset.gaphor
Se la copia esiste già, lo script si ferma: cancellala o rinominala prima.

Uso (dalla radice del repo, con Gaphor chiuso o con il modello salvato):
    gaphor exec .scratch/sequence-diagrams-pt09-superset/applica_operazioni.py

Percorsi diversi con le variabili d'ambiente SUPERSET_MODEL (modello da
leggere) e SUPERSET_OUT (copia da scrivere).
"""

import os
import re
import sys
from pathlib import Path

from gaphor import UML
from gaphor.storage import storage
from gaphor.UML.umlfmt import format_operation
from gaphor.UML.umllex import parse_operation

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
sys.path.insert(0, str(HERE.parent / "controllers"))
from genera_controllers import load  # noqa: E402

SPEC = HERE / "spec.md"
MODEL = Path(
    os.environ.get(
        "SUPERSET_MODEL",
        REPO / "docs/softwarereqspec/src/diagrams/class/domain_model.gaphor",
    )
)
OUT = Path(
    os.environ.get(
        "SUPERSET_OUT", MODEL.with_name(MODEL.stem + ".pt09-superset.gaphor")
    )
)


def read_spec(path):
    """[(sezione, classe, operazione da riscrivere o None, [firme])]"""
    changes = []
    section = current = None
    in_block = False
    for line in path.read_text(encoding="utf-8").splitlines():
        if line.strip().startswith("```"):
            in_block = not in_block
        elif in_block:
            if current and line.strip():
                current[3].append(line.strip())
        elif line.startswith("## "):
            m = re.match(r"^## \d+\. (.+), diagramma `", line)
            section, current = (m.group(1) if m else None), None
        elif line.startswith("- "):
            m = re.match(r"^- \[[ x]\] (?:~~)?\*\*`(\w+)(?:\.(\w+))?`\*\*", line)
            current = (section, m.group(1), m.group(2), []) if section and m else None
            if current:
                changes.append(current)
    return [c for c in changes if c[3]]


def show(op):
    return format_operation(op, visibility=True, type=True, multiplicity=True)


def normal(signature):
    return re.sub(r"\s+", "", signature)


def find_class(factory, section, name):
    """L'unica classe con quel nome sotto "App PT/<sezione>"."""

    def in_section(cls):
        names = []
        pkg = cls.package
        while pkg is not None:
            names.insert(0, pkg.name)
            pkg = pkg.nestingPackage
        return names[:2] == ["App PT", section]

    found = [c for c in factory.select(UML.Class) if c.name == name and in_section(c)]
    if len(found) != 1:
        sys.exit(f"{section}/{name}: attesa 1 classe, trovate {len(found)}.")
    return found[0]


def parse_checked(op, cls, line):
    parse_operation(op, line)
    # Se non capisce la riga, il parser la mette tutta nel nome. Un parametro
    # scritto male finisce invece tutto nel nome del parametro, senza tipo.
    if (
        not re.fullmatch(r"\w+", op.name)
        or any(not p.typeValue for p in op.ownedParameter)
        or normal(show(op)) != normal(line)
    ):
        sys.exit(f"{cls.name}: firma letta male.\n  spec:   {line}\n  Gaphor: {show(op)}")


def append(factory, cls, line):
    name = re.sub(r"^[+\-#~]\s*", "", line).split("(", 1)[0].strip()
    for op in cls.ownedOperation:
        if op.name != name:
            continue
        if normal(show(op)) == normal(line):
            print(f"= {cls.name}: {line}")
            return 0
        sys.exit(f"{cls.name}.{name} esiste già con un'altra firma:\n  {show(op)}")
    op = factory.create(UML.Operation)
    cls.ownedOperation = op
    parse_checked(op, cls, line)
    print(f"+ {cls.name}: {show(op)}")
    return 1


def rewrite(cls, name, line):
    found = [op for op in cls.ownedOperation if op.name == name]
    if len(found) != 1:
        sys.exit(f"{cls.name}.{name}: attesa 1 operazione, trovate {len(found)}.")
    op = found[0]
    before = show(op)
    if normal(before) == normal(line):
        print(f"= {cls.name}: {line}")
        return 0
    parse_checked(op, cls, line)
    print(f"~ {cls.name}: {before}\n  {' ' * len(cls.name)}→ {show(op)}")
    return 1


def main():
    if not SPEC.exists():
        sys.exit(f"Spec non trovata: {SPEC}")
    if not MODEL.exists():
        sys.exit(f"Modello non trovato: {MODEL}")
    if OUT.resolve() == MODEL.resolve():
        sys.exit("La copia coincide con l'originale: lo script non lo scrive mai.")
    if OUT.exists():
        sys.exit(f"La copia esiste già: {OUT}\nCancellala o rinominala prima.")

    factory = load(MODEL)
    done = 0
    for section, name, operation, lines in read_spec(SPEC):
        cls = find_class(factory, section, name)
        if operation:
            if len(lines) != 1:
                sys.exit(f"{name}.{operation}: attesa una firma, trovate {len(lines)}.")
            done += rewrite(cls, operation, lines[0])
        else:
            done += sum(append(factory, cls, line) for line in lines)

    if not done:
        print("\nNiente da fare: il modello ha già tutte le operazioni della spec.")
        return

    with open(OUT, "w", encoding="utf-8") as f:
        storage.save(f, factory)

    print(f"\n{done} modifiche. Copia scritta in: {OUT}")
    print("Aprila in Gaphor e controllala. Se va bene, sostituisci l'originale:")
    print(f"    mv {OUT} {MODEL}")


if __name__ == "__main__":
    main()
