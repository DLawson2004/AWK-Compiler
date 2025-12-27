import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

public class InterpreterUnitTest {
	
//Parser and Interpreter1 Unit Tests	
	
	@Test
	public void PrintandPrintfFunctionCallNodeTest() throws Exception {
		//Tests to see if the print and printf function call are correct
		var lexer1 = new Lexer("{PRINT (Hello World)\n"
							+ "PRINT I AM THE LIGHT\n"
							+ "PRINTF THE WAY\n}");
		var parser1 = new Parser(lexer1.Lex());
		assertEquals("BEGIN: []\n" + "FUNCTION: []\n"
					+ "BLOCK: [Statements: [PRINT ([Variable:Hello, Variable:World])\n"
					+ ", PRINT ([Variable:I, Variable:AM, Variable:THE, Variable:LIGHT])\n"
					+ ", PRINTF ([Variable:THE, Variable:WAY])\n"
					+ "] and Condition: Optional.empty]\n"
					+ "END: []\n", parser1.Parse().toString());
	}
	
	@Test
	public void GetlineandExitFunctionCallTest() throws Exception {
	//Tests to see if the getline and exit function call are correct
		var lexer2 = new Lexer("BEGIN{exit 1\n}"
							+ "END {getline x\n}");
		var parser2 = new Parser(lexer2.Lex());
		assertEquals("BEGIN: [Statements: [EXIT ([Value:1])\n"
					+ "] and Condition: Optional.empty]\n"
					+ "FUNCTION: []\n" + "BLOCK: []\n"
					+ "END: [Statements: [GETLINE ([Variable:x])\n"
					+ "] and Condition: Optional.empty]\n", parser2.Parse().toString());
	}
	
	
	@Test
	public void NextandNextFileFunctionCallTest() throws Exception {
	//Tests to see if the next and nextfile function call are correct
		var lexer3 = new Lexer("BEGIN{1 + 1 = 2\n}"
							+ "{2 + 2 = 4\n"
							+ "next\n}"
							+ "END {nextfile\n}");
		var parser3 = new Parser(lexer3.Lex());
		assertEquals("BEGIN: [Statements: [Left:(Value:1 t:) ADD\n"
				+ "Right:Value:2] and Condition: Optional.empty]\n"
				+ "FUNCTION: []\n"
				+ "BLOCK: [Statements: [Left:(Value:2 t:) ADD\n"
				+ "Right:Value:4, NEXT ([])\n"
				+ "] and Condition: Optional.empty]\n"
				+ "END: [Statements: [NEXTFILE ([])\n"
				+ "] and Condition: Optional.empty]\n", parser3.Parse().toString());
	}
	
	@Test
	public void LineManagerTest() throws IOException {
	//Tests to see if the line manager works correctly
		var pNode1 = new ProgramNode();
		Path path1 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File1.txt");
		var Interpreter1 = new Interpreter(pNode1, path1);
		assertTrue(Interpreter1.lineHandler.SplitAndAssign(Interpreter1.AllLines));
		
		
		var pNode2 = new ProgramNode();
		Path path2 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\EmptyFile.txt");
		var Interpreter2 = new Interpreter(pNode2, path2);
		assertFalse(Interpreter2.lineHandler.SplitAndAssign(Interpreter2.AllLines));		
	}
	
	@Test
	public void PrintFunctionTest() throws IOException {
	//Tests to see if the print built in function works correctly
		var pNode3 = new ProgramNode();
		Path path3 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter3 = new Interpreter(pNode3, path3);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		
		parameters.put("0", new InterpreterDataType("Hello "));
		parameters.put("1", new InterpreterDataType("Class "));
		parameters.put("2", new InterpreterDataType("of "));
		parameters.put("3", new InterpreterDataType("2024 - 2027"));
		
		var printNode = (BuiltInFunctionDefinitionNode) Interpreter3.getFDN("print");
		String result = printNode.FunctionExecute(parameters);	
	}
	
	@Test
	public void PrintfFunctionTest() throws IOException {
		//Tests to see if the printf built in function works correctly
		var pNode4 = new ProgramNode();
		Path path4 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter4 = new Interpreter(pNode4, path4);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		
		parameters.put("0", new InterpreterDataType("UP "));
		parameters.put("1", new InterpreterDataType("ABOVE "));
		parameters.put("2", new InterpreterDataType("THE "));
		parameters.put("3", new InterpreterDataType("WORLD "));
		parameters.put("4", new InterpreterDataType("TO "));
		parameters.put("5", new InterpreterDataType("SEE"));
		
		var printfNode = (BuiltInFunctionDefinitionNode) Interpreter4.getFDN("print");
		String result = printfNode.FunctionExecute(parameters);	
	}
	
	@Test
	public void getlineFunctionTest() throws IOException {
		//Tests to see if the getline built in function works correctly
		var pNode5 = new ProgramNode();
		Path path5 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter5 = new Interpreter(pNode5, path5);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("0", new InterpreterDataType("temp"));
		
		var getlineNode = (BuiltInFunctionDefinitionNode) Interpreter5.getFDN("getline");
		assertEquals("1", getlineNode.FunctionExecute(parameters));
	}
	
	@Test
	public void nextFunctionTest() throws IOException {
		//Tests to see if the next built in function works correctly
		var pNode6 = new ProgramNode();
		Path path6 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter6 = new Interpreter(pNode6, path6);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		
		var nextNode = (BuiltInFunctionDefinitionNode) Interpreter6.getFDN("next");
		assertEquals("", nextNode.FunctionExecute(parameters));
	}
	
	@Test
	public void gsubFunctionTest() throws IOException {
		//Tests to see if the gsub built in function works correctly
		var pNode7 = new ProgramNode();
		Path path7 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter7 = new Interpreter(pNode7, path7);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("word", new InterpreterDataType("E"));
		parameters.put("replacement", new InterpreterDataType("I"));
		
		var gsubNode = (BuiltInFunctionDefinitionNode) Interpreter7.getFDN("gsub");
		assertEquals("9", gsubNode.FunctionExecute(parameters));
	}
	
	@Test
	public void indexFunctionTest() throws IOException {
		//Tests to see if the index built in function works correctly
		var pNode7 = new ProgramNode();
		Path path7 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter7 = new Interpreter(pNode7, path7);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("string", new InterpreterDataType("Beautiful"));
		parameters.put("substring", new InterpreterDataType("ti"));
		
		var indexNode = (BuiltInFunctionDefinitionNode) Interpreter7.getFDN("index");
		assertEquals("4", indexNode.FunctionExecute(parameters));
	}
	
	@Test
	public void lengthFunctionTest() throws IOException {
		//Tests to see if the length built in function works correctly
		var pNode7 = new ProgramNode();
		Path path7 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter7 = new Interpreter(pNode7, path7);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("string", new InterpreterDataType("Beautiful"));
		
		var lengthNode = (BuiltInFunctionDefinitionNode) Interpreter7.getFDN("length");
		assertEquals("9", lengthNode.FunctionExecute(parameters));
	}
	
	@Test
	public void matchFunctionTest() throws IOException {
		//Tests to see if the match built in function works correctly
		var pNode7 = new ProgramNode();
		Path path7 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter7 = new Interpreter(pNode7, path7);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("string", new InterpreterDataType("Mental men"));
		parameters.put("expression", new InterpreterDataType("men"));
		
		var matchNode = (BuiltInFunctionDefinitionNode) Interpreter7.getFDN("match");
		assertEquals("8", matchNode.FunctionExecute(parameters));
	}
	@Test
	public void splitFunctionTest() throws IOException {
		//Tests to see if the split built in function works correctly
		var pNode7 = new ProgramNode();
		Path path7 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter7 = new Interpreter(pNode7, path7);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("string", new InterpreterDataType("cul-de-sac"));
		parameters.put("splitter", new InterpreterDataType("-"));
		
		var splitNode = (BuiltInFunctionDefinitionNode) Interpreter7.getFDN("split");
		assertEquals("3", splitNode.FunctionExecute(parameters));
	}
	
	@Test
	public void subFunctionTest() throws IOException {
		//Tests to see if the sub built in function works correctly
		var pNode7 = new ProgramNode();
		Path path7 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter7 = new Interpreter(pNode7, path7);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("word", new InterpreterDataType("better"));
		parameters.put("replacement", new InterpreterDataType("best"));
		parameters.put("string", new InterpreterDataType("He was my better friend"));
		
		var subNode = (BuiltInFunctionDefinitionNode) Interpreter7.getFDN("sub");
		assertEquals("1", subNode.FunctionExecute(parameters));
	}
	
	@Test
	public void substrFunctionTest() throws IOException {
		//Tests to see if the substr built in function works correctly
		var pNode7 = new ProgramNode();
		Path path7 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter7 = new Interpreter(pNode7, path7);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("string", new InterpreterDataType("What an amazing show!"));
		parameters.put("index", new InterpreterDataType("8"));
		parameters.put("length", new InterpreterDataType("7"));
		
		var substrNode = (BuiltInFunctionDefinitionNode) Interpreter7.getFDN("substr");
		assertEquals("amazing", substrNode.FunctionExecute(parameters));
	}
	
	@Test
	public void toLowerFunctionTest() throws IOException {
		//Tests to see if the toLower built in function works correctly
		var pNode7 = new ProgramNode();
		Path path7 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter7 = new Interpreter(pNode7, path7);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("string", new InterpreterDataType("MAKE ME SAY WAMPTEE WOOPTEE"));
		
		var toLowerNode = (BuiltInFunctionDefinitionNode) Interpreter7.getFDN("toLower");
		assertEquals("make me say wamptee wooptee", toLowerNode.FunctionExecute(parameters));
	}
	
	@Test
	public void toUpperFunctionTest() throws IOException {
		//Tests to see if the toUpper built in function works correctly
		var pNode7 = new ProgramNode();
		Path path7 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter7 = new Interpreter(pNode7, path7);
		
		var parameters = new HashMap<String, InterpreterDataType>();
		parameters.put("string", new InterpreterDataType("what a wonderful world"));
		
		var toUpperNode = (BuiltInFunctionDefinitionNode) Interpreter7.getFDN("toUpper");
		assertEquals("WHAT A WONDERFUL WORLD", toUpperNode.FunctionExecute(parameters));
	}

	
//Interpreter2 Unit Tests
	
	@Rule
	public ExpectedException exception = ExpectedException.none(); 
	
	@Test
	public void getAssignmentNodeTest() throws IOException{
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode1 = new OperationNode(new ConstantNode("2"), Operations.ADD, Optional.of(new ConstantNode("2")));
		var VRNnode = new VariableReferenceNode("a");
		AssignmentNode node = new AssignmentNode(VRNnode, Onode1);
		
		assertEquals("4.0", Interpreter8.getIDT(node, null).toString());
		
		
		var Onode2 = new OperationNode(new ConstantNode("1"), Operations.DOLLAR);
		var Onode3 = new OperationNode(new ConstantNode("3"), Operations.MULT, Optional.of(new ConstantNode("5")));
		AssignmentNode node2 = new AssignmentNode(Onode2, Onode3);
		
		assertEquals("15.0", Interpreter8.getIDT(node2, null).toString());
	}
	
	
	@Test
	public void getConstantNodeTest() throws IOException{
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Cnode = new ConstantNode("75");
		assertEquals("75", Interpreter8.getIDT(Cnode, null).toString());
	}
	
	@Test
	public void getPatternNodeTest() throws IOException{
		exception.expect(RuntimeException.class);
		exception.expectMessage("A pattern cannot be passed to a function or assignment");
		
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Pnode = new PatternNode("`HEHEHEHEHEHEHE`");
		Interpreter8.getIDT(Pnode, null);
	}
	
	
	@Test
	public void getTernaryNodeTest() throws IOException{
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode = new OperationNode(new ConstantNode("2"),Operations.G_THAN, Optional.of(new ConstantNode("5")));
		var Cnode1 = new ConstantNode("\"This is correct\""); 
		var Cnode2 = new ConstantNode("\"This is wrong\"");
		
		var Tnode = new TernaryNode(Onode,Cnode1,Cnode2);
		
		assertEquals("\"This is wrong\"", Interpreter8.getIDT(Tnode, null).toString());
	}
	
	@Test
	public void getVariableReferenceNodeTest() throws IOException{
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var VRNnode1 = new VariableReferenceNode("Sky");
		var local = new HashMap<String, InterpreterDataType> ();
		
		local.put("a", new InterpreterDataType("Blade"));
		local.put("b", new InterpreterDataType("Plane"));
		local.put("c", new InterpreterDataType("Sky"));
		
		assertEquals("Sky", Interpreter8.getIDT(VRNnode1, local).toString());
		
		var VRNnode2 = new VariableReferenceNode("alpha",Optional.of(new VariableReferenceNode("x")));
		var alpha = new InterpreterArrayDataType();
		
		alpha.addIDT("a", new InterpreterDataType("x"));
		
		local.put("d", new InterpreterDataType("dog"));
		local.put("e", new InterpreterDataType("cat"));
		local.put("f", new InterpreterDataType("apple"));
		local.put("h", new InterpreterDataType("bet"));
		local.put("x", alpha);
		
		assertEquals("{a=x}", Interpreter8.getIDT(VRNnode2, local).toString());
	}
	
	@Test
	public void VariableReferenceNodeExceptionTest() throws IOException{
		exception.expect(RuntimeException.class);
		exception.expectMessage("This is not an InterpreterArrayDataType");
		
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var VRNnode2 = new VariableReferenceNode("alpha",Optional.of(new VariableReferenceNode("x")));
		var alpha = new InterpreterArrayDataType();
		var local = new HashMap<String, InterpreterDataType> ();
		
		local.put("d", new InterpreterDataType("dog"));
		local.put("x", new InterpreterDataType("alpha"));
		Interpreter8.getIDT(VRNnode2, local);
	}
	
	
	
	@Test
	public void getMathOperationNodeTest() throws IOException {
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode1 = new OperationNode(new ConstantNode("2"),Operations.ADD, Optional.of(new ConstantNode("5")));
		var Onode2 = new OperationNode(new ConstantNode("12"),Operations.SUB, Optional.of(new ConstantNode("5")));
		var Onode3 = new OperationNode(new ConstantNode("5"),Operations.MULT, Optional.of(new ConstantNode("10")));
		var Onode4 = new OperationNode(new ConstantNode("7"),Operations.EXP, Optional.of(new ConstantNode("3")));
		var Onode5 = new OperationNode(new ConstantNode("9"),Operations.DIV, Optional.of(new ConstantNode("4")));
		var Onode6 = new OperationNode(new ConstantNode("10"),Operations.MOD, Optional.of(new ConstantNode("6")));
		
		assertEquals("7.0", Interpreter8.getIDT(Onode1, null).toString());
		assertEquals("7.0", Interpreter8.getIDT(Onode2, null).toString());
		assertEquals("50.0", Interpreter8.getIDT(Onode3, null).toString());
		assertEquals("343.0", Interpreter8.getIDT(Onode4, null).toString());
		assertEquals("2.25", Interpreter8.getIDT(Onode5, null).toString());
		assertEquals("4.0", Interpreter8.getIDT(Onode6, null).toString());
		
	}
	
	@Test
	public void getRelationalOperationNodeTest() throws IOException{
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode1 = new OperationNode(new ConstantNode("2"),Operations.L_THAN, Optional.of(new ConstantNode("5")));
		var Onode2 = new OperationNode(new VariableReferenceNode("and"),Operations.L_THAN, Optional.of(new VariableReferenceNode("or")));
		var Onode3 = new OperationNode(new VariableReferenceNode("two"),Operations.L_THAN, Optional.of(new ConstantNode("2")));
		var Onode4 = new OperationNode(new ConstantNode("12"),Operations.L_EQUAL, Optional.of(new ConstantNode("5")));
		var Onode5 = new OperationNode(new VariableReferenceNode("letter"),Operations.L_EQUAL, Optional.of(new VariableReferenceNode("letters")));
		var Onode6 = new OperationNode(new ConstantNode("9"),Operations.L_EQUAL, Optional.of(new VariableReferenceNode("nine")));
		var Onode7 = new OperationNode(new ConstantNode("50"),Operations.G_THAN, Optional.of(new ConstantNode("40")));
		var Onode8 = new OperationNode(new VariableReferenceNode("red"),Operations.G_THAN, Optional.of(new VariableReferenceNode("purple")));
		var Onode9 = new OperationNode(new VariableReferenceNode("five"),Operations.G_THAN, Optional.of(new ConstantNode("3")));
		var Onode10 = new OperationNode(new VariableReferenceNode("penguin"),Operations.G_EQUAL, Optional.of(new VariableReferenceNode("lion")));
		var Onode11 = new OperationNode(new ConstantNode("50"),Operations.G_EQUAL, Optional.of(new ConstantNode("40")));
		var Onode12 = new OperationNode(new ConstantNode("9"),Operations.G_EQUAL, Optional.of(new VariableReferenceNode("nine")));
		var Onode13 = new OperationNode(new ConstantNode("76.4"),Operations.EQUAL, Optional.of(new ConstantNode("76.4")));
		var Onode14 = new OperationNode(new VariableReferenceNode("Hello"),Operations.EQUAL, Optional.of(new VariableReferenceNode("Hello")));
		var Onode15 = new OperationNode(new ConstantNode("nine"),Operations.EQUAL, Optional.of(new VariableReferenceNode("nine")));
		var Onode16 = new OperationNode(new ConstantNode("10"),Operations.N_EQUAL, Optional.of(new ConstantNode("10")));
		var Onode17 = new OperationNode(new VariableReferenceNode("fish"),Operations.N_EQUAL, Optional.of(new VariableReferenceNode("fishes")));
		var Onode18 = new OperationNode(new ConstantNode("nine"),Operations.N_EQUAL, Optional.of(new VariableReferenceNode("9")));
		
		var local = new HashMap<String, InterpreterDataType> ();
		
		local.put("a", new InterpreterDataType("alpha"));
		local.put("b", new InterpreterDataType("lion"));
		local.put("c", new InterpreterDataType("nine"));
		local.put("d", new InterpreterDataType("penguin"));
		local.put("e", new InterpreterDataType("and"));
		local.put("f", new InterpreterDataType("or"));
		local.put("h", new InterpreterDataType("two"));
		local.put("i", new InterpreterDataType("letter"));
		local.put("j", new InterpreterDataType("letters"));
		local.put("k", new InterpreterDataType("red"));
		local.put("l", new InterpreterDataType("purple"));
		local.put("m", new InterpreterDataType("Hello"));
		local.put("n", new InterpreterDataType("fish"));
		local.put("o", new InterpreterDataType("fishes"));
	
		assertEquals("true", Interpreter8.getIDT(Onode1, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode2, local).toString());
		assertEquals("false", Interpreter8.getIDT(Onode3, local).toString());
		assertEquals("false", Interpreter8.getIDT(Onode4, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode5, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode6, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode7, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode8, local).toString());
		assertEquals("false", Interpreter8.getIDT(Onode9, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode10, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode11, local).toString());
		assertEquals("false", Interpreter8.getIDT(Onode12, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode13, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode14, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode15, local).toString());
		assertEquals("false", Interpreter8.getIDT(Onode16, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode17, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode18, local).toString());
	}
	
	@Test
	public void getLogicalOperationNodeTest() throws IOException {
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode1 = new OperationNode(new ConstantNode("2"),Operations.AND, Optional.of(new ConstantNode("5")));
		var Onode2 = new OperationNode(new ConstantNode("0"),Operations.AND, Optional.of(new ConstantNode("4")));
		var Onode3 = new OperationNode(new VariableReferenceNode("Hi"),Operations.OR, Optional.of(new ConstantNode("10")));
		var Onode4 = new OperationNode(new ConstantNode("12"),Operations.OR, Optional.of(new ConstantNode("5")));
		var Onode5 = new OperationNode(new ConstantNode("1.2323"),Operations.NOT, Optional.of(new ConstantNode("0.254")));
		var Onode6 = new OperationNode(new ConstantNode("9"),Operations.NOT, Optional.of(new VariableReferenceNode("seventy")));
		
		var local = new HashMap<String, InterpreterDataType> ();
		
		local.put("a", new InterpreterDataType("Hi"));
		local.put("b", new InterpreterDataType("lion"));
		local.put("c", new InterpreterDataType("seventy"));
		
		assertEquals("true", Interpreter8.getIDT(Onode1, local).toString());
		assertEquals("false", Interpreter8.getIDT(Onode2, local).toString());
		assertEquals("false", Interpreter8.getIDT(Onode3, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode4, local).toString());
		assertEquals("true", Interpreter8.getIDT(Onode5, local).toString());
		assertEquals("false", Interpreter8.getIDT(Onode6, local).toString());
	}
	
	@Test
	public void getRegexOperationNodeTest() throws IOException {
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode1 = new OperationNode(new ConstantNode("2"),Operations.MATCH, Optional.of(new PatternNode("2")));
		var Onode2 = new OperationNode(new VariableReferenceNode("twelve"),Operations.N_MATCH, Optional.of(new PatternNode("twelve")));
		
		var local = new HashMap<String, InterpreterDataType> ();
		local.put("a", new InterpreterDataType("twelve"));
		
		assertEquals("true", Interpreter8.getIDT(Onode1, local).toString());
		assertEquals("false", Interpreter8.getIDT(Onode2, local).toString());
	}
	
	
	@Test
	public void RegexOperationNodeExceptionTest() throws IOException{
		exception.expect(RuntimeException.class);
		exception.expectMessage("Should be a patternNode after the sign");
		
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode = new OperationNode(new ConstantNode("2"),Operations.MATCH, Optional.of(new ConstantNode("6")));
		
		Interpreter8.getIDT(Onode, null);
	}
	
	
	@Test
	public void getDollarOperationNodeTest() throws IOException {
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode1 = new OperationNode(new ConstantNode("2"),Operations.DOLLAR);
		var Onode2 = new OperationNode(new OperationNode(new ConstantNode("1"),Operations.ADD, Optional.of(new ConstantNode("1"))),Operations.DOLLAR);
		
		assertEquals("$2", Interpreter8.getIDT(Onode1, null).toString());
		assertEquals("$2.0", Interpreter8.getIDT(Onode2, null).toString());
	}
	
	@Test
	public void getUnaryOperationNodeTest() throws IOException {
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode1 = new OperationNode(new ConstantNode("2"),Operations.PRE_INC);
		var Onode2 = new OperationNode(new ConstantNode("7"),Operations.POST_INC);
		var Onode3 = new OperationNode(new ConstantNode("5"),Operations.PRE_DEC);
		var Onode4 = new OperationNode(new ConstantNode("7"),Operations.POST_DEC);
		var Onode5 = new OperationNode(new ConstantNode("9"),Operations.UNARY_POS);
		var Onode6 = new OperationNode(new ConstantNode("10"),Operations.UNARY_NEG);
		
		assertEquals("3.0", Interpreter8.getIDT(Onode1, null).toString());
		assertEquals("8.0", Interpreter8.getIDT(Onode2, null).toString());
		assertEquals("4.0", Interpreter8.getIDT(Onode3, null).toString());
		assertEquals("6.0", Interpreter8.getIDT(Onode4, null).toString());
		assertEquals("9.0", Interpreter8.getIDT(Onode5, null).toString());
		assertEquals("-10.0", Interpreter8.getIDT(Onode6, null).toString());
	}
	
	@Test
	public void getConcatenationOperationNodeTest() throws IOException {
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode1 = new OperationNode(new VariableReferenceNode("Hello "),Operations.CONCAT, Optional.of(new VariableReferenceNode("World")));
		var Onode2 = new OperationNode(new ConstantNode("\"General\" "),Operations.CONCAT, Optional.of(new ConstantNode("\"Brown\"")));
		
		var local = new HashMap<String, InterpreterDataType> ();
		local.put("a", new InterpreterDataType("Hello "));
		local.put("b", new InterpreterDataType("World"));
		
		assertEquals("Hello World", Interpreter8.getIDT(Onode1, local).toString());
		assertEquals("\"General\" \"Brown\"", Interpreter8.getIDT(Onode2, local).toString());
	}
	
	@Test
	public void getArrayOperationNodeTest() throws IOException {
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode = new OperationNode(new VariableReferenceNode("Asia"),Operations.IN, Optional.of(new VariableReferenceNode("Earth", Optional.of(new ConstantNode("10") ))));
		
		var Earth = new InterpreterArrayDataType();
		Earth.addIDT("0", new InterpreterDataType("Asia"));
		
		var local = new HashMap<String, InterpreterDataType> ();
		local.put("a", new InterpreterDataType("Asia"));
		local.put("b", new InterpreterDataType("Earth"));
		local.put("Earth", Earth);
		
		
		assertEquals("1", Interpreter8.getIDT(Onode, local).toString());
	}
	
	@Test
	public void ArrayOperationNodeExceptionTest() throws IOException{
		exception.expect(RuntimeException.class);
		exception.expectMessage("Right side is not at array");
		
		var pNode8 = new ProgramNode();
		Path path8 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\File2.txt");
		var Interpreter8 = new Interpreter(pNode8, path8);
		
		var Onode = new OperationNode(new VariableReferenceNode("Asia"),Operations.IN, Optional.of(new VariableReferenceNode("Earth")));
		
		var local = new HashMap<String, InterpreterDataType> ();
		local.put("a", new InterpreterDataType("Asia"));
		local.put("b", new InterpreterDataType("Earth"));
		
		Interpreter8.getIDT(Onode, local);
	}
	
	
	
	
}
