/*
 * Aluno: Gustavo Pessoa Firmino Duarte
 * Disciplina: Laboratorio de Desenvolvimento de Aplicacoes Moveis e Distribuidas
 * Roteiro de Laboratorio: Threads em Java - Parte B (implements Runnable)
 */
package parteB;

public class AtendimentoRunnable implements Runnable {

    int idCliente;

    public AtendimentoRunnable(int idCliente) {
        this.idCliente = idCliente;
    }

    @Override
    public void run() {
        System.out.println(Thread.currentThread().getName() + " atendendo cliente " + idCliente);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println(Thread.currentThread().getName() + " finalizou o atendimento do cliente " + idCliente);
    }

    public static void main(String[] args) throws InterruptedException {
        long inicio = System.currentTimeMillis();

        int totalClientes = 5;
        Thread[] threads = new Thread[totalClientes];

        for (int i = 0; i < totalClientes; i++) {
            Runnable tarefa = new AtendimentoRunnable(i);
            threads[i] = new Thread(tarefa, "Atendente-" + i);
            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }

        long fim = System.currentTimeMillis();
        System.out.println("Tempo total: " + (fim - inicio) + " ms");
    }
}
