package klaxon.klaxon.custos.grammars;

public interface Grammar {
    /// Parse the given string, modify it with the mutation, and return the merged result.
    String parseUCT(String base, String mutation);
}
