package com.osiris;

import java.util.ArrayList;

public class ListUtils {
    public static <T> java.util.List<T> of(T... array){
        java.util.List<T> l = new ArrayList<T>();
        for (T t : array) {
            l.add(t);
        }
        return l;
    }
}
