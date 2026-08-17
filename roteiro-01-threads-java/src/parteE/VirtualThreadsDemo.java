/*
 * Aluno: Gustavo Pessoa Firmino Duarte
 * Disciplina: Laboratorio de Desenvolvimento de Aplicacoes Moveis e Distribuidas
 * Roteiro de Laboratorio: Threads em Java - Parte E (Virtual Threads, Java 21+)
 */
package parteE;

import java.util.concurrent.Executors;

public class VirtualThreadsDemo {

    public static void main(String[] args) throws InterruptedException {
        int total = (args.length > 0) ? Integer.parseInt(args[0]) : 100_000;

        long inicio = System.currentTimeMillis();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < total; i++) {
                int idCliente = i;
                executor.submit(() -> {
                    // Exercicio: confirmar que a thread atual e uma Virtual Thread
                    if (idCliente == 0) {
                        System.out.println(Thread.currentThread());
                        System.out.println("E Virtual Thread? " + Thread.currentThread().isVirtual());
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        } // o try-with-resources aguarda todas as tarefas terminarem

        long fim = System.currentTimeMillis();
        System.out.println(total + " atendimentos concluidos em " + (fim - inicio) + " ms, sem OutOfMemoryError");
    }
}
