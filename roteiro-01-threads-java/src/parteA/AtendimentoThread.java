/*
 * Aluno: Gustavo Pessoa Firmino Duarte
 * Disciplina: Laboratorio de Desenvolvimento de Aplicacoes Moveis e Distribuidas
 * Roteiro de Laboratorio: Threads em Java - Parte A (extends Thread)
 */
package parteA;

public class AtendimentoThread extends Thread {

    int idCliente;

    public AtendimentoThread(int idCliente) {
        this.idCliente = idCliente;
    }

    @Override
    public void run() {
        System.out.println(getName() + " atendendo cliente " + idCliente);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println(getName() + " finalizou o atendimento do cliente " + idCliente);
    }

    public static void main(String[] args) throws InterruptedException {
        long inicio = System.currentTimeMillis();

        int totalClientes = 5;
        AtendimentoThread[] atendimentos = new AtendimentoThread[totalClientes];

        for (int i = 0; i < totalClientes; i++) {
            atendimentos[i] = new AtendimentoThread(i);
            atendimentos[i].setName("Atendente-" + i);
            atendimentos[i].start(); // nunca chamar run() diretamente
        }

        for (AtendimentoThread t : atendimentos) {
            t.join();
        }

        long fim = System.currentTimeMillis();
        System.out.println("Tempo total: " + (fim - inicio) + " ms");
    }
}
