package it.fulminazzo.blocksmith.application

import spock.lang.Specification

class ApplicationErrorDisplayerTest extends Specification {

    def 'test that describe of #exception returns #expected'() {
        expect:
        ApplicationErrorDisplayer.describe(exception) == expected

        where:
        expected                                                                                           || exception
        "${Exception.simpleName}"                                                                          || new Exception()
        "${Exception.simpleName}"                                                                          || new Exception('')
        "${Exception.simpleName}: exception"                                                               || new Exception('exception')
        "${IOException.simpleName}: ${Exception.name}"                                                     || new IOException(new Exception())
        "${IOException.simpleName}: IO exception" +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}${Exception.simpleName}: exception"           || new IOException('IO exception', new Exception('exception'))
        "${Exception.name}"                                                                                || new ApplicationException(new Exception())
        "${Exception.name}: exception"                                                                     || new ApplicationException(new Exception('exception'))
        "${IOException.name}: ${Exception.name}"                                                           || new ApplicationException(new IOException(new Exception()))
        "${IOException.name}: IO exception" +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}${Exception.simpleName}: exception"           || new ApplicationException(new IOException('IO exception', new Exception('exception')))
        'Application exception' +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}${Exception.simpleName}"                      || new ApplicationException(new Exception(), 'Application exception')
        'Application exception' +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}${Exception.simpleName}: exception"           || new ApplicationException(new Exception('exception'), 'Application exception')
        'Application exception' +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}${IOException.simpleName}: ${Exception.name}" || new ApplicationException(new IOException(new Exception()), 'Application exception')
        'Application exception' +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}${IOException.simpleName}: IO exception" +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}${Exception.simpleName}: exception"           || new ApplicationException(new IOException('IO exception', new Exception('exception')), 'Application exception')
        'Application exception' +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}Exception: Exception1" +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}Exception: Exception2" +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}Exception: Exception3" +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}Exception: Exception4" +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}Exception: Exception5" +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}Exception: Exception6" +
                "${ApplicationErrorDisplayer.CAUSE_SEPARATOR}Exception: Exception7"                        || new ApplicationException(
                new Exception('Exception1', new Exception('Exception2', new Exception('Exception3', new Exception('Exception4',
                        new Exception('Exception5', new Exception('Exception6', new Exception('Exception7', new Exception('Exception 8')))))))), 'Application exception')
    }

}
