package httpPack;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import ProjectCode.Metrics;
import ProjectCode.ResourceStore;

public class HttpResponse {

    private static Logger log = Logger.getLogger(HttpResponse.class);

    public static final String VERSION = "HTTP/1.1";

    List<String> headers = new ArrayList<String>();
    byte[] body;
    private int statusCode = 200;

    public HttpResponse(HttpRequest req) throws IOException {
        switch (req.getMethod()) {
            case HEAD:
                setStatus(Status._200);
                fillHeaders(Status._200);
                break;

            case GET:
                handleGet(req);
                break;

            case UNRECOGNIZED:
                log.info("400 bad request : " + req.getUri());
                setStatus(Status._400);
                fillHeaders(Status._400);
                fillResponse(Status._400.toString());
                break;

            default:
                setStatus(Status._501);
                fillHeaders(Status._501);
                fillResponse(Status._501.toString());
        }
    }

    private void handleGet(HttpRequest req) {
        String uri = normalizeUri(req.getUri());

        try {
            if ("/".equals(uri)) {
                setStatus(Status._200);
                fillHeaders(Status._200);
                headers.add(ContentType.HTML.toString());
                fillResponse(
                    "<html><body>" +
                    "<h1>Java backend is running</h1>" +
                    "<p>Available endpoints:</p>" +
                    "<ul>" +
                    "<li><a href=\"/api/health\">/api/health</a></li>" +
                    "<li><a href=\"/api/resources\">/api/resources</a></li>" +
                    "<li><a href=\"/api/resources/1\">/api/resources/1</a></li>" +
                    "<li><a href=\"/metrics\">/metrics</a></li>" +
                    "</ul>" +
                    "</body></html>"
                );
                return;
            }

            if ("/api/health".equals(uri)) {
                setStatus(Status._200);
                fillHeaders(Status._200);
                headers.add(ContentType.JSON.toString());
                fillResponse("{\"status\":\"ok\",\"service\":\"java-backend\"}");
                return;
            }

            if ("/api/resources".equals(uri)) {
                setStatus(Status._200);
                fillHeaders(Status._200);
                headers.add(ContentType.JSON.toString());
                fillResponse(ResourceStore.getAllResourcesJson());
                return;
            }

            if (uri.startsWith("/api/resources/")) {
                String idPart = uri.substring("/api/resources/".length()).trim();
                int id = Integer.parseInt(idPart);

                String resourceJson = ResourceStore.getResourceByIdJson(id);
                if (resourceJson.contains("\"error\"")) {
                    setStatus(Status._404);
                    fillHeaders(Status._404);
                    headers.add(ContentType.JSON.toString());
                    fillResponse(resourceJson);
                } else {
                    setStatus(Status._200);
                    fillHeaders(Status._200);
                    headers.add(ContentType.JSON.toString());
                    fillResponse(resourceJson);
                }
                return;
            }

            if ("/metrics".equals(uri)) {
                setStatus(Status._200);
                fillHeaders(Status._200);
                headers.add("Content-Type: text/plain; version=0.0.4; charset=utf-8");
                fillResponse(Metrics.renderPrometheus());
                return;
            }

            if (uri.startsWith("/api/files")) {
                handleFilesApi(uri);
                return;
            }

            if (uri.startsWith("/static")) {
                serveStaticFile(uri);
                return;
            }

            log.info("404 File not found : " + uri);
            setStatus(Status._404);
            fillHeaders(Status._404);
            fillResponse(Status._404.toString());

        } catch (NumberFormatException e) {
            log.error("Invalid resource id", e);
            setStatus(Status._400);
            fillHeaders(Status._400);
            headers.add(ContentType.JSON.toString());
            fillResponse("{\"error\":\"invalid resource id\"}");
        } catch (Exception e) {
            log.error("Response Error", e);
            log.info("400 bad request : " + uri);
            setStatus(Status._400);
            fillHeaders(Status._400);
            fillResponse(Status._400.toString());
        }
    }

    private void handleFilesApi(String uri) throws IOException {
        String relativePath = uri.substring("/api/files".length());
        if (relativePath.isEmpty()) {
            relativePath = "/";
        }

        File file = new File("./static" + relativePath);

        if (!file.exists()) {
            setStatus(Status._404);
            fillHeaders(Status._404);
            headers.add(ContentType.JSON.toString());
            fillResponse("{\"error\":\"path not found\"}");
            return;
        }

        if (!file.isDirectory()) {
            setStatus(Status._200);
            fillHeaders(Status._200);
            headers.add(ContentType.JSON.toString());
            fillResponse(
                "{"
                    + "\"path\":\"" + escapeJson(normalizeApiPath(relativePath)) + "\","
                    + "\"type\":\"file\","
                    + "\"name\":\"" + escapeJson(file.getName()) + "\","
                    + "\"size\":" + file.length()
                + "}"
            );
            return;
        }

        File[] files = file.listFiles();

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"path\":\"").append(escapeJson(normalizeApiPath(relativePath))).append("\",");
        json.append("\"type\":\"directory\",");
        json.append("\"items\":[");

        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                File subfile = files[i];
                String childPath = normalizeApiPath(
                    (relativePath.endsWith("/") ? relativePath : relativePath + "/") + subfile.getName()
                );

                json.append("{");
                json.append("\"name\":\"").append(escapeJson(subfile.getName())).append("\",");
                json.append("\"path\":\"").append(escapeJson(childPath)).append("\",");
                json.append("\"url\":\"").append(escapeJson("/api/files" + childPath)).append("\",");
                json.append("\"staticUrl\":\"").append(escapeJson("/static" + childPath)).append("\",");
                json.append("\"type\":\"").append(subfile.isDirectory() ? "directory" : "file").append("\"");
                if (!subfile.isDirectory()) {
                    json.append(",\"size\":").append(subfile.length());
                }
                json.append("}");

                if (i < files.length - 1) {
                    json.append(",");
                }
            }
        }

        json.append("]}");

        setStatus(Status._200);
        fillHeaders(Status._200);
        headers.add(ContentType.JSON.toString());
        fillResponse(json.toString());
    }

    private void serveStaticFile(String uri) throws IOException {
        String relativePath = uri.substring("/static".length());
        if (relativePath.isEmpty()) {
            relativePath = "/";
        }

        File file = new File("./static" + relativePath);

        if (file.isDirectory()) {
            setStatus(Status._200);
            fillHeaders(Status._200);
            headers.add(ContentType.HTML.toString());

            String currentUri = normalizeUri(uri);

            StringBuilder result = new StringBuilder();
            result.append("<html><head><title>Index of ");
            result.append(currentUri);
            result.append("</title></head><body><h1>Index of ");
            result.append(currentUri);
            result.append("</h1><hr><pre>");

            if (!"/static".equals(currentUri)) {
                result.append("<a href=\"");
                result.append(parentUri(currentUri));
                result.append("\">..</a>\n");
            }

            File[] files = file.listFiles();
            if (files != null) {
                for (File subfile : files) {
                    String name = subfile.getName();
                    String childUri = currentUri.endsWith("/")
                            ? currentUri + name
                            : currentUri + "/" + name;

                    result.append(" <a href=\"");
                    result.append(childUri);
                    result.append("\">");
                    result.append(name);
                    if (subfile.isDirectory()) {
                        result.append("/");
                    }
                    result.append("</a>\n");
                }
            }

            result.append("<hr></pre></body></html>");
            fillResponse(result.toString());
            return;
        }

        if (file.exists()) {
            log.info("200 OK : " + uri);
            log.info("Content-Length: " + file.length());

            setStatus(Status._200);
            fillHeaders(Status._200);
            setContentType(uri, headers);
            fillResponse(getBytes(file));
            return;
        }

        log.info("404 File not found : " + uri);
        setStatus(Status._404);
        fillHeaders(Status._404);
        fillResponse(Status._404.toString());
    }

    private String normalizeUri(String uri) {
        if (uri == null || uri.isEmpty()) {
            return "/";
        }
        if (!uri.startsWith("/")) {
            uri = "/" + uri;
        }
        if (uri.length() > 1 && uri.endsWith("/")) {
            uri = uri.substring(0, uri.length() - 1);
        }
        return uri;
    }

    private String normalizeApiPath(String path) {
        if (path == null || path.isEmpty() || "/".equals(path)) {
            return "/";
        }
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    private String parentUri(String uri) {
        if (uri == null || "/".equals(uri)) {
            return "/";
        }
        int lastSlash = uri.lastIndexOf('/');
        if (lastSlash <= 0) {
            return "/";
        }
        return uri.substring(0, lastSlash);
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private byte[] getBytes(File file) throws IOException {
        int length = (int) file.length();
        byte[] array = new byte[length];
        InputStream in = new FileInputStream(file);
        int offset = 0;

        while (offset < length) {
            int count = in.read(array, offset, (length - offset));
            offset += count;
        }
        in.close();
        return array;
    }

    private void fillHeaders(Status status) {
        headers.add(HttpResponse.VERSION + " " + status.toString());
        headers.add("Connection: close");
        headers.add("Server: SimpleWebServer");
        headers.add("Access-Control-Allow-Origin: http://java-html.local:8080");
        headers.add("Access-Control-Allow-Methods: GET, HEAD, OPTIONS");
        headers.add("Access-Control-Allow-Headers: Content-Type");
    }

    private void fillResponse(String response) {
        body = response.getBytes(StandardCharsets.UTF_8);
    }

    private void fillResponse(byte[] response) {
        body = response;
    }

    public void write(OutputStream os) throws IOException {
        DataOutputStream output = new DataOutputStream(os);

        for (String header : headers) {
            output.writeBytes(header + "\r\n");
        }

        output.writeBytes("\r\n");

        if (body != null) {
            output.write(body);
        }

        output.flush();
    }

    private void setContentType(String uri, List<String> list) {
        try {
            String ext = uri.substring(uri.lastIndexOf(".") + 1);
            list.add(ContentType.valueOf(ext.toUpperCase()).toString());
        } catch (Exception e) {
            log.error("ContentType not found: " + e, e);
            list.add("Content-Type: application/octet-stream");
        }
    }

    public int getStatusCode() {
        return statusCode;
    }

    private void setStatus(Status status) {
        switch (status) {
            case _200:
                statusCode = 200;
                break;
            case _400:
                statusCode = 400;
                break;
            case _404:
                statusCode = 404;
                break;
            case _501:
                statusCode = 501;
                break;
            default:
                statusCode = 500;
        }
    }
}