rootProject.name = "WeConnect"

addProject(":db-schema-manager", "db-schema-manager")
addProject(":openapi", "openapi")
addProject(":backend", "backend")

fun addProject(
    name: String,
    projectPath: String
) {
    val folder = file(projectPath)
    if (folder.exists()) {
        include(name)
        project(name).projectDir = folder
    }
}