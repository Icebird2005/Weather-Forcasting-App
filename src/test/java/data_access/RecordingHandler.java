package data_access;

import java.util.List;
import java.util.Optional;

import entity.Location;

/**
 * The last step of a chain in a test. It remembers whether it was asked.
 */
final class RecordingHandler extends SuggestionHandler {

    private final List<Location> answer;
    private boolean asked;

    RecordingHandler(List<Location> answer) {
        this.answer = answer;
    }

    @Override
    public Optional<List<Location>> handle(String query, int limit) {
        this.asked = true;
        final Optional<List<Location>> result;
        if (this.answer.isEmpty()) {
            result = Optional.empty();
        }
        else {
            result = Optional.of(this.answer);
        }
        return result;
    }

    boolean wasAsked() {
        return this.asked;
    }
}
