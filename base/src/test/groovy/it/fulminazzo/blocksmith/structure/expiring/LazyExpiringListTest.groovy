package it.fulminazzo.blocksmith.structure.expiring

class LazyExpiringListTest extends ExpiringListContractTest {

    @Override
    protected ExpiringList<String> createList() {
        return new LazyExpiringList<>()
    }

}
