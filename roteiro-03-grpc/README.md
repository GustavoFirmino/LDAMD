# Roteiro de Laboratório — Transparências em Sistemas Distribuídos e gRPC

**Aluno:** Gustavo Pessoa Firmino Duarte
**Disciplina:** Laboratório de Desenvolvimento de Aplicações Móveis e Distribuídas
**OFFSET pessoal (2 últimos dígitos da matrícula):** 47

Central de Atendimento da Turma via gRPC: mesmo cenário do roteiro anterior (Revisão de Redes), agora com contrato formal via Protocol Buffers e código gerado automaticamente.

## Estrutura

```
roteiro-03-grpc/
├── proto/central.proto
├── java/grpc-central/           (Maven: pom.xml + src/main/java + src/main/proto)
├── python/grpc_central/
├── evidencias/{transparencia,unario,streaming}
├── RESPOSTAS.md
└── README.md
```

## Portas usadas (porta-base + OFFSET 47)

| Servidor | Porta-base | Porta usada |
|---|---|---|
| gRPC — Java | 50051 | 50098 |
| gRPC — Python | 50061 | 50108 |

## Como executar

### Java

```powershell
cd java/grpc-central
mvn compile
mvn compile exec:java -Dexec.mainClass=br.pucminas.labdamd.central.ServidorCentral      # terminal 1
mvn compile exec:java -Dexec.mainClass=br.pucminas.labdamd.central.ClienteCentral       # terminal 2
```

### Python

```powershell
cd python/grpc_central
pip install grpcio grpcio-tools
python -m grpc_tools.protoc -I ../../proto --python_out=. --grpc_python_out=. ../../proto/central.proto
python servidor_central.py     # terminal 1
python cliente_central.py      # terminal 2
```

O cliente pede o nome do aluno, faz a chamada unária `ConsultarHorario` e, em seguida, a chamada com streaming `AcompanharAvisos` (recebe 5 avisos, um a cada 2 segundos).

## Testes realizados

Compilação/geração de stubs e execução ponta a ponta (unário + streaming, Java e Python) foram verificadas com sucesso antes da entrega, incluindo o teste do comportamento com o servidor desligado. Detalhes em [RESPOSTAS.md](RESPOSTAS.md).

> **Sobre a pasta `evidencias/`:** os prints de tela exigidos pelo roteiro (com `Get-Date` visível para comprovar autoria/data da execução) precisam ser capturados ao vivo — veja o `README.md` de cada subpasta em `evidencias/`.
