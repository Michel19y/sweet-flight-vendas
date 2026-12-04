package br.com.sweetflight;

import java.util.Scanner;

/**
 * Classe de entrada do programa.
 */
public class Main {

    public static void main(String[] args) {
        SistemaVendas sistema = new SistemaVendas();
        Scanner entrada = new Scanner(System.in);
        new Menu(sistema, entrada).executar();
    }
}
