# Advent of Code

Just me solving the Advent of Code puzzles using different Clojure dialects.

### Prerequisites

I use [Babashka tasks](https://book.babashka.org/#tasks) to run the puzzles &
their corresponding tests. You will need to install Babashka to run the scripts
I've written. Check the quick links below on how to install Babashka.

Additionally, you'll need to provide the input data for each day's puzzle in the
appropriate [`res/year_.*` directory](./res). The input file must follow the same
naming convention as the corresponding source file.

For example, to run the solution for Day 5 of the 2023 puzzles, place your input
data in `res/year_2023/day_05.txt` (including the `0` padding for the day).

### Commands

> [!NOTE]
> Currently, only ClojureNative scripts are supported. I'll eventually
> add support for the remaining dialects.
>
> The syntax for running a specific dialect will be `<subcommand>:<dialect>`,
> while running `<subcommand>` without a dialect will execute it for all supported
> dialects.

<details>
<summary>Show details</summary>

#### List all available tasks

```sh
bb tasks
```

#### Run the puzzles

```sh
bb run:cljn [day] [year?]   # Defaults to the latest Advent of Code year I've worked on.
```

#### Run the tests

```sh
bb test:cljn [day] [year?]   # Defaults to the latest Advent of Code year I've worked on.
```

</details>

### Quick links

1. [The Advent of Code site](https://adventofcode.com).
2. [Babashka installation](https://github.com/babashka/babashka#installation).
