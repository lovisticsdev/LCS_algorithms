import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Command-line driver for Longest Common Subsequence analysis.
 *
 * Usage examples:
 *   java -cp bin LCS input/required.txt
 *   java -cp bin LCS input output
 *   java -cp bin LCS --input input --output output --brute-force-limit 35
 */
public final class LCS {
    private static final int DEFAULT_BRUTE_FORCE_COMBINED_LENGTH_LIMIT = 35;
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

    private LCS() {
        // Utility class.
    }

    public static void main(String[] args) {
        CliOptions options;
        try {
            options = CliOptions.parse(args);
        } catch (IllegalArgumentException ex) {
            System.err.println("Error: " + ex.getMessage());
            printUsage();
            System.exit(2);
            return;
        }

        if (options.showHelp) {
            printUsage();
            return;
        }

        try {
            run(options);
        } catch (IOException ex) {
            System.err.println("I/O error: " + ex.getMessage());
            System.exit(3);
        }
    }

    private static void run(CliOptions options) throws IOException {
        if (!Files.exists(options.inputPath)) {
            throw new IOException("Input path does not exist: " + options.inputPath);
        }

        Files.createDirectories(options.outputDirectory);

        List<Path> inputFiles = collectInputFiles(options.inputPath);
        if (inputFiles.isEmpty()) {
            throw new IOException("No .txt input files found in: " + options.inputPath);
        }

        for (Path inputFile : inputFiles) {
            Path outputFile = options.outputDirectory.resolve(toOutputFileName(inputFile));
            processFile(inputFile, outputFile, options.bruteForceCombinedLengthLimit);
            System.out.println("Processed " + inputFile + " -> " + outputFile);
        }
    }

    private static List<Path> collectInputFiles(Path inputPath) throws IOException {
        if (Files.isRegularFile(inputPath)) {
            List<Path> files = new ArrayList<>();
            files.add(inputPath);
            return files;
        }

        try (var stream = Files.list(inputPath)) {
            List<Path> files = new ArrayList<>();
            stream
                .filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt"))
                .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                .forEach(files::add);
            return files;
        }
    }

    private static void processFile(Path inputFile, Path outputFile, int bruteForceLimit) throws IOException {
        List<SequenceRecord> sequences = readSequences(inputFile);

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            writeHeader(writer, inputFile, sequences.size(), bruteForceLimit);

            if (sequences.size() < 2) {
                writer.write("ERROR: At least two non-empty sequences are required for comparison.");
                writer.newLine();
                return;
            }

            BruteForceLCS bruteForceSolver = new BruteForceLCS();
            DynamicProgrammingLCS dpSolver = new DynamicProgrammingLCS();

            int pairNumber = 1;
            for (int i = 0; i < sequences.size(); i++) {
                for (int j = i + 1; j < sequences.size(); j++) {
                    SequenceRecord first = sequences.get(i);
                    SequenceRecord second = sequences.get(j);
                    writePair(writer, pairNumber, first, second, dpSolver, bruteForceSolver, bruteForceLimit);
                    pairNumber++;
                }
            }
        }
    }

    private static List<SequenceRecord> readSequences(Path inputFile) throws IOException {
        List<SequenceRecord> sequences = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(inputFile, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();

                if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) {
                    continue;
                }

                sequences.add(parseSequence(trimmed, lineNumber));
            }
        }

        return sequences;
    }

    private static SequenceRecord parseSequence(String line, int lineNumber) {
        int separator = line.indexOf('=');
        if (separator >= 0) {
            String label = line.substring(0, separator).trim();
            String value = line.substring(separator + 1).trim();
            return new SequenceRecord(label.isEmpty() ? "Line " + lineNumber : label, value, lineNumber);
        }

        return new SequenceRecord("Line " + lineNumber, line, lineNumber);
    }

    private static void writeHeader(
        BufferedWriter writer,
        Path inputFile,
        int sequenceCount,
        int bruteForceLimit
    ) throws IOException {
        writer.write("************************************************************");
        writer.newLine();
        writer.write("LCS Analysis Output");
        writer.newLine();
        writer.write("Input File: " + inputFile.getFileName());
        writer.newLine();
        writer.write("Generated: " + LocalDateTime.now().format(TIMESTAMP_FORMAT));
        writer.newLine();
        writer.write("Sequences Parsed: " + sequenceCount);
        writer.newLine();
        writer.write("Brute Force Combined-Length Limit: " + bruteForceLimit);
        writer.newLine();
        writer.write("************************************************************");
        writer.newLine();
        writer.newLine();
    }

    private static void writePair(
        BufferedWriter writer,
        int pairNumber,
        SequenceRecord first,
        SequenceRecord second,
        DynamicProgrammingLCS dpSolver,
        BruteForceLCS bruteForceSolver,
        int bruteForceLimit
    ) throws IOException {
        writer.write("------------------------------------------------------------");
        writer.newLine();
        writer.write("Pair #" + pairNumber);
        writer.newLine();
        writer.write("String 1 Label: " + first.label);
        writer.newLine();
        writer.write("String 1 Length: " + first.value.length());
        writer.newLine();
        writer.write("String 1 Content: " + first.value);
        writer.newLine();
        writer.write("String 2 Label: " + second.label);
        writer.newLine();
        writer.write("String 2 Length: " + second.value.length());
        writer.newLine();
        writer.write("String 2 Content: " + second.value);
        writer.newLine();
        writer.write("------------------------------------------------------------");
        writer.newLine();

        LCSResult dpResult = dpSolver.getLCS(first.value, second.value);
        writer.write("[Dynamic Programming]");
        writer.newLine();
        writer.write(dpResult.toString());
        writer.newLine();
        writer.newLine();

        writer.write("[Brute Force]");
        writer.newLine();
        int combinedLength = first.value.length() + second.value.length();
        if (combinedLength > bruteForceLimit) {
            writer.write("Skipped: combined input length " + combinedLength
                + " exceeds configured brute-force limit " + bruteForceLimit + ".");
            writer.newLine();
        } else {
            LCSResult bruteForceResult = bruteForceSolver.getLCS(first.value, second.value);
            writer.write(bruteForceResult.toString());
            writer.newLine();

            if (bruteForceResult.getLcsLength() != dpResult.getLcsLength()) {
                writer.write("*** ERROR: LCS length mismatch between algorithms. ***");
                writer.newLine();
            } else {
                writer.write("Verification: DP and Brute Force LCS lengths match.");
                writer.newLine();
            }
        }

        writer.newLine();
    }

    private static String toOutputFileName(Path inputFile) {
        String name = inputFile.getFileName().toString();
        if (name.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            return name.substring(0, name.length() - 4) + "_output.txt";
        }
        return name + "_output.txt";
    }

    private static void printUsage() {
        System.err.println("Usage:");
        System.err.println("  java -cp bin LCS <input_file_or_directory> [output_directory]");
        System.err.println("  java -cp bin LCS --input <path> --output <dir> [--brute-force-limit <n>]");
        System.err.println();
        System.err.println("Options:");
        System.err.println("  -i, --input                 Input .txt file or directory containing .txt files.");
        System.err.println("  -o, --output                Output directory. Default: output");
        System.err.println("  --brute-force-limit         Max combined pair length for brute force. Default: "
            + DEFAULT_BRUTE_FORCE_COMBINED_LENGTH_LIMIT);
        System.err.println("  -h, --help                  Show this help message.");
    }

    private static final class SequenceRecord {
        private final String label;
        private final String value;
        private final int lineNumber;

        private SequenceRecord(String label, String value, int lineNumber) {
            this.label = label;
            this.value = value;
            this.lineNumber = lineNumber;
        }
    }

    private static final class CliOptions {
        private Path inputPath;
        private Path outputDirectory = Paths.get("output");
        private int bruteForceCombinedLengthLimit = DEFAULT_BRUTE_FORCE_COMBINED_LENGTH_LIMIT;
        private boolean showHelp;

        private static CliOptions parse(String[] args) {
            CliOptions options = new CliOptions();
            List<String> positional = new ArrayList<>();

            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                switch (arg) {
                    case "-h":
                    case "--help":
                        options.showHelp = true;
                        break;
                    case "-i":
                    case "--input":
                        options.inputPath = Paths.get(requireValue(args, ++i, arg));
                        break;
                    case "-o":
                    case "--output":
                        options.outputDirectory = Paths.get(requireValue(args, ++i, arg));
                        break;
                    case "--brute-force-limit":
                        String value = requireValue(args, ++i, arg);
                        try {
                            options.bruteForceCombinedLengthLimit = Integer.parseInt(value);
                        } catch (NumberFormatException ex) {
                            throw new IllegalArgumentException("Invalid brute-force limit: " + value);
                        }
                        if (options.bruteForceCombinedLengthLimit < 0) {
                            throw new IllegalArgumentException("Brute-force limit must be non-negative.");
                        }
                        break;
                    default:
                        positional.add(arg);
                        break;
                }
            }

            if (options.showHelp) {
                return options;
            }

            if (options.inputPath == null && !positional.isEmpty()) {
                options.inputPath = Paths.get(positional.get(0));
            }
            if (positional.size() >= 2) {
                options.outputDirectory = Paths.get(positional.get(1));
            }
            if (positional.size() > 2) {
                throw new IllegalArgumentException("Too many positional arguments.");
            }
            if (options.inputPath == null) {
                throw new IllegalArgumentException("Input path is required.");
            }

            return options;
        }

        private static String requireValue(String[] args, int index, String optionName) {
            if (index >= args.length) {
                throw new IllegalArgumentException("Missing value for " + optionName);
            }
            return args[index];
        }
    }
}
