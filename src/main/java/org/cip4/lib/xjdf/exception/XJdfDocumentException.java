package org.cip4.lib.xjdf.exception;

/**
 * Thrown when an operation on an XJDF document is invalid, for example adding a resource of the wrong type.
 */
public class XJdfDocumentException extends XJdfException {

    /**
     * Constructor.
     *
     * @param message Exception message.
     */
    public XJdfDocumentException(final String message) {
        super(message);
    }

    /**
     * Constructor.
     *
     * @param message Exception message.
     * @param cause the cause.
     */
    public XJdfDocumentException(final String message, final Throwable cause) {
        super(message, cause);
    }

}
