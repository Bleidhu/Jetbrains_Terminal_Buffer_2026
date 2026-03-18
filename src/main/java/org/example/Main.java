package org.example;

public class Main {
    public static void main(String[] args) {
        TerminalBuffer term = new TerminalBuffer(10, 5, 40);
        System.out.println(term.render());
        term.insert("Hello");
        System.out.println(term.render());
    }
}