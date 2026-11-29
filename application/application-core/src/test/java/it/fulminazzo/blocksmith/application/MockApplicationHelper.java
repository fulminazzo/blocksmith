package it.fulminazzo.blocksmith.application;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.fulminazzo.blocksmith.application.annotation.Empty;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("unused")
abstract class MockApplicationHelper extends BlocksmithApplication {

    @Empty
    @Nullable MockApplicationHelper instance;

    @Empty
    @SuppressFBWarnings("URF_UNREAD_FIELD")
    boolean debug = false;

}
