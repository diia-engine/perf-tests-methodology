package generators.users

import generators.AbstractDataGenerator
import utils.Person
import utils.Utils

import java.util.concurrent.ThreadLocalRandom

class MockUsersOfficerGenerator extends AbstractDataGenerator {
    static void main(String[] args) {
        def recordsProp = System.getProperty('perf.recordsCount')
        int recordsToGenerate = recordsProp ? recordsProp.toInteger() : 10
        new MockUsersOfficerGenerator().generate(recordsToGenerate)
    }

    @Override
    String getFileName() {
        return Utils.getProperty('mockUsersCsvFileName', String)
    }

    @Override
    String getCsvHeader() {
        return 'user_name,full_name,edrpou,drfo'
    }

    @Override
    String generateRow(int index) {
        String userName = "perf-test-officer-${index}"

        Person randomPerson = Utils.getRandomPerson()
        String lastName = randomPerson.lastName
        String firstName = randomPerson.firstName
        String secondName = randomPerson.secondName
        String fullName = [lastName, firstName, secondName].join(' ')
        String edrpou = ThreadLocalRandom.current().nextInt(11111111, 99999999).toString()
        String drfo = ThreadLocalRandom.current().nextLong(1111111111, 9999999999).toString()

        return "${userName},${fullName},${edrpou},${drfo}"
    }

    @Override
    void postGenerateTask() {
        def srcDir = Utils.getProperty('testDataDir', String)
        def source = Utils.getOutputFile(srcDir, getFileName()).toPath()
        def outDir = Utils.getProperty('deployTemplatesDir', String)
        def mockUsersTarGzFileName = Utils.getProperty('mockUsersTarGzFileName', String)
        def output = Utils.getOutputFile(outDir, mockUsersTarGzFileName).toPath()
        Utils.createTarGz(source, output)
    }
}
