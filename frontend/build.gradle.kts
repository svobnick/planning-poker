description = "frontend"

// Builds the React app with npm into frontend/dist, so the backend jar can bundle it.
val npmInstall = tasks.register<Exec>("npmInstall") {
    group = "frontend"
    commandLine("npm", "ci")
    inputs.files("package.json", "package-lock.json")
    outputs.dir("node_modules")
}

tasks.register<Exec>("npmBuild") {
    group = "frontend"
    dependsOn(npmInstall)
    commandLine("npm", "run", "build")
    inputs.files("package.json", "package-lock.json", "index.html", "vite.config.js")
    inputs.dir("src")
    inputs.dir("public")
    outputs.dir("dist")
}
