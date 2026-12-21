/**
 * Exceptions thrown by xJdfLib.
 *
 * <p>
 * All library exceptions are unchecked and extend {@link org.cip4.lib.xjdf.exception.XJdfException}, so a single
 * catch block is enough to handle every error raised by xJdfLib. The message is human readable; exceptions that
 * wrap an underlying failure (for example a JAXB or XML exception) expose it through
 * {@link java.lang.Throwable#getCause()}.
 * </p>
 *
 * <ul>
 *     <li>{@link org.cip4.lib.xjdf.exception.XJdfParseException} - XML cannot be read or written.</li>
 *     <li>{@link org.cip4.lib.xjdf.exception.XJdfValidationException} - a document violates the schema or a rule.</li>
 *     <li>{@link org.cip4.lib.xjdf.exception.XJdfDocumentException} - an operation on an XJDF document is invalid.</li>
 *     <li>{@link org.cip4.lib.xjdf.exception.XJmfMessageException} - an operation on an XJMF message is invalid.</li>
 *     <li>{@link org.cip4.lib.xjdf.exception.XJdfInitException} - JAXB initialization failed.</li>
 *     <li>{@link org.cip4.lib.xjdf.exception.XJdfPackagerException} - packaging or unpackaging failed.</li>
 * </ul>
 */
package org.cip4.lib.xjdf.exception;
