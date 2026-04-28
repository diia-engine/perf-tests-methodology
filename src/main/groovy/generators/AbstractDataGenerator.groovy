package generators

import utils.Utils

abstract class AbstractDataGenerator {
    abstract String getFileName()
    abstract String getCsvHeader()
    abstract String generateRow(int index)
    void postGenerateTask() {}

    void generate(Integer recordsCount = 10) {
        def outputDir = Utils.getProperty('testDataDir', String)
        def outputFile = Utils.getOutputFile(outputDir, getFileName())
        println "Starting generation of ${recordsCount} records..."

        outputFile.withWriter('UTF-8') { writer ->
            writer.writeLine(getCsvHeader())
            for (int i = 1; i <= recordsCount; i++) {
                writer.writeLine(generateRow(i))
            }
        }
        println "Successfully generated file: ${outputFile.absolutePath}"

        postGenerateTask()
    }
}
