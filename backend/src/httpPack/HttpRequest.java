package httpPack;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

public class HttpRequest {

    private static Logger log = Logger.getLogger(HttpRequest.class);

    List<String> headers = new ArrayList<String>();

    private Method method;
    String uri;
    String version;

    public HttpRequest(InputStream is) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        String str = reader.readLine();

        try {
            parseRequestLine(str);
        } catch (NullPointerException npe) {
            setMethod(Method.UNRECOGNIZED);
            uri = "/";
            version = "HTTP/1.1";
        }

        str = getMethod() + " " + uri + " " + version;
        parseRequestHeader(str);
    }

    private void parseRequestLine(String str) {
        log.info(str);
        String[] split = str.split("\\s+");

        try {
            setMethod(Method.valueOf(split[0]));
        } catch (Exception e) {
            setMethod(Method.UNRECOGNIZED);
        }

        uri = split[1];
        version = split[2];
    }

    private void parseRequestHeader(String str) {
        log.info(str);
        headers.add(str);
    }

    public Method getMethod() {
        return method;
    }

    public void setMethod(Method method) {
        this.method = method;
    }

    public String getUri() {
        return uri;
    }

    public String getVersion() {
        return version;
    }
}