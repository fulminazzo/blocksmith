package it.fulminazzo.blocksmith.application

import it.fulminazzo.blocksmith.application.banner.Banner
import it.fulminazzo.blocksmith.application.plugin.PluginPlatform
import spock.lang.Specification

import javax.annotation.processing.*
import javax.lang.model.element.Element
import javax.lang.model.element.ElementKind
import javax.lang.model.element.Name
import javax.lang.model.element.TypeElement
import javax.tools.Diagnostic
import javax.tools.JavaFileObject

class BlocksmithApplicationProcessorTest extends Specification {
    private final BlocksmithApplicationProcessor processor = new BlocksmithApplicationProcessor()

    def 'test that generateApplicationMetadata returns correct values'() {
        given:
        def projectGroup = 'it.fulminazzo'
        def projectName = 'test_plugin'
        def projectVersion = '1.0.0'
        def mainClass = JavaClass.fromString('it.fulminazzo.TestPlugin')

        and:
        processor.projectGroup = projectGroup
        processor.projectName = projectName
        processor.projectVersion = projectVersion

        and:
        def typeElement = Mock(TypeElement) {
            getAnnotation(BlocksmithApplication) >> Stub(BlocksmithApplication) {
                it.name() >> name
                it.version() >> version
                it.description() >> description
                it.authors() >> authors
                it.website() >> website
                it.dependencies() >> depedencies
                it.optionalDependencies() >> optionalDependencies
            }
            qualifiedName >> Mock(Name) {
                it.toString() >> mainClass.toString()
            }
        }

        when:
        def metadata = processor.generateApplicationMetadata(typeElement)

        then:
        with(metadata) {
            it.name == (name.empty ? projectName : name)
            it.version == (version.empty ? projectVersion : version)
            it.description == (description.empty ? null : description)
            it.authors.toList() == (authors.empty ? [projectGroup] : authors)
            it.website == (website.empty ? null : website)
            it.dependencies.toList() == depedencies
            it.optionalDependencies.toList() == optionalDependencies

            it.mainClass == mainClass
        }

        where:
        name         | version | description      | authors        | website                 | depedencies    | optionalDependencies
        ''           | ''      | ''               | []             | ''                      | []             | []
        'TestPlugin' | '1.0'   | 'My test plugin' | ['Fulminazzo'] | 'https://fulminazzo.it' | ['Blocksmith'] | ['YAGL']
    }

    def 'test that init fails with #projectGroup, #projectName, #projectVersion'() {
        given:
        def messager = Mock(Messager)
        def environment = Mock(ProcessingEnvironment) {
            it.options >> [
                    (BlocksmithApplicationProcessor.PROJECT_GROUP)   : projectGroup,
                    (BlocksmithApplicationProcessor.PROJECT_NAME)    : projectName,
                    (BlocksmithApplicationProcessor.PROJECT_VERSION) : projectVersion
            ]
            it.messager >> messager
        }

        when:
        processor.init(environment)

        then:
        !processor.valid

        and:
        1 * messager.printMessage(Diagnostic.Kind.ERROR) { it ==~ /.*${expectedRequiredOption}.*/ }

        where:
        projectGroup | projectName  | projectVersion || expectedRequiredOption
        null         | null         | null           || BlocksmithApplicationProcessor.PROJECT_GROUP
        null         | 'TestPlugin' | null           || BlocksmithApplicationProcessor.PROJECT_GROUP
        null         | null         | '1.0'          || BlocksmithApplicationProcessor.PROJECT_GROUP
        null         | 'TestPlugin' | '1.0'          || BlocksmithApplicationProcessor.PROJECT_GROUP
        'TestGroup'  | null         | null           || BlocksmithApplicationProcessor.PROJECT_NAME
        'TestGroup'  | null         | '1.0'          || BlocksmithApplicationProcessor.PROJECT_NAME
        'TestGroup'  | 'TestPlugin' | null           || BlocksmithApplicationProcessor.PROJECT_VERSION
    }

    def 'test that init with #platforms sets #expected as required platforms'() {
        given:
        def environment = Mock(ProcessingEnvironment) {
            it.options >> [
                    (BlocksmithApplicationProcessor.PROJECT_GROUP)   : '',
                    (BlocksmithApplicationProcessor.PROJECT_NAME)    : '',
                    (BlocksmithApplicationProcessor.PROJECT_VERSION) : '',
                    (BlocksmithApplicationProcessor.PLATFORMS_PATH)  : platforms
            ]
            it.messager >> Mock(Messager)
        }

        when:
        processor.init(environment)

        then:
        processor.valid

        and:
        processor.requestedPlatforms.toList().sort() == expected.sort()

        where:
        platforms                                     || expected
        'bukkit'                                      || [PluginPlatform.BUKKIT]
        'bungeecord'                                  || [PluginPlatform.BUNGEECORD]
        'velocity'                                    || [PluginPlatform.VELOCITY]
        'folia'                                       || [PluginPlatform.FOLIA]
        'bukkit,bungeecord'                           || [PluginPlatform.BUKKIT, PluginPlatform.BUNGEECORD]
        'BUKKIT, BUNGEECORD, VELOCITY'                || [PluginPlatform.BUKKIT, PluginPlatform.BUNGEECORD, PluginPlatform.VELOCITY]
        'Folia, Bungeecord, Velocity'                 || [PluginPlatform.FOLIA, PluginPlatform.BUNGEECORD, PluginPlatform.VELOCITY]
        'Bukkit, Folia, Bungeecord, Velocity, Bukkit' || [PluginPlatform.FOLIA, PluginPlatform.BUNGEECORD, PluginPlatform.VELOCITY]
    }

    def 'test that init fails with unrecognized platform'() {
        given:
        def invalidPlatform = 'SuperSpigot'

        and:
        def messager = Mock(Messager)
        def environment = Mock(ProcessingEnvironment) {
            it.options >> [
                    (BlocksmithApplicationProcessor.PROJECT_GROUP)   : '',
                    (BlocksmithApplicationProcessor.PROJECT_NAME)    : '',
                    (BlocksmithApplicationProcessor.PROJECT_VERSION) : '',
                    (BlocksmithApplicationProcessor.PLATFORMS_PATH)  : invalidPlatform
            ]
            it.messager >> messager
        }

        when:
        processor.init(environment)

        then:
        !processor.valid

        and:
        1 * messager.printMessage(Diagnostic.Kind.ERROR) { it ==~ /.*${invalidPlatform}.*/ }
    }

    def 'test that process does not run if processor is set to invalid'() {
        given:
        processor.valid = false

        expect:
        !processor.process([] as Set, Mock(RoundEnvironment))
    }

    def 'test that process fails if more than one element is annotated'() {
        given:
        def environment = processingEnv

        and:
        processor.init(environment)

        when:
        def result = processor.process([] as Set, Mock(RoundEnvironment) {
            it.getElementsAnnotatedWith(BlocksmithApplication) >> (
                    [Mock(TypeElement), Mock(TypeElement), Mock(TypeElement)] as Set
            )
        })

        then:
        !result

        and:
        3 * environment.messager.printMessage(
                Diagnostic.Kind.ERROR,
                { it ==~ /.*single.*${BlocksmithApplication.name}.*/ },
                _ as Element
        )
    }

    def 'test that process does nothing if no element is annotated'() {
        when:
        def result = processor.process([] as Set, Mock(RoundEnvironment) {
            it.getElementsAnnotatedWith(BlocksmithApplication) >> ([] as Set)
        })

        then:
        result
    }

    def 'test that process fails if the element is not a class'() {
        given:
        def environment = processingEnv

        and:
        processor.init(environment)

        and:
        def element = Mock(TypeElement) {
            it.kind >> ElementKind.INTERFACE
        }

        when:
        def result = processor.process([] as Set, Mock(RoundEnvironment) {
            it.getElementsAnnotatedWith(BlocksmithApplication) >> ([element] as Set)
        })

        then:
        !result

        and:
        1 * environment.messager.printMessage(
                Diagnostic.Kind.ERROR,
                { it ==~ /.*${BlocksmithApplication.name}.*/ },
                element
        )
    }

    def 'test that process fails with message if an error occurs while generating main class'() {
        given:
        def mockException = new IOException('Could not create main class file')

        and:
        def environment = processingEnv
        environment.filer >> Mock(Filer) {
            it.createSourceFile(_, _) >> Mock(JavaFileObject) {
                it.openWriter() >> {
                    throw mockException
                }
            }
        }

        and:
        processor.init(environment)

        and:
        def element = Mock(TypeElement) {
            it.kind >> ElementKind.CLASS
            it.getAnnotation(BlocksmithApplication) >> Stub(BlocksmithApplication) {
                it.name() >> 'TestPlugin'
                it.version() >> '1.0'
                it.description() >> ''
                it.authors() >> []
                it.website() >> ''
                it.dependencies() >> []
                it.optionalDependencies() >> []
            }
            it.qualifiedName >> Mock(Name) {
                it.toString() >> 'it.fulminazzo.TestPlugin'
            }
            it.enclosedElements >> []
            it.getAnnotationsByType(Banner) >> ([] as Banner[])
        }

        when:
        def result = processor.process([] as Set, Mock(RoundEnvironment) {
            it.getElementsAnnotatedWith(BlocksmithApplication) >> ([element] as Set)
        })

        then:
        !result

        and:
        1 * environment.messager.printMessage(
                Diagnostic.Kind.ERROR,
                { it ==~ /.*${mockException.message}*/ },
                element
        )
    }

    def 'test that process fails with message if an error occurs while generating plugin class'() {
        given:
        def mockException = new IOException('Could not create plugin class file')

        and:
        def environment = processingEnv
        environment.filer >> Mock(Filer) {
            it.createResource(_, _, _, _) >> { throw new FilerException('Skip descriptor creation') }
            it.createSourceFile(_, _) >> { a ->
                if (a[0].endsWith('Impl')) throw new FilerException('Skip main class creation')
                else return Mock(JavaFileObject) {
                    it.openWriter() >> {
                        throw mockException
                    }
                }
            }
        }

        and:
        processor.init(environment)
        processor.requestedPlatforms.add(PluginPlatform.BUKKIT)

        and:
        def element = Mock(TypeElement) {
            it.kind >> ElementKind.CLASS
            it.getAnnotation(BlocksmithApplication) >> Stub(BlocksmithApplication) {
                it.name() >> 'TestPlugin'
                it.version() >> '1.0'
                it.description() >> ''
                it.authors() >> []
                it.website() >> ''
                it.dependencies() >> []
                it.optionalDependencies() >> []
            }
            it.qualifiedName >> Mock(Name) {
                it.toString() >> 'it.fulminazzo.TestPlugin'
            }
            it.enclosedElements >> []
            it.getAnnotationsByType(Banner) >> ([] as Banner[])
        }

        when:
        def result = processor.process([] as Set, Mock(RoundEnvironment) {
            it.getElementsAnnotatedWith(BlocksmithApplication) >> ([element] as Set)
        })

        then:
        !result

        and:
        1 * environment.messager.printMessage(
                Diagnostic.Kind.ERROR,
                { it ==~ /.*${mockException.message}*/ },
                element
        )
    }

    ProcessingEnvironment getProcessingEnv() {
        return Mock(ProcessingEnvironment) {
            it.options >> [
                    (BlocksmithApplicationProcessor.PROJECT_GROUP)   : 'it.fulminazzo',
                    (BlocksmithApplicationProcessor.PROJECT_NAME)    : 'TestPlugin',
                    (BlocksmithApplicationProcessor.PROJECT_VERSION) : '1.0'
            ]
            it.messager >> Mock(Messager)
        }
    }

}
