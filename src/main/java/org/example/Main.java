package org.example;

public class Main {
    public static void main(String[] args) {
        TerminalBuffer term = new TerminalBuffer(10, 20, 40);
        System.out.println(term.render());
    }
}