package org.cip4.lib.xjdf.exception;

/**
 * Base class of all xJdfLib exceptions.
 *
 * <p>
 * All exceptions thrown by xJdfLib are unchecked and extend this class, so a single catch block is enough to
 * handle every library error. The subclasses describe the failing area: reading and writing XML, validation,
 * document and message operations, packaging and initialization.
 * </p>
 */
public class XJdfException extends RuntimeException {

    /**
     * Creates an exception with a detail message.
     *
     * @param message The detail message.
     */
    public XJdfException(final String message) {
        super(message);
    }

    /**
     * Creates an exception with a detail message and the underlying failure.
     *
     * @param message The detail message.
     * @param cause The cause.
     */
    public XJdfException(final String message, final Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates an exception from the underlying failure.
     *
     * @param cause The cause.
     */
    public XJdfException(final Throwable cause) {
        super(cause);
    }
}
