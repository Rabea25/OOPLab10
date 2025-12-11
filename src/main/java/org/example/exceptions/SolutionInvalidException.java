package org.example.exceptions;

public class SolutionInvalidException extends Exception {

    public SolutionInvalidException(String verification) {
        super(verification);
    }
}
