// ci/pipelines/nested-entity/stages/GenerateMockUsers.groovy

class GenerateMockUsersAction implements Serializable {

    // Зберігаємо контекст пайплайну, щоб мати доступ до echo, sh, env тощо
    private def pipeline

    // Конструктор
    GenerateMockUsers(def pipeline) {
        this.pipeline = pipeline
    }

    // Чітка сигнатура методу. Ніякої магії.
    void execute(String recordsCount) {
        pipeline.echo "Generating mock users with recordsCount=${recordsCount}..."
        pipeline.sh "./gradlew groovyGenerateMockUsers -Pperf.recordsCount=${recordsCount}"
    }
}

return new GenerateMockUsersAction(this)