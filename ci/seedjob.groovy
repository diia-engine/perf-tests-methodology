import hudson.model.Executor
import hudson.FilePath
import groovy.json.JsonSlurper

def configContent = readFileFromWorkspace('gradle.properties')
def properties = new Properties()
properties.load(new StringReader(configContent))

def repoUrl = getProp(properties, 'gitRepoUrl')
if (!repoUrl) {
    throw new RuntimeException("CRITICAL ERROR: Variable GIT_REPO_URL not found in environment!")
}

FilePath workspace = Executor.currentExecutor().getCurrentWorkspace()

if (workspace == null) {
    throw new RuntimeException("CRITICAL ERROR: Unable to access the current agent's workspace!")
}

def pipelinesDirPath = getProp(properties, 'pipelinesDirPath')
def pipelinesDir = workspace.child(pipelinesDirPath)

if (!pipelinesDir.exists()) {
    throw new RuntimeException("ERROR: Directory '${pipelinesDirPath}' not found in repository! Workspace: ${workspace.getRemote()}")
}

def pipelineFileName = getProp(properties, 'pipelineFileName')
def paramsFileName = getProp(properties, 'paramsFileName')

def testDirs = pipelinesDir.listDirectories()
if (testDirs == null || testDirs.size() == 0) {
    println("Warning: Directory '${pipelinesDirPath}' found, but it is empty")
} else {
    testDirs.each { testDir ->
        def testName = testDir.getName()
        def pipelineFile = testDir.child(pipelineFileName)
        def paramsFile = testDir.child(paramsFileName)
        List parsedParams = []
        if (paramsFile.exists()) {
            def jsonContent = paramsFile.readToString()
            parsedParams = new JsonSlurper().parseText(jsonContent) as List
        }
        if (pipelineFile.exists()) {
            pipelineJob("perf-test-${testName}") {
                description("Automatically generated pipeline for performance testing: ${testName}")

                if (parsedParams.size() > 0) {
                    parameters {
                        parsedParams.each { param ->
                            stringParam(param.name, param.defaultValue, param.description)
                        }
                    }
                }

                definition {
                    cpsScm {
                        scm {
                            git {
                                remote {
                                    url(repoUrl)
                                    credentials('github-ssh-key')
                                }
                                branches('main')
                            }
                        }
                        scriptPath("$pipelinesDirPath/$testName/$pipelineFileName")
                    }
                }
            }
            println("Job successfully created/updated: perf-test-${testName}")
        } else {
            println("Skipped folder '${testName}': file '$pipelineFileName' not found inside")
        }
    }
}

static String getProp(Properties props, String propName) {
    def value = props.getProperty(propName)
    if (!value) {
        throw new RuntimeException("CRITICAL ERROR: Variable $propName not found in config!")
    }
    return value
}