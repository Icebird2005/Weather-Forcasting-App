package data_access;

/**
 * Answers with a fixed body and remembers the address it was asked for.
 */
final class FakeHttpClient implements HttpClient {

    private final String answer;
    private String requestedUrl;

    FakeHttpClient(String answer) {
        this.answer = answer;
    }

    @Override
    public String get(String url) {
        this.requestedUrl = url;
        return this.answer;
    }

    String getRequestedUrl() {
        return this.requestedUrl;
    }
}
