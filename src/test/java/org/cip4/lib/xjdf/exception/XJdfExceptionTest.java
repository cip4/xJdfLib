package org.cip4.lib.xjdf.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the exception hierarchy of the library.
 */
public class XJdfExceptionTest {

    @Test
    public void allLibraryExceptionsExtendXJdfException() {
        assertXJdfException(XJdfDocumentException.class);
        assertXJdfException(XJdfInitException.class);
        assertXJdfException(XJdfPackagerException.class);
        assertXJdfException(XJdfParseException.class);
        assertXJdfException(XJdfValidationException.class);
        assertXJdfException(XJmfMessageException.class);
    }

    private static void assertXJdfException(final Class<? extends Exception> exception) {
        assertTrue(XJdfException.class.isAssignableFrom(exception),
            exception.getName() + " must extend XJdfException.");
        assertTrue(RuntimeException.class.isAssignableFrom(exception),
            exception.getName() + " must be unchecked.");
    }
}
