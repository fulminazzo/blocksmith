package it.fulminazzo.blocksmith

import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.attributes.Attribute
import org.gradle.api.attributes.AttributeContainer
import org.gradle.api.attributes.Category
import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

class BlocksmithGradlePluginTest extends Specification {
    private final Project project = ProjectBuilder.builder().build()

    def 'test that resolveVersion correctly resolves version from bom'() {
        given:
        project.pluginManager.apply('java')

        and:
        project.repositories.maven {
            it.url = new File('build/resources/test/repository').toURI()
        }

        and:
        def source = prepareSource(project)

        when:
        def version = BlocksmithGradlePlugin.resolveVersion(
                project,
                source,
                project.dependencies.create('it.fulminazzo:library')
        )

        then:
        version == '1.0.0'
    }

    def 'test that resolveVersion throws if it cannot resolve version'() {
        given:
        def source = prepareSource(project)

        when:
        BlocksmithGradlePlugin.resolveVersion(
                project,
                source,
                project.dependencies.create('it.fulminazzo:library')
        )

        then:
        def e = thrown(GradleException)
        e.message ==~ /.*it.fulminazzo:library.*/
    }

    def 'test that copyAttribute copies only if value is not null'() {
        given:
        def attribute = Mock(Attribute)

        and:
        def from = Mock(AttributeContainer) {
            it.getAttribute(attribute) >> value
        }

        and:
        def to = Mock(AttributeContainer)

        when:
        BlocksmithGradlePlugin.copyAttribute(from, to, attribute)

        then:
        expected * to.attribute(attribute, value)

        where:
        value   || expected
        null    || 0
        'value' || 1
    }

    def 'test that plugin registers task only if java plugin is applied'() {
        given:
        if (applied) project.plugins.apply('java')

        when:
        project.plugins.apply('it.fulminazzo.blocksmith-gradle-plugin')
        project.extensions.getByType(BlocksmithExtension)
                .configurationSpec
                .configurationBeans
                .create('ConfigBean')

        then:
        def tasks = project.tasks.matching { it.name.contains('generateConfigBeanConfigurationBean') }
        applied ? !tasks.empty : tasks.empty

        where:
        applied << [true, false]
    }

    def 'test that plugin registers extension'() {
        given:
        project.plugins.apply('java')

        when:
        project.plugins.apply('it.fulminazzo.blocksmith-gradle-plugin')

        then:
        project.extensions.findByName('blocksmith') != null
    }

    def 'test that isPlatform returns true for #category'() {
        given:
        def attribute = Mock(Category) { name >> category }

        and:
        def attributes = Mock(AttributeContainer) {
            getAttribute(Category.CATEGORY_ATTRIBUTE) >> attribute
        }

        and:
        def moduleDependency = Mock(ModuleDependency) {
            it.attributes >> attributes
        }

        expect:
        BlocksmithGradlePluginKt.isPlatform(moduleDependency)

        where:
        category << [Category.REGULAR_PLATFORM, Category.ENFORCED_PLATFORM]
    }

    def 'test that isPlatform returns false for any other category'() {
        given:
        def attribute = Mock(Category) { name >> 'random' }

        and:
        def attributes = Mock(AttributeContainer) {
            if (attributeNotNull) getAttribute(Category.CATEGORY_ATTRIBUTE) >> attribute
        }

        and:
        def moduleDependency = Mock(ModuleDependency) {
            if (attributesNotNull) it.attributes >> attributes
        }

        expect:
        !BlocksmithGradlePluginKt.isPlatform(moduleDependency)

        where:
        attributesNotNull | attributeNotNull
        false             | false
        true              | false
        false             | true
        true              | true
    }

    def 'test that isPlatform returns false if not a module dependency'() {
        expect:
        !BlocksmithGradlePluginKt.isPlatform(Mock(Dependency))
    }

    protected static Configuration prepareSource(Project project) {
        def source = project.configurations.create('source')
        source.dependencies.addAll([
                project.dependencies.platform('it.aaa:bom:1.0.0'),
                project.dependencies.platform('it.fulminazzo:bom:1.0.0'),
                project.dependencies.create('it.fulminazzo:other:1.0.0'),
                project.dependencies.create('it.other:library:1.0.0'),
                project.dependencies.create('it.other:other:1.0.0')
        ])
        return source
    }

}
