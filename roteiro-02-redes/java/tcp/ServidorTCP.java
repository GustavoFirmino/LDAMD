/*
 * Aluno: Gustavo Pessoa Firmino Duarte
 * Disciplina: Laboratorio de Desenvolvimento de Aplicacoes Moveis e Distribuidas
 * Roteiro de Laboratorio: Revisao de Redes de Computadores - Parte A (TCP)
 * OFFSET pessoal (2 ultimos digitos da matricula): 47
 */
import java.io.*;
import java.net.*;
import java.time.LocalDateTime;

public class ServidorTCP {
    static final int OFFSET = 47;

    public static void main(String[] args) throws IOException {
        int porta = 5000 + OFFSET;
        try (ServerSocket servidor = new ServerSocket(porta)) {
            System.out.println("[TCP] Servidor aguardando conexões na porta " + porta + "...");
            try (Socket cliente = servidor.accept();
                 BufferedReader entrada = new BufferedReader(
                         new InputStreamReader(cliente.getInputStream()));
                 PrintWriter saida = new PrintWriter(cliente.getOutputStream(), true)) {

                System.out.println("[TCP] Cliente conectado: " + cliente.getRemoteSocketAddress());
                String mensagem;
                while ((mensagem = entrada.readLine()) != null) {
                    System.out.println("[TCP] Recebido: " + mensagem);
                    if (mensagem.equalsIgnoreCase("sair")) {
                        saida.println("Encerrando conexão. Até mais!");
                        break;
                    }
                    if (mensagem.equalsIgnoreCase("hora")) {
                        saida.println("Monitor responde: agora são " + LocalDateTime.now());
                        continue;
                    }
                    saida.println("Monitor responde: recebi sua mensagem -> \"" + mensagem + "\"");
                }
            }
        }
        System.out.println("[TCP] Servidor encerrado.");
    }
}
