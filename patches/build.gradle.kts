import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

group = "app.revanced"

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-receivers")
    }
}

patches {
    about {
        name = "ReVanced Patches for M6+"
        description = "Patches to remove ads from M6+ (fr.m6.m6replay)"
        source = "https://github.com/jay7u3/revanced-patches-m6plus"
        author = "jay7u3"
        contact = "116310118+jay7u3@users.noreply.github.com"
        website = "https://revanced.app"
        license = "GNU General Public License v3.0"
    }
}
