# Respostas — Roteiro de Laboratório: Revisão de Redes de Computadores

**Aluno:** Gustavo Pessoa Firmino Duarte
**Disciplina:** Laboratório de Desenvolvimento de Aplicações Móveis e Distribuídas
**OFFSET pessoal (2 últimos dígitos da matrícula):** 47

---

## Parte A — TCP

**1. O que acontece se você iniciar o cliente antes do servidor? Por que isso ocorre, considerando o funcionamento do TCP?**

A conexão falha imediatamente: o `Socket(host, porta)` do cliente lança `java.net.ConnectException: Connection refused` (em Java) ou `ConnectionRefusedError` (em Python). Isso acontece porque o TCP é orientado a conexão — antes de qualquer dado trafegar, é preciso completar o *three-way handshake* (SYN, SYN-ACK, ACK). Se não existe um processo escutando (`bind`/`listen`) na porta de destino, o sistema operacional do host de destino responde ao SYN inicial com um pacote RST (reset), recusando a conexão na hora, em vez de deixar o cliente esperando indefinidamente.

**2. O TCP garante que as mensagens cheguem na ordem em que foram enviadas. Qual mecanismo do protocolo é responsável por isso?**

O mecanismo é a **numeração de sequência (sequence numbers)** de cada segmento TCP. Cada byte enviado recebe um número sequencial; o receptor usa esses números para reordenar segmentos que chegam fora de ordem (por rotas diferentes na rede) e para detectar segmentos perdidos, solicitando reenvio (via ACKs cumulativos) quando necessário. Só depois de reordenados e confirmados os dados são entregues à aplicação — por isso a camada de aplicação nunca "vê" bytes fora de ordem.

**3. Na sua implementação, o que aconteceria se dois clientes tentassem se conectar ao mesmo tempo? O código atual suporta isso? Justifique observando o código do servidor.**

Não suporta atendimento simultâneo. O servidor chama `servidor.accept()` **uma única vez**, fora de qualquer laço, e todo o tratamento da conversa acontece dentro do mesmo bloco `try` sequencial. Um segundo cliente até consegue estabelecer a conexão TCP em nível de SO (o backlog do `ServerSocket` aceita a conexão na fila), mas o servidor nunca chama `accept()` de novo para "pegar" esse segundo cliente — ele fica conectado, porém sem receber nenhuma resposta, até o servidor encerrar (após atender o primeiro cliente) e o processo terminar. Para suportar múltiplos clientes de verdade, seria necessário colocar o `accept()` dentro de um `while (true)` e tratar cada conexão em uma thread separada (ou um pool/`ExecutorService`) — assunto do roteiro de Threads.

---

## Parte B — UDP

**1. No passo 2 da tarefa, o que aconteceu quando você enviou uma mensagem com o servidor desligado? Compare com o que aconteceria em TCP e explique a diferença observada, relacionando com o conceito de "sem conexão".**

O `send`/`sendto` do cliente **não gera erro imediato** — o datagrama simplesmente é enviado e "perdido no ar", já que o UDP não verifica se existe alguém do outro lado antes de transmitir. Nos testes feitos aqui (Windows), o comportamento observado depois de o servidor Python encerrar foi um pouco diferente: como o SO destino responde com ICMP "porta inexistente" ao datagrama recebido sem processo escutando, o *próximo* `recvfrom()` de um servidor que ainda estivesse de pé em outra tentativa pôde retornar `ConnectionResetError` — mas o cliente, isoladamente, nunca soube que a mensagem não tinha destino: ele apenas ficou esperando por uma resposta que nunca chegaria (travando no `receive`/`recvfrom` até que o usuário interrompesse). Em TCP, por outro lado, se o servidor está fora do ar a tentativa de conexão falha de forma explícita e imediata (`Connection refused`), pois o TCP exige o handshake antes de trocar qualquer dado de aplicação. Essa é a essência do "sem conexão": o UDP não tem estado nem verificação prévia — ele apenas envia, e cabe à aplicação decidir se quer confirmar a entrega (por exemplo, com um timeout esperando resposta).

**2. Cite dois exemplos de aplicações reais que usam UDP e explique, para cada uma, por que a confiabilidade do TCP não é essencial (ou até atrapalharia).**

- **Chamadas de voz/vídeo (VoIP, videoconferência):** um pacote de áudio perdido ou atrasado é melhor descartado do que retransmitido — se o TCP retransmitisse o pacote antigo, ele chegaria atrasado e fora de contexto, causando engasgos ainda piores do que uma pequena perda de qualidade. Prioriza-se latência baixa sobre confiabilidade total.
- **DNS (consultas de resolução de nome):** a consulta é pequena e cabe em um único datagrama; se a resposta não chegar, a própria aplicação simplesmente reenvia a consulta depois de um timeout curto. O overhead de abrir e fechar uma conexão TCP completa para cada consulta tornaria a resolução de nomes visivelmente mais lenta, sem ganho real, já que o mecanismo de retry da aplicação já resolve o problema de perda ocasional.

**3. No código, o servidor UDP não mantém nenhum registro de "quem está conectado". Isso seria possível de implementar? O que mudaria na arquitetura da aplicação?**

Sim, seria possível — mas a responsabilidade cairia inteiramente para a camada de aplicação, já que o protocolo em si não oferece isso. Seria necessário o servidor manter, manualmente, uma estrutura (ex.: um `Set`/`Map` de `InetAddress:porta`) atualizada a cada datagrama recebido, tratando cada endereço de origem como um "cliente" registrado. Também seria preciso definir regras próprias de expiração (já que o UDP não tem `close()` nem `FIN` avisando que alguém saiu) — por exemplo, remover um cliente da lista se ele não enviar nada por N segundos. Isso é basicamente reimplementar, na aplicação, uma noção de "sessão" que o TCP já oferece nativamente através da conexão.

---

## Parte C — Multicast

**1. Qual é a diferença fundamental entre enviar a mesma mensagem para 3 clientes usando unicast repetido 3 vezes e enviar uma única vez via multicast? Pense em termos de tráfego de rede.**

No unicast repetido, o servidor cria e envia **3 cópias distintas** do mesmo pacote, uma para cada destinatário — o tráfego gerado na rede cresce proporcionalmente ao número de destinatários (e o servidor gasta 3x mais CPU/banda de saída). No multicast, o servidor envia **um único pacote** endereçado ao grupo (`230.0.0.1:4493`), e é a infraestrutura de rede (roteadores/switches cientes de IGMP) que se encarrega de replicar o pacote apenas nos trechos da rede onde existem membros inscritos no grupo. Ou seja, o custo de banda no lado do servidor não cresce com o número de ouvintes — a duplicação acontece o mais tarde possível, próxima aos destinatários.

**2. O que é o TTL (time-to-live) configurado no socket multicast e por que ele é importante para controlar o alcance dos pacotes na rede?**

TTL é um contador decrementado a cada roteador (hop) que o pacote atravessa; quando chega a zero, o pacote é descartado. No código Python (`IP_MULTICAST_TTL = 2`), isso limita o aviso a no máximo 2 saltos de roteador a partir do servidor. É importante porque, sem esse limite, um pacote multicast poderia se propagar indefinidamente por redes interconectadas — TTL baixo (ex.: 1) restringe o tráfego à sub-rede local, enquanto valores maiores permitem alcançar redes mais distantes; é uma forma simples de conter o "raio de alcance" do aviso e evitar que ele vaze para redes que não deveriam recebê-lo.

**3. Se um dos clientes ficar temporariamente offline e voltar depois, ele recebe os avisos que perdeu? Por quê? Relacione com a arquitetura de comunicação em grupo.**

Não. O multicast (assim como o UDP puro sobre o qual ele é construído) não armazena nem retransmite mensagens passadas — cada aviso é entregue apenas aos clientes que estão, naquele exato instante, inscritos no grupo (`joinGroup`/`IP_ADD_MEMBERSHIP`) e escutando ativamente na porta. Um cliente que volta a se inscrever depois de um aviso já ter sido enviado simplesmente não estava no grupo no momento da entrega, e não há nenhum buffer ou histórico no protocolo para "recuperar o atraso". Essa é uma diferença importante em relação a arquiteturas com estado (como um tópico de fila de mensagens com retenção): multicast é fire-and-forget e sem memória — se a aplicação precisar de garantia de entrega histórica, isso teria que ser implementado por fora (ex.: o cliente perguntar ao servidor por avisos recentes via um canal TCP separado).

---

## Parte D — WebSocket

**1. O WebSocket começa com uma requisição HTTP contendo o cabeçalho `Upgrade: websocket`. O que exatamente "muda" na conexão depois que esse handshake é concluído?**

Depois do handshake (requisição HTTP com `Upgrade: websocket` respondida com `101 Switching Protocols`), a **mesma conexão TCP já aberta** deixa de falar o protocolo HTTP request/response e passa a trocar **frames do protocolo WebSocket** diretamente sobre o socket, em ambas as direções, sem que nenhum dos dois lados precise iniciar uma nova requisição para enviar dados. Ou seja, a conexão continua sendo a mesma (mesmo socket TCP), mas o "idioma" falado sobre ela muda de HTTP para o protocolo binário leve de frames do WebSocket, permitindo comunicação full-duplex (servidor pode enviar sem que o cliente peça, e vice-versa) enquanto a conexão permanecer aberta.

**2. Compare o mural via WebSocket (Parte D) com o aviso via Multicast (Parte C). Ambos entregam uma mensagem a vários destinatários — qual a diferença na forma como cada um descobre e alcança os destinatários?**

No Multicast, o servidor não sabe (nem precisa saber) quem são os destinatários — ele só envia para um endereço de grupo, e a rede é quem decide onde replicar o pacote com base em quem se inscreveu via IGMP; o servidor não mantém nenhuma lista de conexões. No WebSocket, o servidor **conhece explicitamente cada cliente conectado** — no código, isso é a coleção `getConnections()` (Java) / `clientes_conectados` (Python) — e o "broadcast" é, na prática, um laço que envia a mensagem individualmente para cada conexão TCP aberta. Ou seja, o multicast delega a distribuição para a camada de rede (um único envio físico, replicado pela infraestrutura), enquanto o WebSocket distribui na camada de aplicação (N conexões TCP individuais, N envios lógicos feitos pelo próprio servidor).

**3. Por que o WebSocket é mais adequado do que TCP "cru" (como o da Parte A) para este cenário de mural em tempo real, mesmo os dois sendo, no fundo, conexões TCP contínuas?**

Tecnicamente os dois usam TCP por baixo, mas o WebSocket resolve dois problemas que o TCP cru deixaria por conta do desenvolvedor: (1) **delimitação de mensagens** — o TCP entrega um fluxo contínuo de bytes sem fronteiras entre mensagens, e o protocolo WebSocket já define frames com um cabeçalho que marca onde cada mensagem começa e termina, evitando ter que inventar um protocolo próprio de "onde termina uma mensagem" (como o roteiro fez manualmente com `readLine()`/quebras de linha na Parte A); e (2) **compatibilidade com a Web/HTTP** — como o WebSocket nasce de um handshake HTTP, ele atravessa naturalmente proxies, load balancers e firewalls corporativos configurados para tráfego HTTP/HTTPS na porta 80/443, e pode ser aberto diretamente do JavaScript de um navegador — algo que uma conexão TCP genérica não conseguiria sem trabalho extra. Para um "mural" que deve, no futuro, também ser acessado por um navegador, isso é essencial.

---

## Observações gerais de execução

- Todos os 8 programas (TCP, UDP, Multicast e WebSocket, em Java e Python) foram implementados, compilados e testados localmente com sucesso, com o `OFFSET = 47` aplicado a todas as portas.
- Parte A: implementado o comando extra `hora`, que faz o servidor responder com `LocalDateTime.now()` (Java) / `datetime.now()` (Python) em vez do eco padrão — testado em ambas as linguagens.
- Parte D (Java): compilado e executado com sucesso via Maven (`mvn compile exec:java`), confirmando que a dependência `Java-WebSocket` resolve corretamente.
