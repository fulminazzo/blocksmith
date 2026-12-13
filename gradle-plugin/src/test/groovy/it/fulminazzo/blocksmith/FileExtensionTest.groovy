package it.fulminazzo.blocksmith

import spock.lang.Specification

class FileExtensionTest extends Specification {
    private static final BASE_FOLDER = 'build/resources/test/file_extension'
    private static final PACKAGE_PATH = 'it/fulminazzo/blocksmith'

    void setup() {
        new File(BASE_FOLDER, "no_files/$PACKAGE_PATH").mkdirs()
        new File(BASE_FOLDER, "multiple_packages/$PACKAGE_PATH/package1").mkdirs()
        new File(BASE_FOLDER, "multiple_packages/$PACKAGE_PATH/package2").mkdirs()
        def sourceFile = new File(BASE_FOLDER, "source_file/$PACKAGE_PATH/Main.java")
        sourceFile.parentFile.mkdirs()
        sourceFile << 'class Main {}'
    }

    def 'test that findMainPackagePath of #path returns correct value'() {
        given:
        def file = new File(BASE_FOLDER, path)

        when:
        def result = FileExtensionKt.findMainPackagePath(file)

        then:
        result.toString() == PACKAGE_PATH

        where:
        path << ['multiple_packages', 'no_files', 'source_file']
    }

    def 'test that removeSuffix of #suffix returns #expected'() {
        given:
        def file = new File(BASE_FOLDER, '/it/fulminazzo/blocksmith/Test.java')

        when:
        def result = FileExtensionKt.removeSuffix(file, suffix)

        then:
        result.path == expected

        where:
        suffix                                 || expected
        'Test.java'                            || "$BASE_FOLDER/it/fulminazzo/blocksmith"
        '/Test.java'                           || "$BASE_FOLDER/it/fulminazzo/blocksmith"
        '\\Test.java'                          || "$BASE_FOLDER/it/fulminazzo/blocksmith"
        'it/fulminazzo/blocksmith/Test.java'   || BASE_FOLDER
        '/it/fulminazzo/blocksmith/Test.java'  || BASE_FOLDER
        '\\it/fulminazzo/blocksmith/Test.java' || BASE_FOLDER
    }

    def 'test that removeSuffix throws if it does not end with suffix'() {
        given:
        def file = new File('build/resources/test/it/fulminazzo/blocksmith/Test.java')

        when:
        FileExtensionKt.removeSuffix(file, 'suffix')

        then:
        thrown(IllegalArgumentException)
    }

}
