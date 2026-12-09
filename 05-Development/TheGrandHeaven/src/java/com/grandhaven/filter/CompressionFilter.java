package com.grandhaven.filter;

import com.grandhaven.util.StaticResources;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.Set;
import java.util.zip.GZIPOutputStream;

/**
 * Compresses text responses (HTML, CSS, JS, JSON, SVG) with gzip.
 *
 * <p>Layer: Filter
 * <p>Module: 1 (cross-cutting)
 * <p>UC: Không có
 * <p>BR: Không có
 *
 * <p>Tomcat does not compress by default, so a 300 KB admin page or the 2 MB stylesheet travelled uncompressed.
 * Binary content (images, PDF, XLSX) is never touched because only text content types are compressed.
 * Declared first in {@code web.xml} so it wraps every other filter and servlet.
 *
 * @author TheGrandHaven Team
 */
public class CompressionFilter implements Filter {

    /** Tomcat request attribute: when FALSE the default servlet streams the file instead of using sendfile. */
    private static final String SENDFILE_ATTRIBUTE = "org.apache.tomcat.sendfile.support";

    /** Static text files; for these sendfile would bypass the wrapper and the file would go out uncompressed. */
    private static final Set<String> TEXT_FILE_EXTENSIONS = Set.of("css", "js", "map", "svg", "json", "txt", "xml", "html");

    /** Responses smaller than this are not worth the CPU. Only used when the length is known up front. */
    private static final int MIN_COMPRESSIBLE_LENGTH = 512;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        if (!acceptsGzip(request)) {
            chain.doFilter(req, res);
            return;
        }
        if (TEXT_FILE_EXTENSIONS.contains(StaticResources.extensionOf(request.getServletPath()))) {
            request.setAttribute(SENDFILE_ATTRIBUTE, Boolean.FALSE);
        }
        GzipResponse wrapper = new GzipResponse(response);
        try {
            chain.doFilter(req, wrapper);
        } finally {
            wrapper.finish();
        }
    }

    private static boolean acceptsGzip(HttpServletRequest request) {
        if (request.getHeader("Range") != null || "HEAD".equals(request.getMethod())) {
            return false;
        }
        String accept = request.getHeader("Accept-Encoding");
        return accept != null && accept.toLowerCase().contains("gzip");
    }

    static boolean isCompressible(String contentType) {
        if (contentType == null) {
            return false;
        }
        String type = contentType.toLowerCase();
        return type.startsWith("text/") || type.startsWith("application/json")
                || type.startsWith("application/javascript") || type.startsWith("application/xml")
                || type.startsWith("image/svg+xml");
    }

    /**
     * Defers the gzip decision until the first byte is written. Tomcat's default servlet asks for the output stream
     * <em>before</em> it sets the content type and length of a static file, so deciding in {@code getOutputStream()}
     * would see neither.
     */
    private static final class GzipResponse extends HttpServletResponseWrapper {

        private final HttpServletResponse target;
        private final ServletOutputStream lazyStream = new LazyStream();
        private ServletOutputStream active;
        private PrintWriter writer;
        private GzipServletOutputStream gzipStream;
        private long declaredLength = -1;

        GzipResponse(HttpServletResponse target) {
            super(target);
            this.target = target;
        }

        @Override
        public void setContentLength(int length) {
            declaredLength = length;
        }

        @Override
        public void setContentLengthLong(long length) {
            declaredLength = length;
        }

        @Override
        public void setHeader(String name, String value) {
            if ("Content-Length".equalsIgnoreCase(name)) {
                declaredLength = parseLength(value);
                return;
            }
            super.setHeader(name, value);
        }

        @Override
        public void addHeader(String name, String value) {
            if ("Content-Length".equalsIgnoreCase(name)) {
                declaredLength = parseLength(value);
                return;
            }
            super.addHeader(name, value);
        }

        @Override
        public ServletOutputStream getOutputStream() {
            if (writer != null) {
                throw new IllegalStateException("getWriter() has already been called");
            }
            return lazyStream;
        }

        @Override
        public PrintWriter getWriter() throws IOException {
            if (writer == null) {
                writer = new PrintWriter(new OutputStreamWriter(lazyStream, getCharacterEncoding()));
            }
            return writer;
        }

        @Override
        public void flushBuffer() throws IOException {
            if (writer != null) {
                writer.flush();
            } else if (active != null) {
                active.flush();
            } else {
                target.flushBuffer();
            }
        }

        @Override
        public void reset() {
            super.reset();
            declaredLength = -1;
        }

        /** Flushes the gzip trailer; called once after the chain has finished. */
        void finish() throws IOException {
            if (writer != null) {
                writer.flush();
            }
            if (gzipStream != null) {
                gzipStream.close();
            }
        }

        private ServletOutputStream active() throws IOException {
            if (active == null) {
                ServletOutputStream raw = target.getOutputStream();
                if (shouldCompress()) {
                    target.setHeader("Content-Encoding", "gzip");
                    target.addHeader("Vary", "Accept-Encoding");
                    gzipStream = new GzipServletOutputStream(raw);
                    active = gzipStream;
                } else {
                    if (declaredLength >= 0) {
                        target.setContentLengthLong(declaredLength);
                    }
                    active = raw;
                }
            }
            return active;
        }

        private boolean shouldCompress() {
            return isCompressible(getContentType())
                    && !target.containsHeader("Content-Encoding")
                    && (declaredLength < 0 || declaredLength >= MIN_COMPRESSIBLE_LENGTH)
                    && target.getStatus() != HttpServletResponse.SC_NOT_MODIFIED
                    && target.getStatus() != HttpServletResponse.SC_NO_CONTENT;
        }

        private static long parseLength(String value) {
            try {
                return Long.parseLong(value.trim());
            } catch (RuntimeException e) {
                return -1;
            }
        }

        /** Hands every call to the real stream, choosing gzip or pass-through on first use. */
        private final class LazyStream extends ServletOutputStream {

            @Override
            public void write(int b) throws IOException {
                active().write(b);
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                active().write(b, off, len);
            }

            @Override
            public void flush() throws IOException {
                active().flush();
            }

            @Override
            public void close() throws IOException {
                active().close();
            }

            @Override
            public boolean isReady() {
                return true; // blocking writes only
            }

            @Override
            public void setWriteListener(WriteListener listener) {
                throw new UnsupportedOperationException("async writes are not supported by CompressionFilter");
            }
        }
    }

    /** {@link GZIPOutputStream} with sync flush so {@code flushBuffer()} really sends data to the browser. */
    private static final class GzipServletOutputStream extends ServletOutputStream {

        private final ServletOutputStream delegate;
        private final GZIPOutputStream gzip;

        GzipServletOutputStream(ServletOutputStream delegate) throws IOException {
            this.delegate = delegate;
            this.gzip = new GZIPOutputStream(delegate, 8192, true);
        }

        @Override
        public void write(int b) throws IOException {
            gzip.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            gzip.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            gzip.flush();
        }

        @Override
        public void close() throws IOException {
            gzip.close();
        }

        @Override
        public boolean isReady() {
            return delegate.isReady();
        }

        @Override
        public void setWriteListener(WriteListener listener) {
            delegate.setWriteListener(listener);
        }
    }
}
