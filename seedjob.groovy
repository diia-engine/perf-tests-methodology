import hudson.model.Executor
import hudson.FilePath
import groovy.json.JsonSlurper

def repoUrl = System.getenv('GIT_REPO_URL')
if (!repoUrl) {
    throw new RuntimeException("CRITICAL ERROR: Variable GIT_REPO_URL not found in environment!")
}

FilePath workspace = Executor.currentExecutor().getCurrentWorkspace()

if (workspace == null) {
    throw new RuntimeException("CRITICAL ERROR: Unable to access the current agent's workspace!")
}

def pipelinesDirPath = 'pipelines'
def pipelinesDir = workspace.child(pipelinesDirPath)

if (!pipelinesDir.exists()) {
    throw new RuntimeException("ERROR: Directory '${pipelinesDirPath}' not found in repository! Workspace: ${workspace.getRemote()}")
}

def testDirs = pipelinesDir.listDirectories()
if (testDirs == null || testDirs.size() == 0) {
    println("Warning: Directory '${pipelinesDirPath}' found, but it is empty or does not contain .jenkinsfile files")
} else {
    testDirs.each { testDir ->
        def testName = testDir.getName()
        def pipelineFile = testDir.child('pipeline.groovy')
        def paramsFile = testDir.child('params.json')
        def parsedParams = []
        if (paramsFile.exists()) {
            def jsonContent = paramsFile.readToString()
            parsedParams = new JsonSlurper().parseText(jsonContent)
        }
        if (pipelineFile.exists()) {
            pipelineJob("perf-test-${testName}") {
                description("Automatically generated pipeline for performance testing: ${testName}")

                if (parsedParams.size() > 0) {
                    parameters {
                        parsedParams.each { p ->
                            stringParam(p.name, p.defaultValue, p.description)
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
                        scriptPath("${pipelinesDirPath}/${testName}/pipeline.groovy")
                    }
                }
            }
            println("Job successfully created/updated: perf-test-${testName}")
        } else {
            println("Skipped folder '${testName}': file 'pipeline.groovy' not found inside")
        }
    }
}
