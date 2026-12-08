package it.fulminazzo.blocksmith.conversion;

import org.jetbrains.annotations.NotNull;

record User(@NotNull String name, int age) implements Entity {

}
