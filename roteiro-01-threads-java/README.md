# Roteiro de Laboratório 1 — Threads em Java

Aluno: Gustavo Pessoa Firmino Duarte
Disciplina: Laboratório de Desenvolvimento de Aplicações Móveis e Distribuídas

## Estrutura

- `src/parteA` — `extends Thread`
- `src/parteB` — `implements Runnable`
- `src/parteC` — muitas threads de SO (limite do sistema)
- `src/parteD` — `ExecutorService` (pool fixo e cached)
- `src/parteE` — Virtual Threads (Java 21+)
- `Relatorio_Roteiro1_Threads.pdf` — relatório com respostas às perguntas e exercícios

## Como compilar e executar (requer JDK 21+)

```bash
javac -d bin src/parteA/*.java src/parteB/*.java src/parteC/*.java src/parteD/*.java src/parteE/*.java

java -cp bin parteA.AtendimentoThread
java -cp bin parteB.AtendimentoRunnable
java -cp bin parteC.MuitasThreads 10000
java -cp bin parteD.PoolThreads
java -cp bin parteD.PoolThreadsCached
java -cp bin parteE.VirtualThreadsDemo 100000
```
