package ProjectCode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ResourceStore {

    private static final String DATA_FILE = "./data/resources.json";

    private ResourceStore() {
    }

    public static String getAllResourcesJson() throws IOException {
        String json = readJsonFile();
        return buildResourcesList(json);
    }

    public static String getResourceByIdJson(int id) throws IOException {
        String json = readJsonFile();

        String marker = "\"id\": " + id;
        int idPos = json.indexOf(marker);
        if (idPos == -1) {
            return "{\"error\":\"resource not found\"}";
        }

        int objStart = json.lastIndexOf("{", idPos);
        int depth = 0;
        int objEnd = -1;

        for (int i = objStart; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') depth++;
            if (c == '}') depth--;
            if (depth == 0) {
                objEnd = i;
                break;
            }
        }

        if (objStart == -1 || objEnd == -1) {
            return "{\"error\":\"resource parsing failed\"}";
        }

        return json.substring(objStart, objEnd + 1);
    }

    private static String readJsonFile() throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(DATA_FILE));
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static String buildResourcesList(String json) {
        StringBuilder result = new StringBuilder();
        result.append("{\"resources\":[");

        int pos = 0;
        boolean first = true;

        while (true) {
            int idPos = json.indexOf("\"id\":", pos);
            if (idPos == -1) {
                break;
            }

            int namePos = json.indexOf("\"name\":", idPos);
            if (namePos == -1) {
                break;
            }

            int idValueStart = json.indexOf(":", idPos) + 1;
            int idValueEnd = json.indexOf(",", idValueStart);
            String idValue = json.substring(idValueStart, idValueEnd).trim();

            int nameValueStart = json.indexOf("\"", namePos + 7) + 1;
            int nameValueEnd = json.indexOf("\"", nameValueStart);
            String nameValue = json.substring(nameValueStart, nameValueEnd);

            if (!first) {
                result.append(",");
            }

            result.append("{");
            result.append("\"id\":").append(idValue).append(",");
            result.append("\"name\":\"").append(escapeJson(nameValue)).append("\"");
            result.append("}");

            first = false;
            pos = nameValueEnd + 1;
        }

        result.append("]}");
        return result.toString();
    }

    private static String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}