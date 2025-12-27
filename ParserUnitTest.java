import static org.junit.Assert.*;

import java.util.LinkedList;
import java.util.Optional;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

public class ParserUnitTest {
	
//Parser 1 Tests
	@Test
	public void PeekTest () {
	//This method tests to see if the peek method within the token handler class works correctly
		var tokenList1 = new LinkedList <Token>();
		var token1 = new Token(TokenType.WHILE, 1, 1);
		var token2 = new Token(TokenType.WORD, 1, 4,"Token");
		var token3 = new Token(TokenType.IF, 2, 3);
		var token4 = new Token(TokenType.BREAK, 3, 5);
		var token5 = new Token(TokenType.ELSE, 4, 1);
		var token6 = new Token(TokenType.CONTINUE, 4, 3);
		var token7 = new Token(TokenType.DELETE, 4, 6);
		var token8 = new Token(TokenType.PRINT, 5, 0);
		var token9 = new Token(TokenType.END, 7, 0);
		var token10 = new Token(TokenType.SEPERATOR, 7, 9);
		
		tokenList1.add( token1 );
		tokenList1.add( token2 );
		tokenList1.add( token3 );
		tokenList1.add( token4 );
		tokenList1.add( token5 );
		tokenList1.add( token6 );
		tokenList1.add( token7 );
		tokenList1.add( token8 );
		tokenList1.add( token9 );
		tokenList1.add( token10 );
		
		var tokenHandler1 = new TokenManager(tokenList1);
		
		assertEquals( Optional.of(token1), tokenHandler1.Peek(0));
		assertEquals( Optional.of(token3), tokenHandler1.Peek(2));
		assertEquals( Optional.of(token4), tokenHandler1.Peek(3));
		assertEquals( Optional.of(token8), tokenHandler1.Peek(7));
		assertEquals( Optional.of(token10), tokenHandler1.Peek(9));
	}
	
	@Test
	public void MoreTokensTest () {
	//This method tests to see if the more tokens method within the token handler class works correctly
		var tokenList2 = new LinkedList <Token>();
		var tokenHandler2 = new TokenManager(tokenList2);
		
		//Testing to see if an empty token list returns false within the token handler
		assertFalse( tokenHandler2.MoreTokens());
		
		var token1 = new Token(TokenType.WHILE, 1, 1);
		var token2 = new Token(TokenType.WORD, 1, 4, "TSpice");
		var token3 = new Token(TokenType.WORD, 3, 5,"west23");
		var token4 = new Token(TokenType.NUMBER, 4, 4,"2923.32");

		tokenList2.add( token1 );
		tokenList2.add( token2 );
		tokenList2.add( token3 );
		tokenList2.add( token4 );

		assertTrue(tokenHandler2.MoreTokens());
	}
	
	@Test
	public void MatchandRemoveTest () {
		//This method tests to see if the match and remove method within the token handler class works correctly
		var tokenList3 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.BEGIN, 1, 1);
		var token2 = new Token(TokenType.OPEN_CURLYBRACKET, 1, 4);
		var token3 = new Token(TokenType.WORD, 2, 3, "First");
		var token4 = new Token(TokenType.PRINTF, 3, 5);
		var token5 = new Token(TokenType.NUMBER, 4, 1, "292");
		var token6 = new Token(TokenType.EQUAL_TO, 4, 3);
		var token7 = new Token(TokenType.SEPERATOR, 4, 6);
		var token8 = new Token(TokenType.IF, 5, 0);
		var token9 = new Token(TokenType.WORD, 7, 0, "STRING");
		var token10 = new Token(TokenType.SEPERATOR, 7, 9);
		var token11 = new Token(TokenType.END, 9, 1);
		var token12 = new Token(TokenType.WORD, 10, 4,"Smile");
		var token13 = new Token(TokenType.PRINTF, 12, 3);
		var token14 = new Token(TokenType.OPEN_PARENTHESIS, 13, 5);
		var token15 = new Token(TokenType.ELSE, 14, 1);
		var token16 = new Token(TokenType.SEPERATOR, 17, 3);

		tokenList3.add( token1 );
		tokenList3.add( token2 );
		tokenList3.add( token3 );
		tokenList3.add( token4 );
		tokenList3.add( token5 );
		tokenList3.add( token6 );
		tokenList3.add( token7 );
		tokenList3.add( token8 );
		tokenList3.add( token9 );
		tokenList3.add( token10 );
		tokenList3.add( token11 );
		tokenList3.add( token12 );
		tokenList3.add( token13 );
		tokenList3.add( token14 );
		tokenList3.add( token15 );
		tokenList3.add( token16 );
		
		var tokenHandler3 = new TokenManager(tokenList3);
		
		assertEquals( Optional.of(token1), tokenHandler3.MatchandRemove(TokenType.BEGIN));
		assertEquals( Optional.of(token2), tokenHandler3.MatchandRemove(TokenType.OPEN_CURLYBRACKET));
		
		//Testing to see if a token that's not at the head of the token list returns Optional.empty()
		assertEquals( Optional.empty() , tokenHandler3.MatchandRemove(TokenType.NUMBER));
		
		assertEquals( Optional.of(token3), tokenHandler3.MatchandRemove(TokenType.WORD));
		assertEquals( Optional.of(token4), tokenHandler3.MatchandRemove(TokenType.PRINTF));
		assertEquals( Optional.of(token5), tokenHandler3.MatchandRemove(TokenType.NUMBER));
		assertEquals( Optional.empty(), tokenHandler3.MatchandRemove(TokenType.CLOSED_CURLYBRACKET));
	}
	
	@Test
	public void AcceptSeperatorTest () {
	//This method tests to see if the accept seperator method within the parser class works correctly
		var tokenList4 = new LinkedList <Token>();
		var tokenHandler4 = new TokenManager(tokenList4);

		var token1 = new Token(TokenType.WHILE, 1, 1);
		var token2 = new Token(TokenType.SEPERATOR, 1, 4);
		var token3 = new Token(TokenType.SEPERATOR, 3, 5);
		var token4 = new Token(TokenType.PRINTF, 4, 4);

		tokenList4.add( token1 );
		tokenList4.add( token2 );
		tokenList4.add( token3 );
		tokenList4.add( token4 );

		var parser1 = new Parser(tokenList4);
		
		assertFalse(parser1.AcceptSeperators());
		
		tokenHandler4.MatchandRemove(TokenType.WHILE);
		
		assertTrue(parser1.AcceptSeperators());
		assertTrue(parser1.AcceptSeperators());
		assertFalse(parser1.AcceptSeperators());	
	}
	
	@Test
	public void FunctionTest() throws Exception {
	//This method tests to see if the function node method within the parser class works correctly
		var tokenList5 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.FUNCTION, 1, 1);
		var token2 = new Token(TokenType.WORD, 2, 3, "Run_Program");
		var token3 = new Token(TokenType.OPEN_PARENTHESIS, 3, 5);
		var token4 = new Token(TokenType.WORD, 4, 1, "x");
		var token5 = new Token(TokenType.CLOSED_PARENTHESIS, 4, 3);
		var token6 = new Token(TokenType.SEPERATOR, 4, 6);
		var token7 = new Token(TokenType.OPEN_CURLYBRACKET, 5, 0);
		var token8 = new Token(TokenType.WORD, 7, 0, "STRING");
		var token9 = new Token(TokenType.SEPERATOR, 7, 9);
		var token10 = new Token(TokenType.CLOSED_CURLYBRACKET, 10, 4);
			
		tokenList5.add( token1 );
		tokenList5.add( token2 );
		tokenList5.add( token3 );
		tokenList5.add( token4 );
		tokenList5.add( token5 );
		tokenList5.add( token6 );
		tokenList5.add( token7 );
		tokenList5.add( token8 );
		tokenList5.add( token9 );
		tokenList5.add( token10 );
		
		var parser2 = new Parser(tokenList5);
		
		assertEquals("BEGIN: []\n" 
				+ "FUNCTION: [(WORD, Run_Program) [(WORD, x)] [Variable:STRING] ]\n"
				+ "BLOCK: []\n"
				+ "END: []\n",parser2.Parse().toString());
	}
	
	@Test
	public void zeroParameterFuntionTest() throws Exception {
	//This method tests to see if functions without parameters works correctly
		var tokenList6 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.FUNCTION, 1, 1);
		var token2 = new Token(TokenType.WORD, 2, 3, "ProgramTest");
		var token3 = new Token(TokenType.OPEN_PARENTHESIS, 2, 5);
		var token4 = new Token(TokenType.CLOSED_PARENTHESIS, 2, 6);
		var token5 = new Token(TokenType.SEPERATOR, 2, 7);
		var token6 = new Token(TokenType.OPEN_CURLYBRACKET, 2, 10);
		var token7 = new Token(TokenType.NUMBER, 3, 1, "29223");
		var token8 = new Token(TokenType.SEPERATOR, 3, 5);
		var token9 = new Token(TokenType.CLOSED_CURLYBRACKET, 4, 0);
			
		tokenList6.add( token1 );
		tokenList6.add( token2 );
		tokenList6.add( token3 );
		tokenList6.add( token4 );
		tokenList6.add( token5 );
		tokenList6.add( token6 );
		tokenList6.add( token7 );
		tokenList6.add( token8 );
		tokenList6.add( token9 );
		
		var parser3 = new Parser(tokenList6);
		
		assertEquals("BEGIN: []\n" 
				+ "FUNCTION: [(WORD, ProgramTest) [] [Value:29223] ]\n"
				+ "BLOCK: []\n"
				+ "END: []\n",parser3.Parse().toString());	
	}
	
	@Test
	public void multipleParameterTest() throws Exception {
	//This method tests to see if functions with multiple parameters works correctly
		var tokenList7 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.FUNCTION, 1, 1);
		var token2 = new Token(TokenType.WORD, 2, 3, "Run_Program");
		var token3 = new Token(TokenType.OPEN_PARENTHESIS, 3, 5);
		var token4 = new Token(TokenType.WORD, 4, 1, "x");
		var token5 = new Token(TokenType.COMMA, 4, 1);
		var token6 = new Token(TokenType.NUMBER, 4, 1, "46.80");
		var token7 = new Token(TokenType.COMMA, 4, 1);
		var token8 = new Token(TokenType.SEPERATOR, 4, 1);
		var token9 = new Token(TokenType.WORD, 4, 1, "dollar");
		var token10 = new Token(TokenType.COMMA, 4, 1);
		var token11 = new Token(TokenType.NUMBER, 4, 1, "7");
		var token12 = new Token(TokenType.CLOSED_PARENTHESIS, 4, 3);
		var token13 = new Token(TokenType.SEPERATOR, 4, 6);
		var token14 = new Token(TokenType.OPEN_CURLYBRACKET, 5, 0);
		var token15 = new Token(TokenType.WORD, 7, 0, "Wackeydip");
		var token16 = new Token(TokenType.SEPERATOR, 7, 9);
		var token17 = new Token(TokenType.CLOSED_CURLYBRACKET, 10, 4);
			
		tokenList7.add( token1 );
		tokenList7.add( token2 );
		tokenList7.add( token3 );
		tokenList7.add( token4 );
		tokenList7.add( token5 );
		tokenList7.add( token6 );
		tokenList7.add( token7 );
		tokenList7.add( token8 );
		tokenList7.add( token9 );
		tokenList7.add( token10 );
		tokenList7.add( token11 );
		tokenList7.add( token12 );
		tokenList7.add( token13 );
		tokenList7.add( token14 );
		tokenList7.add( token15 );
		tokenList7.add( token16 );
		tokenList7.add( token17 );
		
		var parser4 = new Parser(tokenList7);
		
		assertEquals("BEGIN: []\n" 
				+ "FUNCTION: [(WORD, Run_Program) [(WORD, x), (NUMBER, 46.80), (WORD, dollar), (NUMBER, 7)] [Variable:Wackeydip] ]\n"
				+ "BLOCK: []\n"
				+ "END: []\n",parser4.Parse().toString());
	}
	
	@Test
	public void BeginNodeTest() throws Exception {
	//This method tests to see if the parse action method within the parser class works correctly for begin block nodes
		
		var tokenList8 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.BEGIN, 1, 1);
		var token2 = new Token(TokenType.OPEN_CURLYBRACKET, 2, 3);
		var token3 = new Token(TokenType.WORD, 4, 1, "Wonderful");
		var token4 = new Token(TokenType.CLOSED_CURLYBRACKET, 4, 3);

		tokenList8.add( token1 );
		tokenList8.add( token2 );
		tokenList8.add( token3 );
		tokenList8.add( token4 );
		
		var parser5 = new Parser(tokenList8);
		
		assertEquals("BEGIN: [Statements: [Variable:Wonderful] and Condition: " + Optional.empty() + "]\n" 
				+ "FUNCTION: []\n"
				+ "BLOCK: []\n"
				+ "END: []\n",parser5.Parse().toString());	
	}
	
	@Test
	public void ENDNodeTest() throws Exception {
	//This method tests to see if the parse action method within the parser class works correctly for end block nodes
		var tokenList9 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.END, 1, 1);
		var token2 = new Token(TokenType.OPEN_CURLYBRACKET, 2, 3);
		var token3 = new Token(TokenType.PRINT, 4, 1);
		var token3_2 = new Token(TokenType.OPEN_PARENTHESIS, 4, 1);
		var token4 = new Token(TokenType.WORD, 4, 1, "Wonderful");
		var token5 = new Token(TokenType.WORD, 4, 1, "Sight");
		var token6 = new Token(TokenType.WORD, 4, 1, "to");
		var token7 = new Token(TokenType.WORD, 4, 1, "Behold");
		var token7_2 = new Token(TokenType.CLOSED_PARENTHESIS, 4, 1);
		var token8 = new Token(TokenType.CLOSED_CURLYBRACKET, 4, 3);

		tokenList9.add( token1 );
		tokenList9.add( token2 );
		tokenList9.add( token3 );
		tokenList9.add( token3_2 );
		tokenList9.add( token4 );
		tokenList9.add( token5 );
		tokenList9.add( token6 );
		tokenList9.add( token7 );
		tokenList9.add( token7_2 );
		tokenList9.add( token8 );
		
		var parser6 = new Parser(tokenList9);
		
		assertEquals("BEGIN: []\n" + "FUNCTION: []\n" + "BLOCK: []\n"
				+ "END: [Statements: [PRINT ([Left:(Variable:Wonderful CONCAT Variable::Sight CONCAT Variable:to) CONCAT\n"
				+ "Right:Variable:Behold])\n] and Condition: " + Optional.empty() + "]\n",parser6.Parse().toString());
	}
	
	@Test 
	public void OtherNodeTest() throws Exception {
	//This method tests to see if the parse action method within the parser class works correctly for other block nodes
		var tokenList10 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.IF, 1, 1);
		var token2 = new Token(TokenType.OPEN_PARENTHESIS, 4, 1);
		var token3 = new Token(TokenType.WORD, 4, 1, "x");
		var token4 = new Token(TokenType.NOT_EQUAL_TO, 4, 1);
		var token5 = new Token(TokenType.WORD, 4, 1, "y");
		var token6 = new Token(TokenType.INCREMENT, 4, 1);
		var token7 = new Token(TokenType.CLOSED_PARENTHESIS, 4, 1);
		var token8 = new Token(TokenType.OPEN_CURLYBRACKET, 2, 3);
		var token9 = new Token(TokenType.PRINT, 4, 1);	
		var token10 = new Token(TokenType.OPEN_PARENTHESIS, 4, 1);
		var token11 = new Token(TokenType.WORD, 4, 1, "x");
		var token12 = new Token(TokenType.CLOSED_PARENTHESIS, 4, 1);	
		var token13 = new Token(TokenType.CLOSED_CURLYBRACKET, 4, 3);

		tokenList10.add( token1 );
		tokenList10.add( token2 );
		tokenList10.add( token3 );
		tokenList10.add( token4 );
		tokenList10.add( token5 );
		tokenList10.add( token6 );
		tokenList10.add( token7 );
		tokenList10.add( token8 );
		tokenList10.add( token9 );
		tokenList10.add( token10 );
		tokenList10.add( token11 );
		tokenList10.add( token12 );
		tokenList10.add( token13 );
		
		var parser7 = new Parser(tokenList10);
		
		assertEquals("BEGIN: []\n" + "FUNCTION: []\n"
				+ "BLOCK: [Statements: [null] and Condition: " + Optional.empty() + "]\n"
				+ "END: []\n",parser7.Parse().toString());
	}
	
	@Rule
	public ExpectedException exception = ExpectedException.none(); 
	
	@ Test
	public void FunctionErrorTest() throws Exception{
	//This method tests to see if the runtime exception error works correctly for functions without names
		exception.expect(RuntimeException.class);
		exception.expectMessage("No word value for the function");
		
		var tokenList11 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.FUNCTION, 1, 1);
		var token2 = new Token(TokenType.OPEN_PARENTHESIS, 3, 5);
		var token3 = new Token(TokenType.WORD, 4, 1, "x");
		var token4 = new Token(TokenType.CLOSED_PARENTHESIS, 4, 3);
			
		tokenList11.add( token1 );
		tokenList11.add( token2 );
		tokenList11.add( token3 );
		tokenList11.add( token4 );

		var parser8 = new Parser(tokenList11);
		assertEquals("No word value for the function", parser8.Parse());
	}
	
	@Rule
	public ExpectedException exception2 = ExpectedException.none(); 
	
	@ Test
	public void ClosedParenthesisErrorTest() throws Exception{
	//This method tests to see if the runtime exception error works correctly for functions without closed parenthesis
		exception2.expect(RuntimeException.class);
		exception2.expectMessage("No closed parenthesis");
		
		var tokenList12 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.FUNCTION, 1, 1);
		var token2 = new Token(TokenType.WORD, 4, 1, "Error_Program");
		var token3 = new Token(TokenType.OPEN_PARENTHESIS, 3, 5);
		var token4 = new Token(TokenType.WORD, 4, 3, "emoji");
			
		tokenList12.add( token1 );
		tokenList12.add( token2 );
		tokenList12.add( token3 );
		tokenList12.add( token4 );
		
		var parser9 = new Parser(tokenList12);
		assertEquals("No closed parenthesis", parser9.Parse());
	}

	@Rule
	public ExpectedException exception3 = ExpectedException.none(); 
	
	@ Test
	public void ClosedCurlyBracketErrorTest() throws Exception{
	//This method tests to see if the runtime exception error works correctly for functions without closed curly brackets
		exception3.expect(RuntimeException.class);
		exception3.expectMessage("No closed curly bracket");
		
		var tokenList13 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.BEGIN, 1, 1);
		var token2 = new Token(TokenType.OPEN_CURLYBRACKET, 3, 5);
		var token3 = new Token(TokenType.WORD, 4, 1, "Hello");
		var token4 = new Token(TokenType.WORD, 4, 1, "World");

		tokenList13.add( token1 );
		tokenList13.add( token2 );
		tokenList13.add( token3 );
		tokenList13.add( token4 );
		
		var parser10 = new Parser(tokenList13);
		assertEquals("No closed curly bracket", parser10.Parse());
	}
		
	@Rule
	public ExpectedException exception4 = ExpectedException.none(); 
	
	@ Test
	public void ProgramNodeErrorTest() throws Exception{
	//This method tests to see if the runtime exception error works correctly if both parse action and parse 
	//function returns false
		exception4.expect(RuntimeException.class);
		exception4.expectMessage("Cannot Parse Program");
		
		var tokenList14 = new LinkedList <Token>();
		
		var token1 = new Token(TokenType.BEGIN, 1, 1);
		var token2 = new Token(TokenType.OPEN_CURLYBRACKET, 3, 5);
		var token3 = new Token(TokenType.WORD, 4, 1, "Hello");
		var token4 = new Token(TokenType.WORD, 4, 1, "World");
		var token5 = new Token(TokenType.CLOSED_CURLYBRACKET, 5, 0);
		var token6 = new Token(TokenType.OPEN_CURLYBRACKET, 6, 0);
		var token7 = new Token(TokenType.CLOSED_CURLYBRACKET, 4, 3);
			
		tokenList14.add( token1 );
		tokenList14.add( token2 );
		tokenList14.add( token3 );
		tokenList14.add( token4 );
		tokenList14.add( token5 );
		tokenList14.add( token6 );
		tokenList14.add( token7 );
		
		var parser11 = new Parser(tokenList14);
		assertEquals("Cannot Parse Program", parser11.Parse());	
	}
		
	@Test
	public void AWKFileLexerTest() throws Exception {
	//Testing to see if parse works using tokens from lexer
		var string19 = new Lexer("# This is an awk program that counts lines, words, and characters in a file\r\n"
				  + "# Usage: awk -f count.awk filename\r\n"
				  + "\r\n"
				  + "# Initialize the variables to zero\r\n"
				  + "BEGIN {\r\n"
				  + "  lines = 0\r\n"
				  + "}\r\n"
				  + "# At the end of the file, print the results\r\n"
				  + "END {\r\n"
				  + "  print (\"Lines:\", lines)\r\n"
				  + "}\r\n");
		
		var parser12 = new Parser(string19.Lex());
		
		assertEquals("BEGIN: [Statements: [Target: Variable:lines Expression: Left:Variable:lines ASSIGN\n" + "Right:Value:0] and Condition: " 
					+ Optional.empty() + "]\n" + "FUNCTION: []\n" + "BLOCK: []\n"
				+ "END: [Statements: [PRINT ([Value:\"Lines:\" Variable:lines])\n] and Condition: " + Optional.empty() + "]\n", 
				parser12.Parse().toString());
		
	}
	
	
//Parser 2 Tests
	@Test
	public void PreIncParseOperationTest() throws Exception {	
	//Testing to see if the correct tree is made from a increment tokentype
		var string20 = new Lexer("++a");
		var parser13 = new Parser(string20.Lex());
		assertEquals("Optional[Left:Variable:a PRE_INC\n]", parser13.parseOperation().toString());
	}
	
	@Test
	public void PreDecParseOperationTest() throws Exception {	
	//Testing to see if the correct tree is made from a decrement tokentype
		var string20_2 = new Lexer("--a");
		var parser13_2 = new Parser(string20_2.Lex());
		assertEquals("Optional[Left:Variable:a PRE_DEC\n]", parser13_2.parseOperation().toString());
	}
	
	@Test
	public void PreIncwithDollarParseOperationTest() throws Exception {
	//Testing to see if the correct tree is made from a increment tokentype with a dollar sign afterwards
		var string21 = new Lexer("++$b");
		var parser14 = new Parser(string21.Lex());
		assertEquals("Optional[Left:(Left:Variable:b DOLLAR\n) PRE_INC\n]", parser14.parseOperation().toString());
	}
	
	@Test
	public void ParenthesisParseOperationTest() throws Exception {
	//Testing to see if the correct tree is made from an open parenthesis tokentype
		var string22 = new Lexer("(++d)");
		var parser15 = new Parser(string22.Lex());
		assertEquals("Optional[Left:Variable:d PRE_INC\n]", parser15.parseOperation().toString());
	}
	
	@Test
	public void UnaryNegativeParseOperationTest() throws Exception {
	//Testing to see if the correct tree is made from a subtraction tokentype
		var string23 = new Lexer("-5");
		var parser14 = new Parser(string23.Lex());
		assertEquals("Optional[Left:Value:5 UNARY_NEG\n]", parser14.parseOperation().toString());
	}
	
	@Test
	public void UnaryPositiveParseOperationTest() throws Exception {
	//Testing to see if the correct tree is made from a addition tokentype
		var string23_2 = new Lexer("+4");
		var parser14_2 = new Parser(string23_2.Lex());
		assertEquals("Optional[Left:Value:4 UNARY_POS\n]", parser14_2.parseOperation().toString());
	}
	
	@Test
	public void ArrayBracketParseOperationTest() throws Exception {
	//Testing to see if the correct tree is made from a word tokentype alongside an open bracket tokentype
		var string24 = new Lexer("e[++b]");
		var parser15 = new Parser(string24.Lex());
		assertEquals("Optional[Variable:e Index: Optional[Left:Variable:b PRE_INC\n]]", parser15.parseOperation().toString());
	}
	
	@Test
	public void ConstantNodeParseOperationTest() throws Exception {
	//Testing to see if the correct tree is made from a dollar tokentype
		var string25 = new Lexer("$7");
		var parser16 = new Parser(string25.Lex());
		assertEquals("Optional[Left:Value:7 DOLLAR\n]", parser16.parseOperation().toString());
	}

	@Rule
	public ExpectedException exception5 = ExpectedException.none(); 
	
	@Test
	public void NoIndexExceptionTest() throws Exception {
	//Testing to see if the an exception occurs if there's an empty index between an open and closed bracket
		
		exception5.expect(RuntimeException.class);
		exception5.expectMessage("Empty index");
		
		var string26 = new Lexer("a[]");
		var parser17 = new Parser(string26.Lex());
		assertEquals("Empty index", parser17.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception6 = ExpectedException.none(); 
	
	@Test
	public void ClosedBracketExceptionTest() throws Exception {
	//Testing to see if the an exception occurs if there's no closed brackets 
		exception6.expect(RuntimeException.class);
		exception6.expectMessage("No closed bracket");
		
		var string27 = new Lexer("him[food");
		var parser18 = new Parser(string27.Lex());
		assertEquals("No closed bracket", parser18.parseOperation().toString());
	}
		
	@Rule
	public ExpectedException exception7 = ExpectedException.none(); 
	
	@Test
	public void ClosedParenthesisExceptionTest() throws Exception {
	//Testing to see if the an exception occurs if there's no closed parenthesis
		exception7.expect(RuntimeException.class);
		exception7.expectMessage("No closed parenthesis");
		
		var string28 = new Lexer("(311");
		var parser19 = new Parser(string28.Lex());
		assertEquals("No closed parenthesis", parser19.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception8 = ExpectedException.none(); 
	
	@Test
	public void EmptyExpressionExceptionTest() throws Exception {
	//Testing to see if the an exception occurs if there's no closed brackets 
		exception8.expect(RuntimeException.class);
		exception8.expectMessage("Empty expression");
		
		var string26 = new Lexer("()");
		var parser17 = new Parser(string26.Lex());
		assertEquals("Empty expression", parser17.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception9 = ExpectedException.none(); 
	
	@Test
	public void DollarTypeExceptionTest() throws Exception {
	//Testing to see if the an exception occurs if there's no expression between the open and closed parenthesis 	
		exception9.expect(RuntimeException.class);
		exception9.expectMessage("Empty value");
		
		var string27 = new Lexer("$");
		var parser18 = new Parser(string27.Lex());
		assertEquals("Empty value", parser18.parseOperation().toString());
	}
	
	
//Parser 3 Tests
	@Test
	public void PostIncrementTest() throws Exception {
	//Testing to see if the correct tree is made from post incrementing
		var string28 = new Lexer("num++");
		var parser19 = new Parser(string28.Lex());
		assertEquals("Optional[Left:Variable:num POST_INC\n]", parser19.parseOperation().toString());
	}
	
	@Test
	public void PostDecrementTest() throws Exception {
		//Testing to see if the correct tree is made from post decrementing
		var string28_2 = new Lexer("num2--");
		var parser19_2 = new Parser(string28_2.Lex());
		assertEquals("Optional[Left:Variable:num2 POST_DEC\n]", parser19_2.parseOperation().toString());
	}
	
	@Test
	public void exponentialTest() throws Exception {
	//Testing to see if the correct tree is made from a exponenting tokentype
		var string29 = new Lexer("2^3^4");
		var parser20 = new Parser(string29.Lex());
		assertEquals("Optional[Left:Value:2 EXP\n"
					+ "Right:(Value:3 EXP Value:4)]", parser20.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception10 = ExpectedException.none(); 
	
	@Test
	public void exponentialErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the exponent tokentype
		
		exception10.expect(RuntimeException.class);
		exception10.expectMessage("No expression to use exponent");
		
		var string29_2 = new Lexer("2^3^");
		var parser20_2 = new Parser(string29_2.Lex());
		assertEquals("No expression to use exponent", parser20_2.parseOperation().toString());
	}
	
	@Test
	public void MultiplicationTest() throws Exception {
	//Testing to see if the correct tree is made from a multiplication tokentype
		var string30 = new Lexer("x * y * z");
		var parser21 = new Parser(string30.Lex());
		assertEquals("Optional[Left:(Variable:x MULT Variable:y) MULT\n"
				+ "Right:Variable:z]", parser21.parseOperation().toString());
	}
		
	@Rule
	public ExpectedException exception11 = ExpectedException.none(); 
	
	@Test
	public void multiplicationErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the multiplication tokentype
		
		exception11.expect(RuntimeException.class);
		exception11.expectMessage("No expression to multiply");
		
		var string30_2 = new Lexer("x * y *");
		var parser21_2 = new Parser(string30_2.Lex());
		assertEquals("No expression to multiply", parser21_2.parseOperation().toString());
	}
	
	@Test
	public void DivisionTest() throws Exception {
	//Testing to see if the correct tree is made from a division tokentype
		var string31 = new Lexer("a / b / c");
		var parser22 = new Parser(string31.Lex());
		assertEquals("Optional[Left:(Variable:a DIV Variable:b) DIV\n"
				+ "Right:Variable:c]", parser22.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception12 = ExpectedException.none(); 
	
	@Test
	public void DivisionErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the division tokentype
		
		exception12.expect(RuntimeException.class);
		exception12.expectMessage("No expression to divide");
		
		var string31_2 = new Lexer("a / b /");
		var parser22_2 = new Parser(string31_2.Lex());
		assertEquals("No expression to divide", parser22_2.parseOperation().toString());
	}
	
	@Test
	public void ModulusTest() throws Exception {
	//Testing to see if the correct tree is made from a modulus tokentype
		var string32 = new Lexer("21 % 3 % 2");
		var parser23 = new Parser(string32.Lex());
		assertEquals("Optional[Left:(Value:21 MOD Value:3) MOD\n"
				+ "Right:Value:2]", parser23.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception13 = ExpectedException.none(); 
	
	@Test
	public void ModulusErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the modulus tokentype
		
		exception12.expect(RuntimeException.class);
		exception12.expectMessage("No expression to modulus");
		
		var string32_2 = new Lexer("21 % 3 %");
		var parser23_2 = new Parser(string32_2.Lex());
		assertEquals("No expression to modulus", parser23_2.parseOperation().toString());
	}
	
	@Test
	public void AdditionTest() throws Exception {
	//Testing to see if the correct tree is made from a addition tokentype
		var string33 = new Lexer("202 + x + 3");
		var parser24 = new Parser(string33.Lex());
		assertEquals("Optional[Left:((Value:202 ADD Left:Variable:x)) ADD\n"
				+ "Right:Value:3]", parser24.parseOperation().toString());
	}
		
	@Rule
	public ExpectedException exception14 = ExpectedException.none(); 
	
	@Test
	public void AdditionErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the addition tokentype
		
		exception14.expect(RuntimeException.class);
		exception14.expectMessage("No expression to add");
		
		var string33_2 = new Lexer("202 + x +");
		var parser24_2 = new Parser(string33_2.Lex());
		assertEquals("No expression to add", parser24_2.parseOperation().toString());
	}
	
	@Test
	public void SubtractionTest() throws Exception {
	//Testing to see if the correct tree is made from a subtraction tokentype
		var string34 = new Lexer("333 - 311 - y");
		var parser25 = new Parser(string34.Lex());
		assertEquals("Optional[Left:(Value:333 SUB Value:311) SUB\n"
				+ "Right:Variable:y]", parser25.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception15 = ExpectedException.none(); 
	
	@Test
	public void SubtractionErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the subtraction tokentype
		
		exception15.expect(RuntimeException.class);
		exception15.expectMessage("No expression to subtract");
		
		var string34_2 = new Lexer("333 - y - ");
		var parser25_2 = new Parser(string34_2.Lex());
		assertEquals("No expression to subtract", parser25_2.parseOperation().toString());
	}
	
	@Test
	public void StringConcatenationTest() throws Exception {
	//Testing to see if the correct tree is made from one expression after another
		var string35 = new Lexer("string1 string2 string3");
		var parser26 = new Parser(string35.Lex());
		assertEquals("Optional[Left:(Variable:string1 CONCAT Variable:string2) CONCAT\n"
				+ "Right:Variable:string3]", parser26.parseOperation().toString());
	}
	
	@Test
	public void LessThanTest() throws Exception {
		//Testing to see if the correct tree is made from a less than tokentype
			var string36 = new Lexer("alpha < bet");
			var parser27 = new Parser(string36.Lex());
			assertEquals("Optional[Left:Variable:alpha L_THAN\n"
					+ "Right:Variable:bet]", parser27.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception16 = ExpectedException.none(); 
	
	@Test
	public void LessThanErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the less than tokentype
		
		exception16.expect(RuntimeException.class);
		exception16.expectMessage("No expression to assign");
		
		var string36_2 = new Lexer("alpha < ");
		var parser27_2 = new Parser(string36_2.Lex());
		assertEquals("No expression to assign", parser27_2.parseOperation().toString());
	}
	
	@Test
	public void LessEqualTest() throws Exception {
		//Testing to see if the correct tree is made from a less than and equal to tokentype
			var string37 = new Lexer("ice <= iced");
			var parser28 = new Parser(string37.Lex());
			assertEquals("Optional[Left:Variable:ice L_EQUAL\n"
					+ "Right:Variable:iced]", parser28.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception17 = ExpectedException.none(); 
	
	@Test
	public void LessEqualErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the less than and equal to tokentype
		
		exception17.expect(RuntimeException.class);
		exception17.expectMessage("No expression to assign");
		
		var string37_2 = new Lexer("ice <= ");
		var parser28_2 = new Parser(string37_2.Lex());
		assertEquals("No expression to assign", parser28_2.parseOperation().toString());
	}
	
	@Test
	public void GreaterThanTest() throws Exception {
		//Testing to see if the correct tree is made from a greater than tokentype
			var string38 = new Lexer("small > smaller");
			var parser29 = new Parser(string38.Lex());
			assertEquals("Optional[Left:Variable:small G_THAN\n"
					+ "Right:Variable:smaller]", parser29.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception18 = ExpectedException.none(); 
	
	@Test
	public void GreaterThanErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the greater than tokentype
		
		exception18.expect(RuntimeException.class);
		exception18.expectMessage("No expression to assign");
		
		var string38_2 = new Lexer("small > ");
		var parser29_2 = new Parser(string38_2.Lex());
		assertEquals("No expression to assign", parser29_2.parseOperation().toString());
	}
	
	@Test
	public void GreaterEqualTest() throws Exception {
		//Testing to see if the correct tree is made from a greater than or equal to tokentype
			var string39 = new Lexer("bigger >= big");
			var parser30 = new Parser(string39.Lex());
			assertEquals("Optional[Left:Variable:bigger G_EQUAL\n"
					+ "Right:Variable:big]", parser30.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception19 = ExpectedException.none(); 
	
	@Test
	public void GreaterEqualErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the greater than or equal to tokentype
		
		exception19.expect(RuntimeException.class);
		exception19.expectMessage("No expression to assign");
		
		var string39_2 = new Lexer("bigger >= ");
		var parser30_2 = new Parser(string39_2.Lex());
		assertEquals("No expression to assign", parser30_2.parseOperation().toString());
	}
		
	@Test
	public void NotEqualTest() throws Exception {
		//Testing to see if the correct tree is made from a not equal to tokentype
			var string40 = new Lexer("7 != 17");
			var parser31 = new Parser(string40.Lex());
			assertEquals("Optional[Left:Value:7 N_EQUAL\n"
					+ "Right:Value:17]", parser31.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception20 = ExpectedException.none(); 
	
	@Test
	public void NotEqualErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the not equal to tokentype
		
		exception20.expect(RuntimeException.class);
		exception20.expectMessage("No expression to assign");
		
		var string40_2 = new Lexer("7 !=");
		var parser31_2 = new Parser(string40_2.Lex());
		assertEquals("No expression to assign", parser31_2.parseOperation().toString());
	}
	
	@Test
	public void EqualToTest() throws Exception {
		//Testing to see if the correct tree is made from an equal to tokentype
			var string41 = new Lexer("pot == pot");
			var parser32 = new Parser(string41.Lex());
			assertEquals("Optional[Left:Variable:pot EQUAL\n"
					+ "Right:Variable:pot]", parser32.parseOperation().toString());
	}
		
	@Rule
	public ExpectedException exception21 = ExpectedException.none(); 
	
	@Test
	public void EqualToErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the equal to tokentype
	
		exception21.expect(RuntimeException.class);
		exception21.expectMessage("No expression to assign");
		
		var string41_2 = new Lexer("pot == ");
		var parser32_2 = new Parser(string41_2.Lex());
		assertEquals("No expression to assign", parser32_2.parseOperation().toString());
	}
	
	@Test
	public void MatchTest() throws Exception {
		//Testing to see if the correct tree is made from a match tokentype
			var string42 = new Lexer("ice ~ water");
			var parser33 = new Parser(string42.Lex());
			assertEquals("Optional[Left:Variable:ice MATCH\n"
					+ "Right:Variable:water]", parser33.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception22 = ExpectedException.none(); 
	
	@Test
	public void MatchErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the match tokentype
	
		exception22.expect(RuntimeException.class);
		exception22.expectMessage("No expression to assign");
		
		var string42_2 = new Lexer("ice ~");
		var parser33_2 = new Parser(string42_2.Lex());
		assertEquals("No expression to assign", parser33_2.parseOperation().toString());
	}
	
	@Test
	public void NotMatchTest() throws Exception {
		//Testing to see if the correct tree is made from a not matched tokentype
			var string43 = new Lexer("apple !~ orange");
			var parser34 = new Parser(string43.Lex());
			assertEquals("Optional[Left:Variable:apple N_MATCH\n"
					+ "Right:Variable:orange]", parser34.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception23 = ExpectedException.none(); 
	
	@Test
	public void NotMatchErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the not matched tokentype
	
		exception23.expect(RuntimeException.class);
		exception23.expectMessage("No expression to assign");
		
		var string43_2 = new Lexer("apple !~ ");
		var parser34_2 = new Parser(string43_2.Lex());
		assertEquals("No expression to assign", parser34_2.parseOperation().toString());
	}
	
	@Test
	public void ArrayMembershipTest() throws Exception {
		//Testing to see if the correct tree is made from an IN tokentype
			var string44 = new Lexer("pepper in vegetables");
			var parser35 = new Parser(string44.Lex());
			assertEquals("Optional[Left:Variable:pepper IN\n"
					+ "Right:Variable:vegetables]", parser35.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception24 = ExpectedException.none(); 
	
	@Test
	public void ArrayMembershipErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the in tokentype
	
		exception24.expect(RuntimeException.class);
		exception24.expectMessage("No array with members");
		
		var string44_2 = new Lexer("pepper in ");
		var parser35_2 = new Parser(string44_2.Lex());
		assertEquals("No array with members", parser35_2.parseOperation().toString());
	}
	
	@Test
	public void MultiDimensionalArrayMembershipTest() throws Exception {
		//Testing to see if the correct tree is made from a comma tokentype
			var string45 = new Lexer("(1,0) in vegetables");
			var parser36 = new Parser(string45.Lex());
			assertEquals("Optional[Left:(Value:1 IN Value:0) IN\n"
					+ "Right:Variable:vegetables]", parser36.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception25 = ExpectedException.none(); 
	
	@Test
	public void MultiDimensionalArrayMembershipErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the comma tokentype
	
		exception25.expect(RuntimeException.class);
		exception25.expectMessage("No expression in index");
		
		var string45_2 = new Lexer("(1,) in vegetables");
		var parser36_2 = new Parser(string45_2.Lex());
		assertEquals("No expression in index", parser36_2.parseOperation().toString());
	}
	
	@Test
	public void LogicalANDTest() throws Exception {
		//Testing to see if the correct tree is made from the and tokentype
			var string46 = new Lexer("x && y");
			var parser37 = new Parser(string46.Lex());
			assertEquals("Optional[Left:Variable:x AND\n"
					+ "Right:Variable:y]", parser37.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception26 = ExpectedException.none(); 
	
	@Test
	public void LogicalANDErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the and tokentype
	
		exception26.expect(RuntimeException.class);
		exception26.expectMessage("No expression to logically assign");
		
		var string46_2 = new Lexer("x && ");
		var parser37_2 = new Parser(string46_2.Lex());
		assertEquals("No expression to logically assign", parser37_2.parseOperation().toString());
	}
	
	@Test
	public void LogicalORTest() throws Exception {
		//Testing to see if the correct tree is made from the or tokentype
			var string47 = new Lexer("a || b");
			var parser38 = new Parser(string47.Lex());
			assertEquals("Optional[Left:Variable:a OR\n"
					+ "Right:Variable:b]", parser38.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception27 = ExpectedException.none(); 
	
	@Test
	public void LogicalORErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the or tokentype
	
		exception27.expect(RuntimeException.class);
		exception27.expectMessage("No expression to logically assign");
		
		var string47_2 = new Lexer("x || ");
		var parser38_2 = new Parser(string47_2.Lex());
		assertEquals("No expression to logically assign", parser38_2.parseOperation().toString());
	}
		
	@Test
	public void TernaryTest() throws Exception {
		//Testing to see if the correct tree is made from a question tokentype
			var string46 = new Lexer("orphan ? parents_left : parents_died ");
			var parser37 = new Parser(string46.Lex());
			assertEquals("Optional[Ternary: Variable:orphan? Variable:parents_left: Variable:parents_died\n]", 
			parser37.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception28 = ExpectedException.none(); 
	
	@Test
	public void TernaryConditionalErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the question tokentype
	
		exception28.expect(RuntimeException.class);
		exception28.expectMessage("Empty conditional");
		
		var string46_2 = new Lexer("orphan ?  : parents_died ");
		var parser37_2 = new Parser(string46_2.Lex());
		assertEquals("Empty conditional", parser37_2.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception29 = ExpectedException.none(); 
	
	@Test
	public void TernaryElseErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's no else tokentype
	
		exception29.expect(RuntimeException.class);
		exception29.expectMessage("There's no else token");
		
		var string46_3 = new Lexer("orphan ?  parents_left parents_died");
		var parser37_3 = new Parser(string46_3.Lex());
		assertEquals("There's no else token", parser37_3.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception30 = ExpectedException.none(); 
	
	@Test
	public void TernaryElseConditionalErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the else tokentype
	
		exception30.expect(RuntimeException.class);
		exception30.expectMessage("Empty else conditional");
		
		var string46_4 = new Lexer("orphan ?  parents_left : ");
		var parser37_4 = new Parser(string46_4.Lex());
		assertEquals("Empty conditional", parser37_4.parseOperation().toString());
	}
	
	@Test
	public void ExponentialAssignmentTest() throws Exception {
		//Testing to see if the correct tree is made from a exponent assignment tokentype
			var string47 = new Lexer("2 ^= x");
			var parser38 = new Parser(string47.Lex());
			assertEquals("Optional[Target: Value:2 Expression: Left:Value:2 EXP\n"
						+ "Right:Variable:x]", parser38.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception31 = ExpectedException.none(); 
	
	@Test
	public void ExponentialAssignmentErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the exponent assignment tokentype
	
		exception31.expect(RuntimeException.class);
		exception31.expectMessage("No expression to exponent");
		
		var string47_2 = new Lexer("2 ^= ");
		var parser38_2 = new Parser(string47_2.Lex());
		assertEquals("No expression to exponent", parser38_2.parseOperation().toString());
	}
	
	@Test
	public void ModulusAssignmentTest() throws Exception {
		//Testing to see if the correct tree is made from a modulus assignment tokentype
			var string48 = new Lexer("3 %= 7");
			var parser39 = new Parser(string48.Lex());
			assertEquals("Optional[Target: Value:3 Expression: Left:Value:3 MOD\n"
						+ "Right:Value:7]", parser39.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception32 = ExpectedException.none(); 
	
	@Test
	public void ModulusAssignmentErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the modulus assignment tokentype
	
		exception32.expect(RuntimeException.class);
		exception32.expectMessage("No expression to modulus");
		
		var string48_2 = new Lexer("3 %= ");
		var parser39_2 = new Parser(string48_2.Lex());
		assertEquals("No expression to modulus", parser39_2.parseOperation().toString());
	}
	
	@Test
	public void DivisionAssignmentTest() throws Exception {
		//Testing to see if the correct tree is made from a division assignment tokentype
			var string49 = new Lexer("3 /= 7");
			var parser40 = new Parser(string49.Lex());
			assertEquals("Optional[Target: Value:3 Expression: Left:Value:3 DIV\n"
						+ "Right:Value:7]", parser40.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception33 = ExpectedException.none(); 
	
	@Test
	public void DivisionAssignmentErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the division assignment tokentype
	
		exception33.expect(RuntimeException.class);
		exception33.expectMessage("No expression to divide");
		
		var string49_2 = new Lexer("3 /= ");
		var parser40_2 = new Parser(string49_2.Lex());
		assertEquals("No expression to divide", parser40_2.parseOperation().toString());
	}
	
	@Test
	public void MultiplicationAssignmentTest() throws Exception {
		//Testing to see if the correct tree is made from a multiplication assignment tokentype
			var string50 = new Lexer("a *= b");
			var parser41 = new Parser(string50.Lex());
			assertEquals("Optional[Target: Variable:a Expression: Left:Variable:a MULT\n"
						+ "Right:Variable:b]", parser41.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception34 = ExpectedException.none(); 
	
	@Test
	public void MultiplicationAssignmentErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the multiplication assignment tokentype
	
		exception34.expect(RuntimeException.class);
		exception34.expectMessage("No expression to multiply");
		
		var string50_2 = new Lexer("a *= ");
		var parser41_2 = new Parser(string50_2.Lex());
		assertEquals("No expression to multiply", parser41_2.parseOperation().toString());
	}

	@Test
	public void AdditionAssignmentTest() throws Exception {
		//Testing to see if the correct tree is made from a addition assignment tokentype
			var string51 = new Lexer("a += b");
			var parser42 = new Parser(string51.Lex());
			assertEquals("Optional[Target: Variable:a Expression: Left:Variable:a ADD\n"
						+ "Right:Variable:b]", parser42.parseOperation().toString());
	}
		
	@Rule
	public ExpectedException exception35 = ExpectedException.none(); 
	
	@Test
	public void AdditionAssignmentErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the addition assignment tokentype
	
		exception35.expect(RuntimeException.class);
		exception35.expectMessage("No expression to add");
		
		var string51_2 = new Lexer("a += ");
		var parser42_2 = new Parser(string51_2.Lex());
		assertEquals("No expression to add", parser42_2.parseOperation().toString());
	}
	
	@Test
	public void SubtractionAssignmentTest() throws Exception {
		//Testing to see if the correct tree is made from a subtraction assignment tokentype
			var string52 = new Lexer("c -= d");
			var parser43 = new Parser(string52.Lex());
			assertEquals("Optional[Target: Variable:c Expression: Left:Variable:c SUB\n"
						+ "Right:Variable:d]", parser43.parseOperation().toString());
	}
	
	@Rule
	public ExpectedException exception36 = ExpectedException.none(); 
	
	@Test
	public void SubtractionAssignmentErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the subtraction assignment tokentype
	
		exception36.expect(RuntimeException.class);
		exception36.expectMessage("No expression to subtract");
		
		var string52_2 = new Lexer("c -= ");
		var parser43_2 = new Parser(string52_2.Lex());
		assertEquals("No expression to subtract", parser43_2.parseOperation().toString());
	}
	
	@Test
	public void AssignmentTest() throws Exception {
		//Testing to see if the correct tree is made from a assignment tokentype
			var string53 = new Lexer("ten = 10");
			var parser44 = new Parser(string53.Lex());
			assertEquals("Optional[Target: Variable:ten Expression: Left:Variable:ten ASSIGN\n"
						+ "Right:Value:10]", parser44.parseOperation().toString());
	}
		
	@Rule
	public ExpectedException exception37 = ExpectedException.none(); 
	
	@Test
	public void AssignmentErrorTest() throws Exception {
		//Testing to see if the an exception occurs if there's an Optional.empty() after the assignment tokentype
	
		exception37.expect(RuntimeException.class);
		exception37.expectMessage("No expression to assign");
		
		var string53_2 = new Lexer("ten = ");
		var parser44_2 = new Parser(string53_2.Lex());
		assertEquals("No expression to assign", parser44_2.parseOperation().toString());
	}
	
	
//Parser 4 Tests
	
	@Test
	public void AWKFileTest1() throws Exception {
	//Testing to see if parse block and function call is parsed correctly
		var AWKLex1 = new Lexer ("BEGIN{ sum += $3 } END { print (\"Sum:\", sum) }");
		var AWKparser1 = new Parser(AWKLex1.Lex());
		assertEquals("BEGIN: [Statements: [Target: Variable:sum Expression: Left:Variable:sum ADD\n"
				+ "Right:(Optional[Left:Value:3 DOLLAR\n])] and Condition: Optional.empty]\n"
				+ "FUNCTION: []\n" + "BLOCK: []\n" 
				+ "END: [Statements: [PRINT ([Value:\"Sum:\" Variable:sum])\n"
				+ "] and Condition: Optional.empty]\n", AWKparser1.Parse().toString());
	}
		
	@Test
	public void AWKFileTest2() throws Exception {
	//Testing to see if while is parsed correctly
		var AWKLex2 = new Lexer("BEGIN {i = 0;};\n"
							   + " {While (i < 10); {"
							   + "print(i);}\n"
							   + "}");
		var AWKparser2 = new Parser(AWKLex2.Lex());
		assertEquals("BEGIN: [Statements: [Target: Variable:i Expression: Left:Variable:i ASSIGN\n"
					+ "Right:Value:0] and Condition: Optional.empty]\n"
					+ "FUNCTION: []\n"
					+ "BLOCK: [Statements: [WHILECondition: Left:Variable:i L_THAN\n"
					+ "Right:Value:10 Statement:Statements: [PRINT ([Variable:i])\n"
					+ "] and Condition: Optional.empty\n"
					+ "] and Condition: Optional.empty]\n"
					+ "END: []\n",AWKparser2.Parse().toString());
	}
	
	@Test
	public void AWKFileTest3 () throws Exception {
	//Testing to see if for and if are parsed correctly
		var AWKLex3 = new Lexer("{ count = 100;\n"
							   + "for (i = 0; i >= count; i++); {\n"
							   + "printf(i + count)"
							   + "if (i == count) {"
							   + "break;}"
							   + "print(\" \")}"
							   + "}");
		var AWKparser3 = new Parser(AWKLex3.Lex());
		assertEquals("BEGIN: []\n" + "FUNCTION: []\n"
				+ "BLOCK: [Statements: [Target: Variable:count Expression: Left:Variable:count ASSIGN\n"
				+ "Right:Value:100, FOR Initialization: Target: Variable:i Expression: Left:Variable:i ASSIGN\n"
				+ "Right:Value:0 Condition: Left:Variable:i G_EQUAL\n"
				+ "Right:Variable:count Increment: Left:Variable:i POST_INC\n"
				+ " Statement:Statements: [PRINTF ([Left:Variable:i ADD\n"
				+ "Right:Variable:count])\n"
				+ ", Conditions:[Left:Variable:i EQUAL\n"
				+ "Right:Variable:count] Statements:[Statements: [CONTINUE\n"
				+ "] and Condition: Optional.empty], PRINT ([Value:\" \"])\n"
				+ "] and Condition: Optional.empty\n"
				+ "] and Condition: Optional.empty]\n"
				+ "END: []\n", AWKparser3.Parse().toString());
	}
	
	@Test
	public void AWKFileTest4() throws Exception {
	//Testing to see if do while, continue and retuned are parsed correctly
		var AWKLex4 = new Lexer("BEGIN{\"Hello\" `World`\n"
							   + "num = 0;}\n"
							   + "{do {print(\"clap\", num)"
							   + "num += 10;"
							   + "if (num == 10) continue; "
							   + "else {return (\"Bye\")}"
							   + "}while (num != 0);\n"
							   + "}; ");
		var AWKparser4 = new Parser(AWKLex4.Lex());
		assertEquals("BEGIN: [Statements: [Value:\"Hello\", Value: `World`\n"
				+ ", Target: Variable:num Expression: Left:Variable:num ASSIGN\n"
				+ "Right:Value:0] and Condition: Optional.empty]\n"
				+ "FUNCTION: []\n"
				+ "BLOCK: [Statements: [DO Statement:Statements: [PRINT ([Value:\"clap\" Variable:num])\n"
				+ ", Target: Variable:num Expression: Left:Variable:num ADD\n"
				+ "Right:Value:10, null] and Condition: Optional.emptyWHILE Condition: Left:Variable:num N_EQUAL\n"
				+ "Right:Value:0\n"
				+ "] and Condition: Optional.empty]\n"
				+ "END: []\n",AWKparser4.Parse().toString());
	}
	
	@Test 
	public void AWKFileTest5() throws Exception {
	//Testing to see if the linked if nodes are parsed correctly
		var AWKLex5 = new Lexer ("{i = 0;"
								+ "	while (i != 20) {"
								+ "		if (i == 10) {"
								+ "			delete (i);}"
								+ "		else if (i == 16) {"
								+ "			print(\"I Love You\");}"
								+ "		else {"
								+ "			i+= 3;}"
								+ "	}"
								+ "}");
		var AWKparser5 = new Parser(AWKLex5.Lex());
		assertEquals("BEGIN: []\n"
				+ "FUNCTION: []\n"
				+ "BLOCK: [Statements: [Target: Variable:i Expression: Left:Variable:i ASSIGN\n"
				+ "Right:Value:0, WHILECondition: Left:Variable:i N_EQUAL\n"
				+ "Right:Value:20 Statement:Statements: [Conditions:[Left:Variable:i EQUAL\n"
				+ "Right:Value:10, Left:Variable:i EQUAL\n"
				+ "Right:Value:16] Statements:[Statements: [DELETE (Variable:i)\n"
				+ "] and Condition: Optional.empty, Statements: [PRINT ([Value:\"I Love You\"])\n"
				+ "] and Condition: Optional.empty, Statements: [Target: Variable:i Expression: Left:Variable:i ADD\n"
				+ "Right:Value:3] and Condition: Optional.empty]] and Condition: Optional.empty\n"
				+ "] and Condition: Optional.empty]\n"
				+ "END: []\n",AWKparser5.Parse().toString());
	}
	
	@Test
	public void AWKFileTest6 () throws Exception {
	//Testing to see if for and if are parsed correctly
		var AWKLex6 = new Lexer("{ count = 100;\n"
							   + "for (apples in fruits); { 1 + 1 \n} }");
		var AWKparser6 = new Parser(AWKLex6.Lex());
		assertEquals("BEGIN: []\n" + "FUNCTION: []\n"
				+ "BLOCK: [Statements: [Target: Variable:count Expression: Left:Variable:count ASSIGN\n"
				+ "Right:Value:100, FOR Initialization: Target: Variable:i Expression: Left:Variable:i ASSIGN\n"
				+ "Right:Value:0 Condition: Left:Variable:i G_EQUAL\n"
				+ "Right:Variable:count Increment: Left:Variable:i POST_INC\n"
				+ " Statement:Statements: [PRINTF ([Left:Variable:i ADD\n"
				+ "Right:Variable:count])\n"
				+ ", Conditions:[Left:Variable:i EQUAL\n"
				+ "Right:Variable:count] Statements:[Statements: [CONTINUE\n"
				+ "] and Condition: Optional.empty], PRINT ([Value:\" \"])\n"
				+ "] and Condition: Optional.empty\n"
				+ "] and Condition: Optional.empty]\n"
				+ "END: []\n", AWKparser6.Parse().toString());
	}
}