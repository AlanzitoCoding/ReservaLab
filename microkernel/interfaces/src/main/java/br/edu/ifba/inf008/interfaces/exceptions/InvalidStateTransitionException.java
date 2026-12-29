/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces.exceptions;

public class InvalidStateTransitionException extends DomainException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
