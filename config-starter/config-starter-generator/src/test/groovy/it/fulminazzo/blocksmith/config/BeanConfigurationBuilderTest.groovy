package it.fulminazzo.blocksmith.config

import com.github.javaparser.StaticJavaParser
import com.github.javaparser.ast.NodeList
import com.github.javaparser.ast.body.BodyDeclaration
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration
import com.github.javaparser.ast.body.FieldDeclaration
import com.github.javaparser.ast.body.MethodDeclaration
import com.github.javaparser.ast.body.VariableDeclarator
import com.github.javaparser.ast.expr.DoubleLiteralExpr
import com.github.javaparser.ast.expr.Expression
import com.github.javaparser.ast.expr.MethodCallExpr
import com.github.javaparser.ast.expr.NameExpr
import it.fulminazzo.blocksmith.reflect.Reflect
import spock.lang.Specification

class BeanConfigurationBuilderTest extends Specification {
    private BeanConfigurationBuilder builder

    void setup() {
        builder = new BeanConfigurationBuilder([:], new ClassOrInterfaceDeclaration(), [:])
    }

    def 'test that parseVersion of version class field updates initializer'() {
        given:
        def f = new FieldDeclaration().setPublic(true).setStatic(false)
        f.addVariable(new VariableDeclarator()
                .setName(ConfigVersion.PROPERTY_NAME)
                .setType(ConfigVersion)
                .setInitializer(new MethodCallExpr(
                        new NameExpr(ConfigVersion.simpleName),
                        'of',
                        new NodeList<>(new DoubleLiteralExpr('1.0'))
                ))
        )
        builder.fields['version'] = f

        when:
        builder.parseVersion(2)

        then:
        def field = builder.fields['version']
        field != null
        field.toString().replace('\r\n', '\n') == '//TODO: auto-updated, handle migrations manually\n' +
                'public static ConfigVersion version = ConfigVersion.of(2.0);'
    }

    def 'test that parseVersion of non-version class field overrides existing'() {
        given:
        def f = new FieldDeclaration().setPublic(true).setStatic(false)
        f.addVariable(new VariableDeclarator()
                .setName(ConfigVersion.PROPERTY_NAME)
                .setType(double)
                .setInitializer(new DoubleLiteralExpr(1.0))
        )
        builder.fields['version'] = f

        when:
        builder.parseVersion(2)

        then:
        def field = builder.fields['version']
        field != null
        field.toString().replace('\r\n', '\n') == '//TODO: auto-generated, handle migrations manually\n' +
                'public static ConfigVersion version = ConfigVersion.of(2.0);'
    }

    def 'test that initialization correctly adds nested classes (not interfaces), methods and fields'() {
        given:
        def classDeclaration = new ClassOrInterfaceDeclaration()
        def field = classDeclaration.addField('String', 'string')
        def method = classDeclaration.addMethod('getString')
        def nested = new ClassOrInterfaceDeclaration().setName('NestedClass')
        classDeclaration.addMember(nested)
        classDeclaration.addMember(new ClassOrInterfaceDeclaration().setInterface(true).setName('NestedInterface'))

        when:
        def builder = new BeanConfigurationBuilder([:], classDeclaration, [:])

        then:
        builder.nestedClasses['NestedClass'] == nested
        builder.nestedClasses['NestedInterface'] == null
        builder.fields['string'] == field
        builder.methods['getString'] == method
    }

    def 'test that parseNestedConfig of existing field and getter correctly updates nodes and nested class'() {
        given:
        def key = new CommentKey('nested', ['Updated comment'])
        def data = [(new CommentKey('value', [])) : 1]

        and:
        def f = new FieldDeclaration()
                .setPublic(true)
                .setAllTypes(StaticJavaParser.parseType('OldType'))
                .addSingleMemberAnnotation('Annotation', 'true')
        builder.fields['nested'] = f

        and:
        def existingGetter = new MethodDeclaration()
                .setName('getNested')
                .setProtected(true)
                .setFinal(true)
                .setType(StaticJavaParser.parseType('OldType'))
        existingGetter.createBody().addStatement(
                StaticJavaParser.parseStatement('throw new UnsupportedOperationException();')
        )
        builder.methods['getNested'] = existingGetter

        and:
        def existingSetter = new MethodDeclaration()
                .setName('setNested')
                .setPrivate(true)
                .setAbstract(true)
                .setType(StaticJavaParser.parseType('String'))
        existingSetter.addParameter('OldType', 'oldParam')
        existingSetter.createBody().addStatement(
                StaticJavaParser.parseStatement('throw new UnsupportedOperationException();')
        )
        builder.methods['setNested'] = existingSetter

        and:
        def existingNestedClass = new ClassOrInterfaceDeclaration()
                .setName('Nested')
                .setPublic(true)
                .setStatic(true)
        builder.nestedClasses['Nested'] = existingNestedClass

        when:
        builder.parseNestedConfig(key, data)

        then:
        def field = builder.fields['nested']
        field != null
        field.toString().replace('\r\n', '\n') == '@Annotation(true)\n' +
                '@Comment("Updated comment")\n' +
                'public Nested nested = new Nested();'

        and:
        def getter = builder.methods['getNested']
        getter != null
        getter.toString().replace('\r\n', '\n') == 'protected final Nested getNested() {\n' +
                '    throw new UnsupportedOperationException();\n' +
                '}'

        and:
        def setter = builder.methods['setNested']
        setter != null
        setter.toString().replace('\r\n', '\n') == 'private void setNested(final Nested nested) {\n' +
                '    throw new UnsupportedOperationException();\n' +
                '}'

        and:
        builder.nestedClasses['Nested'].is(existingNestedClass)

        and:
        existingNestedClass.fields.any { it.getVariable(0).nameAsString == 'value' }
    }

    def 'test that parseNestedConfig of non-existing field and getter correctly creates nodes and nested class'() {
        given:
        def key = new CommentKey('nested', ['Nested config'])
        def data = [(new CommentKey('value', [])) : 1]

        when:
        builder.parseNestedConfig(key, data)

        then:
        def field = builder.fields['nested']
        field != null
        field.toString().replace('\r\n', '\n') == '@Comment("Nested config")\n' +
                'private Nested nested = new Nested();'

        and:
        def getter = builder.methods['getNested']
        getter != null
        getter.toString().replace('\r\n', '\n') == 'public Nested getNested() {' +
                '\n    return nested;\n' +
                '}'

        and:
        def setter = builder.methods['setNested']
        setter != null
        setter.toString().replace('\r\n', '\n') == 'public void setNested(final Nested nested) {' +
                '\n    this.nested = nested;\n' +
                '}'

        and:
        def nestedClass = builder.nestedClasses['Nested']
        nestedClass != null
        nestedClass.nameAsString == 'Nested'
        nestedClass.public
        nestedClass.static
        builder.root.members.contains(nestedClass)

        and:
        nestedClass.fields.any { it.getVariable(0).nameAsString == 'value' }
    }

    def 'test that parseProperty of existing field and getter correctly updates nodes'() {
        given:
        def key = new CommentKey('object', ['Hello, world!'])

        and:
        def f = new FieldDeclaration()
                .setPublic(true)
                .setAllTypes(StaticJavaParser.parseType('double'))
                .addSingleMemberAnnotation('Annotation', 'true')
        builder.fields['object'] = f
        def method = new MethodDeclaration()
                .setName('getObject')
                .setProtected(true)
                .setFinal(true)
                .setType(StaticJavaParser.parseType('double'))
        method.createBody().addStatement(
                StaticJavaParser.parseStatement('throw new UnsupportedOperationException();')
        )
        builder.methods['getObject'] = method
        method = new MethodDeclaration()
                .setName('setObject')
                .setPrivate(true)
                .setAbstract(true)
                .setType(StaticJavaParser.parseType('String'))
        method.addParameter('String', 'value')
        method.createBody().addStatement(
                StaticJavaParser.parseStatement('throw new UnsupportedOperationException();')
        )
        builder.methods['setObject'] = method

        when:
        builder.parseProperty(key, value)

        then:
        def field = builder.fields['object']
        field != null
        field.toString().replace('\r\n', '\n') == '@Annotation(true)\n' +
                '@Comment("Hello, world!")\n' +
                "public $type object = ${builder.getInitializer(value)};"

        and:
        def getter = builder.methods['getObject']
        getter != null
        getter.toString().replace('\r\n', '\n') == "protected final $type getObject() {\n" +
                '    throw new UnsupportedOperationException();\n' +
                '}'

        and:
        def setter = builder.methods['setObject']
        setter != null
        setter.toString().replace('\r\n', '\n') == "private void setObject(final $type object) {\n" +
                '    throw new UnsupportedOperationException();\n' +
                '}'

        where:
        value                                                 | type
        null                                                  | 'Object'
        10                                                    | 'Integer'
        3.14f                                                 | 'Double'
        'Goodbye, mars!'                                      | 'String'
        ['Goodbye', null, 'mars']                             | 'List<String>'
        ['Goodbye', 1]                                        | 'List<Object>'
        ['Goodbye', 'mars'].toSet()                           | 'Set<String>'
        [['Hello', 'world'], ['Goodbye', 'mars!']]            | 'List<ArrayList<String>>'
        new PriorityQueue<>(Arrays.asList('Hello', 'world!')) | 'PriorityQueue<String>'
    }

    def 'test that parseProperty of non-existing field and getter correctly creates nodes'() {
        given:
        def key = new CommentKey('object', ['Hello, world!'])

        when:
        builder.parseProperty(key, value)

        then:
        def field = builder.fields['object']
        field != null
        field.toString().replace('\r\n', '\n') == '@Comment("Hello, world!")\n' +
                "private $type object = ${builder.getInitializer(value)};"

        and:
        def getter = builder.methods['getObject']
        getter != null
        getter.toString().replace('\r\n', '\n') == "public $type getObject() {\n" +
                '    return object;\n' +
                '}'

        and:
        def setter = builder.methods['setObject']
        setter != null
        setter.toString().replace('\r\n', '\n') == "public void setObject(final $type object) {\n" +
                '    this.object = object;\n' +
                '}'

        where:
        value                                                 | type
        null                                                  | 'Object'
        10                                                    | 'Integer'
        3.14f                                                 | 'Double'
        'Goodbye, mars!'                                      | 'String'
        ['Goodbye', null, 'mars']                             | 'List<String>'
        ['Goodbye', 1]                                        | 'List<Object>'
        ['Goodbye', 'mars'].toSet()                           | 'Set<String>'
        [['Hello', 'world'], ['Goodbye', 'mars!']]            | 'List<ArrayList<String>>'
        new PriorityQueue<>(Arrays.asList('Hello', 'world!')) | 'PriorityQueue<String>'
    }

    def 'test that convertComments correctly converts #key'() {
        when:
        builder.convertComments(key, field)

        and:
        def annotation = field.getAnnotationByClass(Comment)
                .map { it.asSingleMemberAnnotationExpr() }

        then:
        if (expected instanceof String) {
            assert annotation.present
            assert annotation.get().toString() == expected
        } else assert annotation.empty

        where:
        key                                        | field                  || expected
        new CommentKey('key', [])                  | new FieldDeclaration() || null
        new CommentKey('key', ['Hello, world!'])   | new FieldDeclaration() || '@Comment("Hello, world!")'
        new CommentKey('key', ['Hello', 'world!']) | new FieldDeclaration() || '@Comment({ "Hello", "world!" })'
        new CommentKey('key', [])                  | new FieldDeclaration().addSingleMemberAnnotation(Comment, '"Goodbye, mars!"')
                                                                            || null
        new CommentKey('key', ['Hello, world!'])   | new FieldDeclaration().addSingleMemberAnnotation(Comment, '"Goodbye, mars!"')
                                                                            || '@Comment("Hello, world!")'
        new CommentKey('key', ['Hello', 'world!']) | new FieldDeclaration().addSingleMemberAnnotation(Comment, '"Goodbye, mars!"')
                                                                            || '@Comment({ "Hello", "world!" })'
    }

    def 'test that getInitializer of collection #collection returns #expected and adds #imports'() {
        when:
        def actual = builder.getInitializer(collection)

        then:
        actual == expected

        and:
        builder.imports.containsKey(Arrays.canonicalName)

        and:
        imports.forEach {
            assert builder.imports.containsKey(it.canonicalName)
        }

        where:
        collection                           || expected                                   | imports
        new ArrayList<>([1, 2, 3])           || 'new ArrayList<>(Arrays.asList(1, 2, 3))'  | [ArrayList]
        new LinkedList<>([1, 2, 3])          || 'new LinkedList<>(Arrays.asList(1, 2, 3))' | [LinkedList]
        new HashSet<>([1, 2, 3])             || 'new HashSet<>(Arrays.asList(1, 2, 3))'    | [HashSet]
        new TreeSet<>([1, 2, 3])             || 'new TreeSet<>(Arrays.asList(1, 2, 3))'    | [TreeSet]
        new ArrayList<>([
                new LinkedList<>([1, 2, 3]),
                new HashSet<>([4, 5, 6])
        ])                                   || 'new ArrayList<>(Arrays.asList(' +
                'new LinkedList<>(Arrays.asList(1, 2, 3)), ' +
                'new HashSet<>(Arrays.asList(4, 5, 6))' +
                '))'                                                                       | [ArrayList, LinkedList, HashSet]
    }

    def 'test that getInitializer of #object returns #expected and adds no import'() {
        when:
        def actual = builder.getInitializer(object)

        then:
        actual == expected

        and:
        Reflect.on(builder.imports).invoke('isEmpty')

        where:
        object                                       || expected
        null                                         || 'null'
        1 as byte                                    || '1'
        1 as Byte                                    || '1'
        1 as short                                   || '1'
        1 as Short                                   || '1'
        1                                            || '1'
        1 as Integer                                 || '1'
        1L                                           || '1'
        1 as Long                                    || '1'
        1.0f                                         || '1.0'
        1 as Float                                   || '1.0'
        1.0                                          || '1.0'
        1 as Double                                  || '1.0'
        'a' as char                                  || '\'a\''
        'a' as Character                             || '\'a\''
        'Hello, world!'                              || '"Hello, world!"'
        'Hello, "world"!'                            || '"Hello, \\"world\\"!"'
        'Hello, \"world\"!'                          || '"Hello, \\"world\\"!"'
        'Hello, \"world\"!'                          || '"Hello, \\"world\\"!"'
        ['Hello', 'world'].toArray(new String[2])    || 'new String[]{"Hello", "world"}'
        new String[0]                                || 'new String[0]'
        new String[0][0]                             || 'new String[0][0]'
        new String[][]{new String[0], new String[0]} || 'new String[][]{new String[0], new String[0]}'
    }

    def 'test that getMemberPriority of #type returns #expected'() {
        given:
        def member = Mock(type)

        expect:
        BeanConfigurationBuilder.getMemberPriority(member) == expected

        where:
        type                        || expected
        FieldDeclaration            || 1
        MethodDeclaration           || 2
        ClassOrInterfaceDeclaration || 3
        BodyDeclaration             || 4
    }

    def 'test that isValidVersionInitializer does not throw if method call name matches but arguments are #arguments'() {
        given:
        def expression = Mock(MethodCallExpr)
        expression.scope >> {
            def scope = Mock(NameExpr)
            scope.nameExpr >> true
            scope.asNameExpr() >> scope
            scope.nameAsString >> Object.simpleName
            return Optional.of(scope)
        }

        and:
        expression.nameAsString >> 'of'

        and:
        expression.arguments >> new NodeList<>([Mock(Expression)] * arguments)

        expect:
        !BeanConfigurationBuilder.isValidVersionInitializer(Object, expression)

        where:
        arguments << [0, 2, 4]
    }

    def 'test that isValidVersionInitializer does not throw if method call name is not of'() {
        given:
        def expression = Mock(MethodCallExpr)
        expression.scope >> {
            def scope = Mock(NameExpr)
            scope.nameExpr >> true
            scope.asNameExpr() >> scope
            scope.nameAsString >> Object.simpleName
            return Optional.of(scope)
        }

        and:
        expression.nameAsString >> 'somethingElse'

        expect:
        !BeanConfigurationBuilder.isValidVersionInitializer(Object, expression)
    }

    def 'test that isValidVersionInitializer does not throw if scope name is #name'() {
        given:
        def expression = Mock(MethodCallExpr)
        expression.scope >> {
            def scope = Mock(NameExpr)
            scope.nameExpr >> (name != null)
            scope.asNameExpr() >> scope
            scope.nameAsString >> name
            return Optional.of(scope)
        }

        expect:
        !BeanConfigurationBuilder.isValidVersionInitializer(Object, expression)

        where:
        name << [null, 'Mock']
    }

    def 'test that isValidVersionInitializer does not throw if scope is missing'() {
        given:
        def expression = Mock(MethodCallExpr)
        expression.scope >> Optional.empty()

        expect:
        !BeanConfigurationBuilder.isValidVersionInitializer(Object, expression)
    }

}
