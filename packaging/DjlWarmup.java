import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;

import java.nio.file.Path;

/**
 * Build-time helper. DJL downloads its tokenizer's native library the first time it is used.
 * Running this once with -DDJL_CACHE_DIR=... puts that library inside the app, so the installed
 * program never needs the internet. Usage:
 *   java -DDJL_CACHE_DIR=build-input/djl-cache -cp "target/lib/*" packaging/DjlWarmup.java path/to/tokenizer.json
 */
public class DjlWarmup {
    public static void main(String[] args) throws Exception {
        try (HuggingFaceTokenizer tokenizer = HuggingFaceTokenizer.newInstance(Path.of(args[0]))) {
            System.out.println("Tokenizer native library is ready.");
        }
    }
}
