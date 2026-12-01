import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
	java
	antlr
	id("com.gradleup.shadow") version "9.6.1"
}

group = "cz.zcu"
version = "1.0-SNAPSHOT"

repositories {
	mavenCentral()
}

dependencies {
	testImplementation(platform("org.junit:junit-bom:6.0.0"))
	testImplementation("org.junit.jupiter:junit-jupiter")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	antlr("org.antlr:antlr4:4.13.1")
	implementation("org.antlr:antlr4-runtime:4.13.1")
	implementation("org.apache.logging.log4j:log4j-api:2.24.3")
	implementation("org.apache.logging.log4j:log4j-core:2.24.3")
}

tasks.test {
	useJUnitPlatform()
}

tasks.jar {
	manifest {
		attributes(
			"Main-class" to "cz.zcu.Main",
		)
	}
}

tasks.generateGrammarSource {
	// my chceme Visitor pro lepsi kontrolu, listener je pak jen zbytecne navic
	arguments = arguments + listOf("-visitor", "-no-listener")
}

// fuzzing
tasks.named<Test>("test") {
	useJUnitPlatform {
		excludeTags("fuzz")
	}
}

var fuzzDir = layout.buildDirectory.dir("fuzz-inputs")

var fuzzCount = providers.gradleProperty("fuzzer.fuzzCount").orElse("1000")

var cleanfuzztask = tasks.register<Delete>("cleanFuzzInputs") {
	description = "Remove fuzzer-generated test inputs"
	delete(fuzzDir)
}

var grammarfile = layout.projectDirectory.dir("src/main/antlr").file("CustomLang.g4")
var gendir = layout.projectDirectory.dir("tools/fuzzing/generator")
var genfile = gendir.file("CustomLangGenerator.py")

var gengentask = tasks.register<Exec>("generateFuzzGenerator") {
	group = "verification"
	description = "Generate the test input generator from the grammar file"

	workingDir(projectDir)

	inputs.files(grammarfile)
	commandLine(
		"uv", "run", "--project", "tools/fuzzing", "grammarinator-process", grammarfile, "--no-actions", "-o", gendir
	)

	outputs.file(genfile)

	doFirst {
		gendir.asFile.mkdirs()
	}
}

var genfuzinputstask = tasks.register<Exec>("generateFuzzInputs") {
	group = "verification"
	description = "Generate programs using Grammarinator"

	workingDir(projectDir)

	dependsOn(gengentask)
	commandLine(
		"uv",
		"run",
		"--project",
		"tools/fuzzing",
		"grammarinator-generate",
		"CustomLangGenerator.CustomLangGenerator",
		"--sys-path",
		"tools/fuzzing/generator",
		"-r",
		"program",
		"-d",
		"15",
		"-n",
		fuzzCount.get(),
		"-s",
		"grammarinator.runtime.simple_space_serializer",
		"-o",
		"${fuzzDir.get().asFile}/test_%d.txt"
	)

	outputs.dir(fuzzDir)

	doFirst {
		fuzzDir.get().asFile.mkdirs()
	}
}

fun registerTask(name: String, tag: String) {
	tasks.register<Test>(name) {
		group = "verification"
		description = "Run grammar-based fuzz tests with tag $tag"

		dependsOn(genfuzinputstask, tasks.testClasses)

		testClassesDirs = sourceSets.test.get().output.classesDirs
		classpath = sourceSets.test.get().runtimeClasspath

		useJUnitPlatform {
			includeTags(tag)
		}

		inputs.dir(fuzzDir)

		systemProperty(
			"fuzz.input.dir", fuzzDir.get().asFile.absolutePath
		)

		shouldRunAfter(tasks.test)

		testLogging {
			events("failed", "skipped")
			exceptionFormat = TestExceptionFormat.FULL
		}
	}
}

registerTask("fuzzTest", "fuzz")
registerTask("fuzzRegressTest", "fuzz-regression")