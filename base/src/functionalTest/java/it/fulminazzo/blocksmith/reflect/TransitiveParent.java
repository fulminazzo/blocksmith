package it.fulminazzo.blocksmith.reflect;

interface TransitiveParent {
    String PARENT_FIELD = "parent";

    default String parentMethod() {
        return PARENT_FIELD;
    }

}
