# UDP Chat — Interface Swing
**Disciplina:** Sistemas Computacionais Distribuídos  
**Instituto:** IFSULDEMINAS — Campus Machado

---

## Estrutura do Projeto

```
udp-chat/
├── src/
│   └── br/edu/ifsuldeminas/sd/chat/
│       ├── ChatException.java        ← Encapsula erros da API
│       ├── Sender.java               ← Interface de envio
│       ├── Receiver.java             ← Interface de recebimento
│       ├── MessageContainer.java     ← Interface do container de mensagens
│       ├── UDPSender.java            ← Implementação UDP do Sender
│       ├── UDPReceiver.java          ← Implementação UDP do Receiver
│       ├── ChatFactory.java          ← Fábrica de Sender/Receiver
│       └── client/
│           ├── SwingChatUI.java      ← ★ Interface gráfica Swing (NOVA)
│           ├── SysOutContainer.java  ← Container de console (original)
│           └── Chat.java             ← Cliente de console (original)
├── compile.bat    ← Compilação no Windows
├── compile.sh     ← Compilação no Linux/Mac
└── README.md
```

---

## Como compilar

### Windows
```
compile.bat
```

### Linux / Mac
```bash
chmod +x compile.sh
./compile.sh
```

Isso gera os `.class` na pasta `bin/`.

---

## Como executar (Interface Gráfica)

```bash
java -cp bin br.edu.ifsuldeminas.sd.chat.client.SwingChatUI
```

Para simular dois usuários na mesma máquina, abra **duas janelas**:

| Usuário A              | Usuário B              |
|------------------------|------------------------|
| Porta local: `5001`    | Porta local: `5002`    |
| IP remoto: `127.0.0.1` | IP remoto: `127.0.0.1` |
| Porta remota: `5002`   | Porta remota: `5001`   |
| Nome: `Alice`          | Nome: `Bob`            |

---

## Funcionalidades da Interface Gráfica

- Campo para **porta local** (onde este cliente escuta)
- Campo para **IP remoto** (destino das mensagens)
- Campo para **porta remota** (porta do destinatário)
- Campo para o **nome/apelido** do usuário
- Botão **Conectar** (ou tecle Enter em qualquer campo de conexão)
- **Área de mensagens** com bolhas estilizadas:
  - Mensagens enviadas: bolha roxa alinhada à direita
  - Mensagens recebidas: bolha escura alinhada à esquerda
  - Timestamp em cada bolha
- Campo de texto + botão **Enviar** (ou tecle **Enter** para enviar)
- Indicador de status online/offline

---

## Observações técnicas

- `SwingChatUI` implementa `MessageContainer` da API original
- A API de chat **não foi modificada** em nada
- O recebimento de mensagens atualiza a UI via `SwingUtilities.invokeLater`  
  (boa prática: nunca atualizar Swing de threads que não sejam a EDT)
- Bytes nulos do buffer UDP são removidos antes de processar a mensagem
