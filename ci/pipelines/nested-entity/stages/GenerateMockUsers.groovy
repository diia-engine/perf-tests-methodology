// ci/pipelines/nested-entity/stages/GenerateMockUsers.groovy

class GenerateMockUsersAction implements Serializable {
    private def pipeline

    // Конструктор
    GenerateMockUsersAction(def pipeline) {
        this.pipeline = pipeline
    }

    void execute(String recordsCount) {
        pipeline.echo "Generating mock users with recordsCount=${recordsCount}..."
        pipeline.sh "./gradlew groovyGenerateMockUsers -Pperf.recordsCount=${recordsCount}"
    }
}

return new GenerateMockUsersAction(this)