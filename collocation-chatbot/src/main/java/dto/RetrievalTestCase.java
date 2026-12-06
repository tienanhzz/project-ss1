
package dto;

import java.util.Set;

public class RetrievalTestCase {

    private final String query;
    private final Set<String> expectedCollocations;

    public RetrievalTestCase(
            String query,
            Set<String> expectedCollocations) {

        this.query = query;
        this.expectedCollocations = expectedCollocations;
    }

    public String getQuery() {
        return query;
    }

    public Set<String> getExpectedCollocations() {
        return expectedCollocations;
    }
}
