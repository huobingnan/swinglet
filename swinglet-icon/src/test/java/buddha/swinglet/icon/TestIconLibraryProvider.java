package buddha.swinglet.icon;

/**
 * 测试用 SPI 提供者。
 */
public final class TestIconLibraryProvider implements IconLibraryProvider {

    public TestIconLibraryProvider() {
    }

    @Override
    public IconLibrary library() {
        return TestIconLibrary.TEST;
    }
}
