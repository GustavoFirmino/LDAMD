/*
 * Aluno: Gustavo Pessoa Firmino Duarte
 * Disciplina: Laboratorio de Desenvolvimento de Aplicacoes Moveis e Distribuidas
 * Roteiro de Laboratorio: Threads em Java - Parte C (limite do SO)
 *
 * Cria um numero elevado de threads nativas para observar, na pratica, o custo
 * de memoria/kernel desse modelo. Se o total informado for grande demais para a
 * maquina em uso, o programa pode lancar OutOfMemoryError: unable to create new
 * native thread - o que e o proprio resultado esperado deste experimento.
 */
package parteC;

public class MuitasThreads {

    public static void main(String[] args) throws InterruptedException {
        int total = (args.length > 0) ? Integer.parseInt(args[0]) : 10_000;

        System.out.println("Criando " + total + " threads de SO...");
        long inicio = System.currentTimeMillis();

        Thread[] threads = new Thread[total];

        try {
            for (int i = 0; i < total; i++) {
                threads[i] = new Thread(() -> {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                threads[i].start();
            }
        } catch (OutOfMemoryError e) {
            System.out.println("OutOfMemoryError: unable to create new native thread");
            System.out.println("Limite do SO atingido durante a criacao das threads.");
            return;
        }

        for (Thread t : threads) {
            if (t != null) {
                t.join();
            }
        }

        long fim = System.currentTimeMillis();
        System.out.println(total + " threads finalizadas em " + (fim - inicio) + " ms");
    }
}
