# Respostas — Roteiro de Laboratório: Transparências em Sistemas Distribuídos e gRPC

**Aluno:** Gustavo Pessoa Firmino Duarte
**Disciplina:** Laboratório de Desenvolvimento de Aplicações Móveis e Distribuídas
**OFFSET pessoal (2 últimos dígitos da matrícula):** 47

---

## Parte A — Transparências em Sistemas Distribuídos

### 4.1 Tarefa — revisão do laboratório anterior (TCP, UDP, Multicast, WebSocket)

**TCP:**
1. Sim — `host = "localhost"` e `porta = 5047` estão escritos diretamente em `ClienteTCP.java`/`cliente_tcp.py`. Isso **prejudica** a transparência de localização: o cliente só funciona porque "sabe", em tempo de compilação, exatamente onde o servidor está.
2. Sim — o cliente monta uma `String` (`saida.println(linha)`) e o servidor faz o parsing manual dela (`if (mensagem.equalsIgnoreCase("hora"))`, etc.). Isso é **ausência** de transparência de acesso: a aplicação precisa lidar explicitamente com o formato de bytes/texto trocado na rede.
3. O cliente pararia de funcionar (erro de conexão) até alguém editar o código-fonte e recompilar/reiniciar com o novo endereço. Nenhuma das quatro soluções sobreviveria sem alteração de código.

**UDP:** mesmas respostas do TCP — endereço fixo no cliente (`HOST = "localhost"`, porta 5048), mensagens são texto puro montado e interpretado manualmente, e uma mudança de máquina do servidor exige editar o cliente.

**Multicast:** o endereço de **destino** (`230.0.0.1:4493`) está fixo no código, mas aqui a transparência de localização é parcialmente melhor: o cliente nunca precisa saber o IP real do servidor que está enviando os avisos, apenas o endereço do grupo — o servidor poderia trocar de máquina livremente sem que o cliente mudasse uma linha, desde que continuasse enviando para o mesmo grupo/porta. Ainda assim, o parsing da mensagem continua manual (ausência de transparência de acesso).

**WebSocket:** o endereço do servidor (`ws://localhost:8935`) está fixo no cliente, do mesmo jeito que no TCP — mesma resposta 1 e 3. Quanto ao acesso (pergunta 2): a mensagem em si ainda é uma `String` livre (`websocket.send(mensagem)`), sem um contrato de formato — só a entrega é mais estruturada (frames), não o conteúdo. Continua sendo ausência de transparência de acesso no nível de dados da aplicação.

### 4.3 Perguntas — Parte A

**1. Dentre os 8 tipos de transparência, qual é a mais visível para o programador que está usando um serviço remoto (e não construindo a infraestrutura)?**

A **transparência de acesso** é a mais visível no dia a dia de quem consome um serviço remoto: é ela que determina se, ao escrever o código cliente, a pessoa "sente" que está chamando algo remoto (montando strings, abrindo sockets, fazendo parsing) ou se parece uma chamada de função comum (como `stub.consultarHorario(pergunta)` no gRPC). É a diferença mais imediata e concreta que o programador percebe entre uma API bem desenhada e uma "na mão".

**2. Transparência total é sempre desejável? Dê um exemplo de situação em que esconder completamente que uma operação é remota atrapalharia mais do que ajudaria.**

Não. Um exemplo clássico é o de **tratamento de falhas e desempenho**: se uma chamada remota fosse completamente indistinguível de uma chamada de método local, o programador poderia esquecer de tratar timeouts, quedas de rede ou latência alta — algo que uma chamada local (na mesma memória, praticamente instantânea) nunca precisa considerar. Um método local não falha por "a rede caiu"; um método remoto sim. Se essa diferença for escondida demais, o desenvolvedor acaba escrevendo código frágil, sem retries nem tratamento de exceção específico para RPC, porque a API "parece" tão confiável quanto uma chamada local — até que, em produção, uma falha de rede derruba a aplicação inteira por falta desse tratamento.

**3. (Depois de C e D) Comparando o cliente TCP com o cliente gRPC: qual exige "pensar em rede" e qual permite "pensar no problema"? A que transparência isso se relaciona?**

O `ClienteTCP` exige "pensar em rede" o tempo todo: abrir `Socket`, criar `BufferedReader`/`PrintWriter`, montar a mensagem como texto (`saida.println(linha)`), e interpretar manualmente a resposta (`entrada.readLine()`). Já o `ClienteCentral` (gRPC) permite "pensar no problema": `stub.consultarHorario(pergunta)` e `stub.acompanharAvisos(inscricao)` são chamadas que devolvem objetos Java/Python tipados (`RespostaHorario`, `Iterator<Aviso>`), sem que o programador precise abrir socket, serializar bytes ou fazer parsing — tudo isso foi gerado a partir do `.proto`. Isso se relaciona diretamente com a **transparência de acesso**: o gRPC consegue esconder quase completamente a diferença entre chamar algo local e algo remoto, enquanto o TCP cru deixa toda essa diferença exposta ao programador.

---

## Parte B — Protocol Buffers e o contrato do serviço

**1. Qual a vantagem de ter um contrato explícito e gerado automaticamente (`.proto`) em vez de combinado apenas "de boca"?**

O contrato escrito elimina ambiguidade: no roteiro anterior, se o cliente e o servidor divergissem sobre o formato de uma mensagem (por exemplo, um esperar `"hora"` em minúsculas e o outro em maiúsculas), o erro só apareceria em tempo de execução, silenciosamente, sem nenhum aviso do compilador. Com o `.proto`, o formato das mensagens (`PerguntaHorario`, `RespostaHorario`, etc.) é único, versionável em Git, e o código gerado é **tipado** — um erro de nome de campo vira erro de compilação, não um bug descoberto em produção. Além disso, a serialização/desserialização (que fizemos manualmente com `getBytes()`/`decode("utf-8")` no roteiro anterior) passa a ser gerada e testada pela própria ferramenta, reduzindo a superfície de erro humano.

**2. O mesmo `.proto` gerou código para Java e Python. O que isso sugere sobre equipes que usam linguagens diferentes em um sistema distribuído real?**

Sugere que o `.proto` funciona como uma **linguagem neutra**, um ponto único de verdade sobre o contrato do serviço, independente da linguagem de implementação de cada lado. Em um sistema real, uma equipe pode escrever o serviço em Java e outra equipe pode consumi-lo em Python (ou Go, C++, etc.) sem que nenhuma delas precise conhecer detalhes de implementação da outra — basta que ambas gerem código a partir do mesmo `.proto`. Isso é o que viabiliza arquiteturas de microsserviços poliglotas, onde cada equipe escolhe a linguagem mais adequada para seu serviço sem quebrar a interoperabilidade.

**3. Você consegue identificar, nos arquivos gerados, onde ficam definidas as operações `ConsultarHorario` e `AcompanharAvisos`?**

Sim. Em Java, a classe gerada `CentralAtendimentoGrpc` contém a classe interna abstrata `CentralAtendimentoImplBase`, que declara os métodos `consultarHorario(...)` e `acompanharAvisos(...)` a serem sobrescritos pelo servidor (usados em `ServidorCentral.CentralAtendimentoImpl`), além da interface `CentralAtendimentoBlockingStub`, usada pelo cliente para chamar `stub.consultarHorario(...)` e `stub.acompanharAvisos(...)`. Em Python, o arquivo `central_pb2_grpc.py` gera a classe `CentralAtendimentoServicer` (com os métodos `ConsultarHorario` e `AcompanharAvisos` a serem sobrescritos no servidor) e a classe `CentralAtendimentoStub` (usada pelo cliente).

---

## Parte C — RPC unário: ConsultarHorario

**1. O que acontece "por baixo dos panos" entre `stub.consultarHorario(pergunta)` e o `return` no servidor?**

Em alto nível: (1) o objeto `PerguntaHorario` é **serializado** para o formato binário do Protocol Buffers pelo stub do cliente; (2) essa mensagem serializada é enviada como corpo de uma requisição **HTTP/2** através da conexão já estabelecida com o servidor (o `ManagedChannel`); (3) do lado do servidor, o runtime do gRPC recebe os bytes, identifica pelo caminho da requisição HTTP/2 que se trata de uma chamada a `ConsultarHorario`, **desserializa** os bytes de volta em um objeto `PerguntaHorario` e invoca o método `consultarHorario(...)` implementado em `CentralAtendimentoImpl`; o caminho de volta (serializar `RespostaHorario`, enviar pela mesma conexão HTTP/2, desserializar no cliente) repete o processo na direção oposta.

**2. Onde estava, no TCP, o equivalente a "montar a mensagem" e "interpretar a resposta"? Quem faz esse trabalho agora, no gRPC?**

No `ClienteTCP`, isso estava explícito no próprio código da aplicação: `saida.println(linha)` (montar/enviar) e `entrada.readLine()` (interpretar a resposta) — o programador escreveu manualmente a lógica de montagem e leitura de texto. No gRPC, esse trabalho passa inteiramente para o código **gerado** a partir do `.proto` (as classes `PerguntaHorario`, `RespostaHorario` e o stub `CentralAtendimentoBlockingStub`) e para o runtime da biblioteca gRPC — o programador da aplicação nunca escreve uma linha de serialização ou parsing; apenas monta um objeto tipado e chama um método.

**3. O que aconteceria se você chamasse `stub.consultarHorario(pergunta)` com o servidor desligado? (testado)**

Testado com o cliente Python contra um servidor desligado: a chamada lança uma exceção explícita, `grpc._channel._InactiveRpcError`, com `status = StatusCode.UNAVAILABLE` e a mensagem `"failed to connect to all addresses; ... Connection refused"`. Diferente do UDP do roteiro anterior (que falha silenciosamente, sem avisar o cliente), o gRPC detecta a falha de conexão e propaga um **erro estruturado e tipado** para a aplicação — o equivalente em Java seria capturar uma `io.grpc.StatusRuntimeException` com o mesmo código `UNAVAILABLE`. Isso é uma consequência direta do gRPC ser construído sobre um protocolo orientado a conexão (HTTP/2 sobre TCP) e ter uma camada de tratamento de erros padronizada.

---

## Parte D — RPC com streaming de servidor: AcompanharAvisos

**1. No Multicast, um único envio alcançava vários clientes; no streaming gRPC, é uma conversa por cliente. Para vários clientes gRPC receberem os mesmos avisos ao mesmo tempo, o que mudaria no servidor?**

Seria necessário o servidor manter uma **lista de observadores/streams ativos** (análogo ao `getConnections()` do WebSocket do roteiro anterior) — por exemplo, um `Set` ou `List` de `StreamObserver<Aviso>` (Java) ou dos `context` de cada chamada (Python), populado a cada nova chamada a `AcompanharAvisos`. Em vez de cada chamada gerar seus próprios 5 avisos de forma isolada (como está agora), o servidor passaria a ter, por exemplo, uma tarefa em segundo plano gerando os avisos uma única vez e transmitindo (`onNext`/`yield`) para todos os observadores registrados simultaneamente — replicando, na camada de aplicação, o que o Multicast já resolve na camada de rede.

**2. Compare `StreamObserver`/`onNext()` (Java) com a função geradora usando `yield` (Python). Qual abordagem é mais natural?**

A versão em Python (`yield`) pareceu mais natural: o código do método `AcompanharAvisos` é lido quase como uma função comum que "vai devolvendo" valores um a um, com o controle de fluxo (`for`, `time.sleep`) exatamente como em qualquer geração de sequência em Python — não é preciso pensar em callbacks nem em quando chamar `onCompleted()` manualmente (o `return` implícito no fim da função já encerra o stream). Já em Java, o padrão `StreamObserver` exige lembrar explicitamente de chamar `observador.onNext(...)` a cada item e `observador.onCompleted()`/`observador.onError(...)` ao final — é um estilo mais próximo de callback/listener, que expõe mais detalhes do ciclo de vida do stream ao programador.

**3. O que aconteceria se o cliente fechasse a conexão no meio do envio dos 5 avisos? (testado/pesquisado)**

Em Java, o servidor recebe uma notificação de cancelamento: a chamada aos métodos do `StreamObserver` (`onNext`) para de ter efeito e, dependendo da implementação, pode lançar `io.grpc.StatusRuntimeException` com `status = CANCELLED` caso o código tente continuar escrevendo no stream — o runtime do gRPC detecta que o cliente não está mais conectado (via o mecanismo de keep-alive/RST do HTTP/2) e marca o `Context` da chamada como cancelado, permitindo checar `Context.current().isCancelled()` para parar de gerar mais avisos. Em Python, o gerador simplesmente para de ser consumido: se o servidor tentar `yield` outro valor depois que o cliente desconectou, o gRPC captura a falha de escrita e interrompe a execução do gerador com uma exceção interna, sem que os avisos restantes sejam efetivamente entregues em lugar nenhum. Em ambos os casos, diferente do Multicast (onde o servidor nem sabe quem está ouvindo), o gRPC tem uma noção de conexão viva por cliente e consegue, em tese, detectar e reagir ao cancelamento — mas o código deste laboratório não implementa esse tratamento explicitamente (não verifica cancelamento a cada iteração), então na prática ele apenas continua tentando enviar até a exceção de escrita interromper o laço.

---

## Observações gerais de execução

- `mvn compile` (Java) gerou os stubs corretamente a partir de `central.proto`, baixando `protoc` e o plugin `protoc-gen-grpc-java` automaticamente — sem problemas de proxy/firewall.
- `python -m grpc_tools.protoc` (Python) gerou `central_pb2.py` e `central_pb2_grpc.py` sem erros.
- As 4 combinações (unário/streaming × Java/Python) foram executadas de ponta a ponta com sucesso, com `OFFSET = 47` aplicado (portas 50098 para Java e 50108 para Python).
- O teste do item 6.6.3 (servidor desligado) foi reproduzido de fato, e o traceback real do `grpc._channel._InactiveRpcError` está citado acima.
