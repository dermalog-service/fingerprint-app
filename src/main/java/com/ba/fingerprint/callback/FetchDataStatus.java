package com.ba.fingerprint.callback;

public interface FetchDataStatus<T> {
    void loading(T data);

    void success(T data);

    void error(String msg, T data);

    default void invalid(String msg, T data) {
        System.out.println("not implemented");
    }
}
