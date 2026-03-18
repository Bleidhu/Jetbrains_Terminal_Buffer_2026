package org.example;

public class Main {
    public static void main(String[] args) {
        TerminalBuffer term = new TerminalBuffer(5, 2, 0);
        System.out.println(term.render());
        term.write("helloworld");
        System.out.println(term.render());
        System.out.println(term.getScreenContent());
    }
}