// PROTOTIPO USA E GETTA. U-03 nello stile scelto per PT-05. La pagina è uguale per PT e atleta: cambia solo il menu.
// La barra in basso serve solo al prototipo: ha l'attributo data-prototype-bar, così gli screenshot la possono nascondere.
import { useReducer } from "react";
import { Avatar, Box, Code, Container, Group, Paper, Text, UnstyledButton } from "@mantine/core";
import { IconBarbell } from "@tabler/icons-react";
import { S, USERS, UpdateContext, reset, signIn } from "./store";
import { Account } from "./Account";

const stateDump = () => [
  `Utente: ${USERS[S.role].name} (${S.role})`,
  `Unità scelta nel form: ${S.choice}`,
  "", "Unità salvate (preferredWeightUnit):",
  `  Anna Neri (PT)        ${S.saved.PT}`,
  `  Mario Rossi (Atleta)  ${S.saved.Atleta}`,
].join("\n");

function Header() {
  const u = USERS[S.role];
  return (
    <Box component="header" mb="lg" style={{ borderBottom: "1px solid var(--mantine-color-default-border)" }}>
      <Group h={56} maw={1320} mx="auto" gap="lg">
        <Group gap={6}><IconBarbell size={22} /><Text fw={700}>Jiva</Text></Group>
        <Group gap="md" visibleFrom="sm">
          {u.nav.map((n) => <Text key={n} size="sm" c="dimmed">{n}</Text>)}
        </Group>
        {/* L'avatar apre l'account: qui è evidenziato perché è la pagina corrente. */}
        <Avatar size="sm" radius="xl" ml="auto" color="blue" variant="filled">{u.role === "PT" ? "PT" : u.initials}</Avatar>
      </Group>
    </Box>
  );
}

function PrototypeBar({ update }: { update: (fn?: () => void) => void }) {
  const pill: React.CSSProperties = { position: "fixed", left: "50%", transform: "translateX(-50%)", zIndex: 400, background: "var(--mantine-color-dark-9)", color: "white" };
  const btn = { px: "sm", h: 28, fz: "xs", fw: 500, c: "white", style: { borderRadius: 999, whiteSpace: "nowrap" as const } };
  const other = S.role === "PT" ? "Atleta" : "PT";
  return (
    <>
      {S.showState && (
        <Paper data-prototype-bar shadow="xl" radius="md" p="sm" style={{ ...pill, bottom: "calc(68px + env(safe-area-inset-bottom, 0px))", width: "min(640px, calc(100% - 32px))", maxHeight: "50vh", overflow: "auto" }}>
          <Code block style={{ background: "transparent", color: "white", whiteSpace: "pre-wrap" }}>{stateDump()}</Code>
        </Paper>
      )}
      <Group data-prototype-bar gap={4} wrap="nowrap" p={4} style={{ ...pill, bottom: "calc(16px + env(safe-area-inset-bottom, 0px))", borderRadius: 999, boxShadow: "0 8px 24px rgba(0,0,0,.35)", maxWidth: "calc(100% - 32px)" }}>
        <Text size="xs" fw={500} px="sm" style={{ whiteSpace: "nowrap" }}><Text span inherit visibleFrom="xs" opacity={0.6}>Prototipo Mantine · </Text>U-03</Text>
        <Box w={1} h={16} bg="rgba(255,255,255,.25)" style={{ flexShrink: 0 }} />
        <UnstyledButton {...btn} onClick={() => update(() => signIn(other))}>Entra come {other}</UnstyledButton>
        <UnstyledButton {...btn} aria-pressed={S.showState} onClick={() => update(() => { S.showState = !S.showState; })}>{S.showState ? "Nascondi stato" : "Stato"}</UnstyledButton>
        <UnstyledButton {...btn} opacity={0.7} onClick={() => update(reset)}>Reset</UnstyledButton>
      </Group>
    </>
  );
}

export function App() {
  const [, bump] = useReducer((x: number) => x + 1, 0);
  const update = (fn?: () => void) => { fn?.(); bump(); };
  return (
    <UpdateContext.Provider value={update}>
      <Header />
      <Box maw={1320} mx="auto" pb={96}><Container size={640} px={0}><Account /></Container></Box>
      <PrototypeBar update={update} />
    </UpdateContext.Provider>
  );
}
