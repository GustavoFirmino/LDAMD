# Roteiro de Laboratório — Revisão de Redes de Computadores

**Aluno:** Gustavo Pessoa Firmino Duarte
**Disciplina:** Laboratório de Desenvolvimento de Aplicações Móveis e Distribuídas
**OFFSET pessoal (2 últimos dígitos da matrícula):** 47

Central de Avisos da Turma implementada de 4 formas (TCP, UDP, Multicast, WebSocket), cada uma em Java e Python.

## Estrutura

```
roteiro-02-redes/
├── java/{tcp,udp,multicast,websocket}
├── python/{tcp,udp,multicast,websocket}
├── evidencias/{tcp,udp,multicast,websocket}
├── RESPOSTAS.md
└── README.md
```

## Portas usadas (porta-base + OFFSET 47)

| Parte | Porta-base | Porta usada |
|---|---|---|
| A — TCP | 5000 | 5047 |
| B — UDP | 5001 | 5048 |
| C — Multicast | 4446 | 4493 |
| D — WebSocket (Java) | 8887 | 8934 |
| D — WebSocket (Python) | 8888 | 8935 |

## Como executar

### Parte A — TCP

```powershell
cd java/tcp
javac ServidorTCP.java ClienteTCP.java
java ServidorTCP        # terminal 1
java ClienteTCP         # terminal 2
```

```powershell
cd python/tcp
python servidor_tcp.py     # terminal 1
python cliente_tcp.py      # terminal 2
```

Comandos aceitos pelo cliente: qualquer texto (eco), `hora` (retorna o horário do servidor) e `sair`.

### Parte B — UDP

```powershell
cd java/udp
javac ServidorUDP.java ClienteUDP.java
java ServidorUDP        # terminal 1
java ClienteUDP         # terminal 2
```

```powershell
cd python/udp
python servidor_udp.py     # terminal 1
python cliente_udp.py      # terminal 2
```

### Parte C — Multicast

```powershell
cd java/multicast
javac ServidorMulticast.java ClienteMulticast.java
java ClienteMulticast     # um ou mais terminais, primeiro
java ServidorMulticast    # depois, em outro terminal
```

```powershell
cd python/multicast
python cliente_multicast.py     # um ou mais terminais, primeiro
python servidor_multicast.py    # depois, em outro terminal
```

### Parte D — WebSocket

```powershell
cd java/websocket
mvn compile exec:java -Dexec.mainClass=MuralServidor      # terminal 1
mvn compile exec:java -Dexec.mainClass=MuralCliente        # terminal(is) seguinte(s)
```

```powershell
cd python/websocket
pip install websockets
python mural_servidor.py     # terminal 1
python mural_cliente.py      # terminal(is) seguinte(s)
```

## Testes realizados

Todas as 8 combinações (4 protocolos × 2 linguagens) foram compiladas e executadas localmente com sucesso (servidor + cliente automatizados, mesma máquina) antes da entrega. Detalhes e evidências textuais das execuções estão descritos em [RESPOSTAS.md](RESPOSTAS.md).

> **Sobre a pasta `evidencias/`:** os prints de tela exigidos pelo roteiro (mostrando dois terminais lado a lado, com `Get-Date` visível para comprovar autoria da execução) precisam ser capturados durante a execução ao vivo, em aula ou fora dela — veja o `README.md` de cada subpasta em `evidencias/` para o nome de arquivo esperado.
