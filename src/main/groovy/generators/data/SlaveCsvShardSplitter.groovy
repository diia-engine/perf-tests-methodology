package generators.data

import utils.Utils

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

class SlaveCsvShardSplitter {
    private static final List<String> DEFAULT_FILES = [
            'mock-users.csv',
            'nested-entity-execution-plan.csv'
    ]

    static void main(String[] args) {
        String testDataDir = Utils.getProperty('testDataDir', String) ?: 'jmeter/test-data'
        String slaveHostsRaw = Utils.getProperty('perf.slaveHosts', String) ?: Utils.getProperty('SLAVE_HOSTS', String) ?: ''
        split(Paths.get(testDataDir), slaveHostsRaw, DEFAULT_FILES)
    }

    static void split(Path testDataPath, String slaveHostsRaw, List<String> fileNames = DEFAULT_FILES) {
        Path shardsRoot = testDataPath.resolve('shards')
        if (Files.exists(shardsRoot)) {
            shardsRoot.toFile().deleteDir()
        }

        List<String> slaves = slaveHostsRaw
                .split(',')
                .collect { it.trim() }
                .findAll { !it.isEmpty() }

        if (slaves.isEmpty()) {
            println "No slave hosts provided; cleared shards directory at ${shardsRoot.toAbsolutePath()}"
            return
        }

        int slaveCount = slaves.size()
        fileNames.each { String fileName ->
            Path sourceFile = testDataPath.resolve(fileName)
            if (!Files.exists(sourceFile)) {
                return
            }

            List<String> allLines = Files.readAllLines(sourceFile, StandardCharsets.UTF_8)
                    .findAll { !it.trim().isEmpty() }
            if (allLines.isEmpty()) {
                return
            }

            String header = allLines[0]
            List<String> dataRows = allLines.size() > 1 ? allLines.subList(1, allLines.size()) : []

            int total = dataRows.size()
            int base = total.intdiv(slaveCount)
            int remainder = total % slaveCount
            int offset = 0

            slaves.eachWithIndex { String slaveHost, int idx ->
                int count = base + (idx < remainder ? 1 : 0)
                List<String> chunk = count > 0 ? dataRows.subList(offset, offset + count) : []
                offset += count

                Path slaveDir = shardsRoot.resolve(slaveHost)
                Files.createDirectories(slaveDir)
                Path shardFile = slaveDir.resolve(fileName)

                List<String> outLines = new ArrayList<>(chunk.size() + 1)
                outLines.add(header)
                outLines.addAll(chunk)
                Files.write(shardFile, outLines, StandardCharsets.UTF_8)
                println "Created shard ${shardFile.toAbsolutePath()} with ${chunk.size()} row(s)"
            }
        }
    }
}
