package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.annotation.Empty;
import org.jetbrains.annotations.Nullable;

abstract class MockApplicationHelper extends BlocksmithApplication {

    @Empty
    @Nullable MockApplicationHelper instance;

    @Empty
    boolean debug = false;

}
