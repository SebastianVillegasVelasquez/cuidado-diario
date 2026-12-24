// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.spotless)
}

spotless {
    lineEndings = com.diffplug.spotless.LineEnding.UNIX

    val ktlintVersion = libs.versions.ktlint.get()
    val composeRules = "io.nlopez.compose.rules:ktlint:${libs.versions.composeRules.get()}"

    kotlin {
        target("**/*.kt")
        targetExclude("**/build/**")
        ktlint(ktlintVersion).customRuleSets(listOf(composeRules))
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        targetExclude("**/build/**")
        ktlint(ktlintVersion)
    }
    format("misc") {
        target(
            "*.properties",
            "gradle/**/*.toml",
            "gradle/**/*.properties",
            "config/**/*.yml",
            ".github/**/*.yml",
            "app/src/**/*.xml",
        )
        targetExclude("local.properties")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

tasks.register<Copy>("installGitHooks") {
    group = "git hooks"
    description = "Installs the repository Git hooks into .git/hooks."
    from(layout.projectDirectory.dir(".githooks"))
    into(layout.projectDirectory.dir(".git/hooks"))
    filePermissions { unix("rwxr-xr-x") }
}
