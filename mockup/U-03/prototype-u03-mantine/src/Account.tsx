// PROTOTIPO USA E GETTA. Pagina dell'account con la sezione dell'unità di misura dei pesi.
import { Avatar, Badge, Box, Button, Group, Paper, SegmentedControl, Stack, Text, Title } from "@mantine/core";
import { IconCheck } from "@tabler/icons-react";
import { S, USERS, cancel, isDirty, save, useUpdate } from "./store";
import { type Unit, weightLabel } from "./units";

const EXAMPLE_KG = 100;

export function Account() {
  const update = useUpdate();
  const u = USERS[S.role];
  return (
    <Stack gap="lg">
      <Title order={2}>Il mio account</Title>
      <Paper withBorder radius="md" p="lg">
        <Group>
          <Avatar size={56} radius="xl" color="grape">{u.initials}</Avatar>
          <Box style={{ flex: 1, minWidth: 0 }}>
            <Group gap="xs"><Text fw={600}>{u.name}</Text><Badge variant="light">{u.role === "PT" ? "Personal Trainer" : "Atleta"}</Badge></Group>
            <Text size="sm" c="dimmed">{u.email}</Text>
          </Box>
        </Group>
      </Paper>
      <Paper withBorder radius="md" p="lg">
        <form onSubmit={(e) => { e.preventDefault(); update(save); }}>
          <Stack gap="md">
            <Box>
              <Title order={3} size="h4" id="unit-title">Unità di misura dei pesi</Title>
              <Text size="sm" c="dimmed">Vale per tutti i pesi che vedi e che inserisci: carichi degli esercizi e peso corporeo.</Text>
            </Box>
            <SegmentedControl aria-labelledby="unit-title" value={S.choice} onChange={(v) => update(() => { S.choice = v as Unit; })} style={{ alignSelf: "flex-start" }}
              data={[{ value: "KG", label: "Chilogrammi (kg)" }, { value: "LB", label: "Libbre (lb)" }]} />
            <Text size="sm">Esempio: un carico di {weightLabel(EXAMPLE_KG, "KG")} {S.choice === "KG" ? "resta" : "diventa"} <Text span fw={600}>{weightLabel(EXAMPLE_KG, S.choice)}</Text>.</Text>
            <Text size="xs" c="dimmed">
              {u.role === "PT" ? "La scelta vale solo per il tuo account. I tuoi atleti vedono i pesi nella loro unità." : "La scelta vale solo per il tuo account. Il tuo PT vede i pesi nella sua unità."} I pesi già inseriti non cambiano: il sistema li converte quando li mostra.
            </Text>
            <Group justify="space-between" mt="sm">
              <Button variant="default" disabled={!isDirty()} onClick={() => update(cancel)}>Annulla</Button>
              <Button type="submit" leftSection={<IconCheck size={16} />} disabled={!isDirty()}>Salva</Button>
            </Group>
          </Stack>
        </form>
      </Paper>
    </Stack>
  );
}
