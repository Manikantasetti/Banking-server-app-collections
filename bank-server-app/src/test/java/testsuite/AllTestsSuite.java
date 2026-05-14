package testsuite;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectPackages({""})
@IncludeClassNamePatterns({"^.*Tests?$", "^.*TestCase$", "^.*IT$"})
public class AllTestsSuite {
}