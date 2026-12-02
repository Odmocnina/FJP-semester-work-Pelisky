# Fuzzer testing for Pelisky

This is the directory where the chosen fuzzer test input generator, [grammarinator](https://github.com/renatahodovan/grammarinator), is installed and ran.
It creates a generator that creates valid source code from ANTLR's grammar definition.
The output of this generator is then saved and fed as a parametrized test source to the compiler to find bugs in the implementation.

## Testing setup

- You will need to have [uv](https://docs.astral.sh/uv/) installed on your system.
- Run `uv sync` in this project's directory to install grammarinator in a python venv
- Run the gradle task `fuzzTest` - it will generate the generator and test inputs and run the tests (look in the `verification` group)

If you find any failing examples, save them in the test resources under `failed-tests`.
You can then rerun the testing just for those saved tests instead of all of the generated ones using the task `fuzzRegressTest`.
(This task also runs after the normal tests.)

## Configuration
If you want to generate fewer tests, set `fuzzCount` in `gradle.properties` to a smaller number.

## Generating new tests
If all the test inputs pass and you want to try more fuzzing, you first have to clean out the stale inputs with the `cleanFuzzInputs` task,
otherwise, the `generateFuzzInputs` task will not do anything.