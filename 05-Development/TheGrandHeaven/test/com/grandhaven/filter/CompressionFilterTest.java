package com.grandhaven.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * gzip behaviour of {@link CompressionFilter}.
 * Layer: Filter test. Module: 1 (cross-cutting). UC: Không có. BR: Không có.
 * @author TheGrandHaven Team
 */
class CompressionFilterTest {

    private static final String PAGE = "<html><body>" + "Xin chào The Grand Haven. ".repeat(200) + "</body></html>";

    @Test
    void htmlIsCompressedAndRoundTrips() throws Exception {
        Fixture f = new Fixture("gzip, deflate", "/villas");
        f.run((req, res) -> {
            res.setContentType("text/html;charset=UTF-8");
            res.getWriter().write(PAGE);
        });
        assertEquals("gzip", f.headers.get("Content-Encoding"));
        assertEquals("Accept-Encoding", f.headers.get("Vary"));
        assertTrue(f.body.size() < PAGE.length() / 5);
        assertEquals(PAGE, gunzip(f.body.toByteArray()));
    }

    @Test
    void contentTypeSetAfterStreamIsRequestedStillCompresses() throws Exception {
        // Tomcat's default servlet obtains the output stream before it sets the type and length of a static file.
        byte[] css = "body { margin: 0; }\n".repeat(300).getBytes(StandardCharsets.UTF_8);
        Fixture f = new Fixture("gzip", "/assets/css/portal.css");
        f.run((req, res) -> {
            ServletOutputStream out = res.getOutputStream();
            res.setContentType("text/css");
            res.setContentLengthLong(css.length);
            out.write(css);
        });
        assertEquals("gzip", f.headers.get("Content-Encoding"));
        assertNull(f.headers.get("Content-Length"), "the uncompressed length must not be advertised");
        assertEquals(new String(css, StandardCharsets.UTF_8), gunzip(f.body.toByteArray()));
    }

    @Test
    void imagesAreNeverCompressedAndKeepTheirLength() throws Exception {
        byte[] png = new byte[4096];
        Fixture f = new Fixture("gzip", "/images/a.png");
        f.run((req, res) -> {
            res.setContentType("image/png");
            res.setContentLengthLong(png.length);
            res.getOutputStream().write(png);
        });
        assertNull(f.headers.get("Content-Encoding"));
        assertEquals("4096", f.headers.get("Content-Length"));
        assertEquals(png.length, f.body.size());
    }

    @Test
    void clientWithoutGzipGetsPlainBytes() throws Exception {
        Fixture f = new Fixture(null, "/villas");
        f.run((req, res) -> {
            res.setContentType("text/html;charset=UTF-8");
            res.getWriter().write(PAGE);
        });
        assertNull(f.headers.get("Content-Encoding"));
        assertEquals(PAGE, f.body.toString(StandardCharsets.UTF_8));
    }

    @Test
    void textFilesDisableSendfileSoTheyCanBeCompressed() throws Exception {
        Fixture f = new Fixture("gzip", "/assets/js/i18n.js");
        f.run((req, res) -> { });
        assertEquals(Boolean.FALSE, f.attributes.get("org.apache.tomcat.sendfile.support"));
        Fixture image = new Fixture("gzip", "/images/a.png");
        image.run((req, res) -> { });
        assertNull(image.attributes.get("org.apache.tomcat.sendfile.support"));
    }

    private static String gunzip(byte[] bytes) throws IOException {
        try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(bytes))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private interface Body {
        void write(HttpServletRequest req, HttpServletResponse res) throws Exception;
    }

    private static final class Fixture {
        final Map<String, String> headers = new HashMap<>();
        final Map<String, Object> attributes = new HashMap<>();
        final ByteArrayOutputStream body = new ByteArrayOutputStream();
        private final String acceptEncoding;
        private final String path;
        private String contentType;

        Fixture(String acceptEncoding, String path) {
            this.acceptEncoding = acceptEncoding;
            this.path = path;
        }

        void run(Body servlet) throws Exception {
            ClassLoader cl = getClass().getClassLoader();
            ServletOutputStream stream = new ServletOutputStream() {
                @Override public void write(int b) { body.write(b); }
                @Override public boolean isReady() { return true; }
                @Override public void setWriteListener(WriteListener listener) { }
            };
            PrintWriter plainWriter = new PrintWriter(new OutputStreamWriter(stream, StandardCharsets.UTF_8)) {
                @Override public void write(String text) { super.write(text); flush(); }
            };
            HttpServletRequest req = (HttpServletRequest) Proxy.newProxyInstance(cl,
                    new Class<?>[]{HttpServletRequest.class}, (p, m, a) -> {
                        switch (m.getName()) {
                            case "getHeader": return "Accept-Encoding".equals(a[0]) ? acceptEncoding : null;
                            case "getMethod": return "GET";
                            case "getServletPath": return path;
                            case "setAttribute": attributes.put((String) a[0], a[1]); return null;
                            case "getAttribute": return attributes.get(a[0]);
                            default: return null;
                        }
                    });
            HttpServletResponse res = (HttpServletResponse) Proxy.newProxyInstance(cl,
                    new Class<?>[]{HttpServletResponse.class}, (p, m, a) -> {
                        switch (m.getName()) {
                            case "setContentType": contentType = (String) a[0]; return null;
                            case "getContentType": return contentType;
                            case "setHeader": case "addHeader": headers.put((String) a[0], String.valueOf(a[1])); return null;
                            case "setContentLengthLong": case "setContentLength":
                                headers.put("Content-Length", String.valueOf(a[0])); return null;
                            case "containsHeader": return headers.containsKey(a[0]);
                            case "getStatus": return 200;
                            case "getCharacterEncoding": return "UTF-8";
                            case "getOutputStream": return stream;
                            case "getWriter": return plainWriter;
                            default: return null;
                        }
                    });
            FilterChain chain = (r, s) -> {
                try {
                    servlet.write((HttpServletRequest) r, (HttpServletResponse) s);
                } catch (IOException | RuntimeException e) {
                    throw e;
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            };
            new CompressionFilter().doFilter(req, res, chain);
        }
    }
}
