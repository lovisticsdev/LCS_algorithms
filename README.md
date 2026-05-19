# LCS Algorithms

This project compares two implementations of the Longest Common Subsequence problem:

1. **Brute Force / Naive Recursive LCS** — exponential-time baseline used only for small input pairs.
2. **Dynamic Programming LCS** — bottom-up tabulation approach suitable for larger input pairs.

The application is intentionally file-based. It reads one input file or every `.txt` file in an input directory, compares each unique pair of sequences, and writes formatted analysis output files.

## Project structure

```text
LSC_Algorithms/
├── src/
│   ├── BruteForceLCS.java
│   ├── DynamicProgrammingLCS.java
│   ├── LCS.java
│   └── LCSResult.java
├── input/
│   └── *.txt
├── output/
│   └── *_output.txt
├── scripts/
│   ├── run_all.ps1
│   └── run_all.sh
├── .vscode/
│   └── settings.json
├── .gitignore
└── README.md
```

## Requirements

- Java Development Kit 11 or newer.
- No external libraries are required.

Check Java availability:

```bash
java -version
javac -version
```

## Compile

From the project root:

```bash
mkdir -p bin
javac -d bin src/*.java
```

On Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force bin
javac -d bin src\*.java
```

## Run

Process all sample input files:

```bash
java -cp bin LCS input output
```

Process one file:

```bash
java -cp bin LCS input/required.txt output
```

Equivalent named-argument form:

```bash
java -cp bin LCS --input input --output output --brute-force-limit 35
```

PowerShell helper:

```powershell
.\scripts\run_all.ps1
```

Bash helper:

```bash
./scripts/run_all.sh
```

## Input format

Each non-empty line is treated as a sequence. Labels are optional.

```text
S1 = ACCGGTCGACTGCGCGGAAGCCGGCCGAA
S2 = GTCGTTCGGAATGCCGTTGCTCTGTAAA
```

The parser ignores blank lines and comments beginning with `#` or `//`.

## Output behavior

For each input file, the program writes:

```text
output/<input_file_name>_output.txt
```

Each pair includes:

- labels and lengths for both strings,
- the LCS returned by dynamic programming,
- comparison count and execution time,
- brute-force output when the pair is small enough,
- a verification line when both algorithms are run.

## Brute-force limit

The brute-force algorithm is exponential. By default, it is skipped when the combined length of a string pair is greater than `35`.

You can change the threshold:

```bash
java -cp bin LCS --input input --output output --brute-force-limit 40
```

Setting the threshold too high can make execution impractically slow.

## Complexity

| Algorithm           | Time Complexity |       Space Complexity | Notes                                                      |
| ------------------- | --------------: | ---------------------: | ---------------------------------------------------------- |
| Brute Force         |     Exponential | O(m+n) recursion depth | Useful only for small correctness/performance comparisons. |
| Dynamic Programming |         O(m×n) |                O(m×n) | Suitable for larger inputs and reconstructs one valid LCS. |

The LCS string is not always unique. Two correct implementations may return different subsequences of the same maximum length.
