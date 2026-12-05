package com.poquer.iterator;

import java.util.Iterator;

public interface CircularIterator<T> extends Iterator<T> {

    T atual();

    int indiceAtual();
}
