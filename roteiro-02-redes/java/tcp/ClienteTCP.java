/*
 * Aluno: Gustavo Pessoa Firmino Duarte
 * Disciplina: Laboratorio de Desenvolvimento de Aplicacoes Moveis e Distribuidas
 * Roteiro de Laboratorio: Revisao de Redes de Computadores - Parte A (TCP)
 * OFFSET pessoal (2 ultimos digitos da matricula): 47
 */
import java.io.*;
import java.net.*;

public class ClienteTCP {
    static final int OFFSET = 47;

    public static void main(String[] args) throws IOException {
        String host = "localhost";
        int porta = 5000 + OFFSET;

        try (Socket socket = new Socket(host, porta);
             PrintWriter saida = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("[TCP] Conectado ao servidor. Digite 'sair' para encerrar.");
            String linha;
            while (true) {
                System.out.print("> ");
                linha = teclado.readLine();
                saida.println(linha);
                System.out.println(entrada.readLine());
                if (linha.equalsIgnoreCase("sair")) break;
            }
        }
    }
}
