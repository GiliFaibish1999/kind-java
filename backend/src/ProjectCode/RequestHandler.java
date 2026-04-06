package ProjectCode;

import java.net.Socket;

import httpPack.HttpRequest;
import httpPack.HttpResponse;
import org.apache.log4j.Logger;

public class RequestHandler implements Runnable {

    private static Logger log = Logger.getLogger(RequestHandler.class);

    private Socket socket;

    public RequestHandler(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        Metrics.requestStarted();

        try {
            HttpRequest req = new HttpRequest(socket.getInputStream());

            try {
                HttpResponse res = new HttpResponse(req);
                res.write(socket.getOutputStream());

                Metrics.requestFinished(
                        req.getMethod().name(),
                        req.getUri(),
                        res.getStatusCode()
                );

                socket.close();
            } catch (NullPointerException npe) {
                Metrics.requestFinished("UNKNOWN", "/", 500);
            }
        } catch (Exception e) {
            log.error("Runtime Error", e);
            Metrics.requestFinished("UNKNOWN", "/", 500);
        }
    }
}