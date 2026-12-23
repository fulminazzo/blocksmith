package it.fulminazzo.blocksmith.structure.expiring

class LazyExpiringMapTest extends ExpiringMapContractTest {

    @Override
    protected ExpiringMap<String, String> createMap() {
        return new LazyExpiringMap<>()
    }

}
