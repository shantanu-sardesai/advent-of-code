# Advent of Code

Just me solving the Advent of Code puzzles using different Clojure dialects. The
goal is to discover bugs (if any) in the ClojureNative compiler so that I can
fix them and discover the edges of cross platform programming in Clojure.

### Prerequisites

I use [Babashka tasks](https://book.babashka.org/#tasks) to run the puzzles &
their corresponding tests. You will need to install Babashka (`bb`) to run the scripts
I've written. Check the quick links below on how to install Babashka.

Once you have checked-out this repository run:

```sh
bb hooks:install # Only required if you plan on modifying & pushing improvements.
```

Additionally, you'll need to provide the input data for each day's puzzle in the
appropriate [`res/year_.*` directory](./res). The input file must follow the same
naming convention as the corresponding source file.

For example, to run the solution for Day 5 of the 2023 puzzles, place your input
data in `res/year_2023/day_05.txt` (including the `0` padding for the day).

### Commands

> [!NOTE]
> Currently, only Clojure & ClojureNative scripts are supported. I'll eventually
> add support for the remaining dialects.
>
> The syntax for running a specific dialect will be `<subcommand>:<dialect>`,
> while running `<subcommand>` without a dialect will execute it for all supported
> dialects.

#### List all available tasks

```sh
bb tasks
```

```txt
The following tasks are available:

run:clj        Run clj puzzles: [day] [year]. No args runs every day of the current year.
test:clj       Run clj tests: [day] [year]. No args runs every day of the current year.
run:all:clj    Run clj puzzles for every year (takes no arguments).
test:all:clj   Run clj tests for every year (takes no arguments).
run:cljn       Run cljn puzzles: [day] [year]. No args runs every day of the current year.
test:cljn      Run cljn tests: [day] [year]. No args runs every day of the current year.
run:all:cljn   Run cljn puzzles for every year (takes no arguments).
test:all:cljn  Run cljn tests for every year (takes no arguments).
run:all        Run puzzles for every year in every dialect (takes no arguments).
test:all       Run tests for every year in every dialect (takes no arguments).
```

### Quick links

1. [The Advent of Code site](https://adventofcode.com).
2. [Babashka installation](https://github.com/babashka/babashka#installation).
