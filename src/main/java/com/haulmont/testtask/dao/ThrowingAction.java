package com.haulmont.testtask.dao;

/** A block of work that may fail with any checked exception. */
@FunctionalInterface
public interface ThrowingAction {
    void run() throws Exception;
}
