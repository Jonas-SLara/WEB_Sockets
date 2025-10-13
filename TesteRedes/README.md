# Visão Geral
Aplicativo P2P para trocar mensagens numa mesma sub-rede usando Java (pacote java.net) e Swing para interface. Comunicação toda pela porta UDP 8080 (descoberta e mensagens). Cada nó:

- [ ] Anuncia sua presença (sonda) periodicamente (a cada 5s).
- [ ] Mantém lista de usuários on-line (descoberta via sondas).
- [ ] Abre janelas de chat individuais para enviar/receber mensagens unicast (IP do destinatário).

- [ ] Possui janela fixa para chat de grupo (envia para todos os nós).

- [ ] Fecha/avisa sessões enviando mensagem fim_chat.
- [ ] Remove usuário se não receber sonda há >30s.

# Requisitos funcionais detalhados

1. Descoberta (Sonda)

Envio de datagramas UDP contendo JSON com tipoMensagem: "sonda", usuario, status.

2. Periodicidade

A cada 5 segundos enviar sonda para todos os hosts da mesma sub-rede.

3. Ao receber uma sonda

- Se remetente for outro nó -> cadastrar/atualizar lista de usuários on-line com IP e status.

- Ignorar mensagens de sonda vindas de si próprio.

- Se não receber sondas de um usuário por >30s, removê-lo da lista on-line.

4. Mensagens individuais

- Enviar JSON msg_individual ao IP do outro nó (porta 8080).

- Ao receber msg_individual, abrir (se necessário) a janela de chat associada ao IP do remetente e mostrar a mensagem.

5. Mensagens de grupo

- Sempre terá uma janela de grupo visível.

- Para enviar ao grupo, enviar JSON msg_grupo para todos os nós da sub-rede (broadcast ou iteração).

- Todas as mensagens msg_grupo recebidas vão para a janela de grupo.

6. Encerramento de chat

- Se o usuário fechar a janela de chat individual, enviar fim_chat ao IP do outro e fechar a janela de ambos.

- Ao receber fim_chat, mostrar aviso (por exemplo, “Usuário X finalizou o chat”) e fechar janela do chat daquela sessão.

7. Interface

- Deve permitir múltiplas janelas de chat simultâneas.

- Main window com lista de usuários on-line (nome, status, IP) e botão/duplo-clique para abrir chat individual.

- Janela de grupo sempre aberta.

# Formato JSON (exemplos literais)

Mensagem Sonda
```json
{
  "tipoMensagem": "sonda",
  "usuario": "Joao",
  "status": "Disponivel"
}
```

Mensagem Individual
```json
{
  "tipoMensagem": "msg_individual",
  "usuario": "Joao",
  "status": "Disponivel",
  "msg": "Oi, tudo bem?"
}
```

Mensagem Fim chat
```json
{
  "tipoMensagem": "fim_chat",
  "usuario": "Joao"
}
```

Mensagem Grupo
```json
{
  "tipoMensagem": "msg_grupo",
  "usuario": "Joao",
  "status": "Disponivel",
  "msg": "Mensagem para todo mundo"
}
```