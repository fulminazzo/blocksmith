package it.fulminazzo.blocksmith

import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.attributes.AttributeContainer
import org.gradle.api.attributes.Category
import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

class BlocksmithGradlePluginTest extends Specification {

    def 'test that plugin registers task only if java plugin is applied'() {
        given:
        def project = ProjectBuilder.builder().build()

        and:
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
        def project = ProjectBuilder.builder().build()

        and:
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

}
