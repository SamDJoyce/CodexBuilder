package codexbuilder;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectPackages({
	"codexbuilder.controller",
	"codexbuilder.model",
	"codexbuilder.model.options",
	"codexbuilder.model.effects",
	"codexbuilder.model.requirements",
    "codexbuilder.repository",
    "codexbuilder.viewmodel"
})
public class CodexBuilderTest {
}