package it.fulminazzo.blocksmith.reflect;

interface TransitiveChild extends TransitiveParent {
    String CHILD_FIELD = "child";

    default String childMethod() {
        return CHILD_FIELD;
    }

}
