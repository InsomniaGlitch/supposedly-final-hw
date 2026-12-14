package ru.urfu.proj.service;

import java.io.OutputStream;
import java.io.PrintStream;

public class CustomPrint extends PrintStream {
    public CustomPrint(OutputStream out) { super(out); }

    @Override
    public void print(String s) {
        super.print("\n" + s + "\n");
    }
}