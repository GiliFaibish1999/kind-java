package httpPack;

//Enumerations serve the purpose of representing a group of named constants in a programming language
//in this case - the enum is used for the available content file types
public enum ContentType {

    CSS("CSS"),
    HTML("HTML"),
    TXT("TXT"),
    XML("XML"),
    JSON("JSON");

    private final String extension;

    ContentType(String extension) {
        this.extension = extension;
    }

    @Override
    public String toString() {
        switch (this) {
            case CSS:
                return "Content-Type: text/css";
            case HTML:
                return "Content-Type: text/html; charset=utf-8";
            case TXT:
                return "Content-Type: text/plain; charset=utf-8";
            case XML:
                return "Content-Type: text/xml; charset=utf-8";
            case JSON:
                return "Content-Type: application/json; charset=utf-8";
            default:
                return "Content-Type: application/octet-stream";
        }
    }
}