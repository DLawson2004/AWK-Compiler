import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import junit.framework.Assert;

public class LexerUnitTest {
	
	@Rule 
	public ExpectedException exception = ExpectedException.none();
	
	@Test 
	public void WORDAndNUMBERTokenTest() throws Exception  {
	//Testing to see If the WORD and NUMBER Tokens are correct and to 
	//see if the expected error happens when you have two decimals in a number
		Lexer string1 = new Lexer("Hello class of 2027");
		string1.Lex();
  		assertEquals("(WORD, Hello)",string1.Lex().get(0).toString());
		assertEquals("(WORD, class)",string1.Lex().get(1).toString());
		assertEquals("(NUMBER, 2027)",string1.Lex().get(3).toString());
		
		exception.expect(RuntimeException.class);
		exception.expectMessage("Wrong character used. Try again.");
		
		Lexer string2 = new Lexer("Saldy only 85.3 sorry 83.57.5");
		assertEquals("Wrong character used. Try again.", string2.Lex().toString());
	}
	
	@Test
	public void _INWordsTest() throws Exception {
	//Testing to see if underscores before words and in words become apart of the WORD token
		Lexer string3 = new Lexer("This_ is _the third test");
		string3.Lex();
		assertEquals("(WORD, This_)",string3.Lex().get(0).toString());
		assertEquals("(WORD, is)",string3.Lex().get(1).toString());
		assertEquals("(WORD, _the)",string3.Lex().get(2).toString());
	}

	@Test
	public void wordsInNumberSingleLineTest() throws Exception{
	//Testing if numbers that are after letters become apart of the WORD token
		Lexer string6_4 = new Lexer ("Dre23.82 32in442 side23 42.sentence");
		string6_4.Lex();
		assertEquals("(WORD, Dre23)", string6_4.Lex().get(0).toString());
		assertEquals("(NUMBER, .82)", string6_4.Lex().get(1).toString());
		assertEquals("(NUMBER, 42.)",string6_4.Lex().get(5).toString());
	}
	
	@Test 
	public void SEPERATORTokenTest() throws Exception {
	//Testing if the SEPERATOR token is formed and if other whitespaces are ignored
		Lexer string7 = new Lexer("Hi\n How are \r you \n");
		string7.Lex();
		assertEquals("(SEPERATOR)", string7.Lex().get(1).toString());
		assertEquals("(SEPERATOR)", string7.Lex().get(5).toString());
		
		Lexer string7_2 = new Lexer("\n");
		assertEquals("(SEPERATOR)", string7_2.Lex().get(0).toString());
	}

	@Test
	public void TokenListSingleLineTest() throws Exception {
	//Testing all tokens in a single line
		Lexer string9 = new Lexer("Comp Sci 200\n191 is a grea_t class \t");
		string9.Lex();
		assertEquals("(WORD, Comp)",string9.Lex().get(0).toString());
		assertEquals("(NUMBER, 200)",string9.Lex().get(2).toString());
		assertEquals("(SEPERATOR)",string9.Lex().get(3).toString());
		assertEquals("(WORD, grea_t)",string9.Lex().get(7).toString());		
		}
	
	@Rule 
	public ExpectedException exception2 = ExpectedException.none();
	
	@Test
	public void ExceptionSingleLineTest() throws Exception {
	//Testing if the expected error happens if characters that are not meant to be 
	//ingored or apart of a token are entered in a file.
		exception2.expect(RuntimeException.class);
		exception2.expectMessage("Wrong character used. Try again.");
		
		Lexer string9 = new Lexer("1933!@((words_/");
		assertEquals("Wrong character used. Try again.", string9.Lex().toString());
	}
	
	

	@Test
	public void TokenMultiLineTest() throws Exception {
	//Testing if all tokens are correct in a multi line file
		Lexer string11 = new Lexer ("We are the champ1on5\n "
				   					+ "My friend5 we will keep\t "
				   					+ "fighting\n till the endddddddd\n"
				   					+ "W3 AR3 TH3 CHAMP10N5 OF 2026.003");
		string11.Lex();
		assertEquals("(WORD, are)",string11.Lex().get(1).toString());
		assertEquals("(WORD, champ1on5)",string11.Lex().get(3).toString());
		assertEquals("(SEPERATOR)",string11.Lex().get(4).toString());
		assertEquals("(SEPERATOR)",string11.Lex().get(11).toString());
		assertEquals("(WORD, W3)",string11.Lex().get(16).toString());
		assertEquals("(NUMBER, 2026.003)",string11.Lex().get(21).toString());
	}
	
	@Rule 
	public ExpectedException exception3 = ExpectedException.none();
	
	@Test
	public void ExceptionsMultiLineTest() throws Exception {
	//Testing if all toekns are correct and if the expected error will occur 
	//in the multi line file
		Lexer string12 = new Lexer("Hi I am Pablo\r\n"
								  + "My name is Tyrone\r\n"
								  + "I am Uniqua\r\n"
								  + "I am Tasha\r\n"
								  + "And my name is Austin\r\n"
								  + "And we are\r\n"
								  + "Your backyard friends the Backyardigans");
		string12.Lex();
		assertEquals("(WORD, I)",string12.Lex().get(1).toString());
		assertEquals("(WORD, Uniqua)",string12.Lex().get(12).toString());
		assertEquals("(SEPERATOR)",string12.Lex().get(23).toString());
		
		exception3.expect(RuntimeException.class);
		exception3.expectMessage("Wrong character used. Try again.");
		
		Lexer string12_2 = new Lexer("Hi, I'm Pablo\r\n"
									+ "My name's Tyrone\r\n"
									+ "I'm Uniqua\r\n"
									+ "I'm Tasha\r\n"
									+ "And my name's Austin\r\n"
									+ "And we're...\r\n"
									+ "Your backyard friends, the Backyardigans\r\n");	
		assertEquals("Wrong character used. Try again.", string12_2.Lex().toString());
	}	
	
	@Test
	public void TOKENHashMapSingleLineTest() throws Exception {
	//Testing to see if certain words form their respective tokens or a WORD token
		Lexer string13 = new Lexer("Hello America, for I am here to begin the takeover");
		string13.Lex();
		assertEquals("(WORD, America)",string13.Lex().get(1).toString());
		assertEquals("(FOR)",string13.Lex().get(3).toString());
		assertEquals("(BEGIN)",string13.Lex().get(8).toString());	
	}
	
	@Rule 
	public ExpectedException exception4 = ExpectedException.none();
	
	
	@ Test
	public void StringLiteralSingleLineTest() throws Exception {
	//Testing String Literals and whether an exception will happen within certain conditions 
		Lexer string14 = new Lexer("\"He said hi :)\" she told us");
		string14.Lex();
		assertEquals("(STRINGLITERALS, \"He said hi :)\")", string14.Lex().get(0).toString());
		
		
		exception4.expect(RuntimeException.class);
		exception4.expectMessage("Wrong character used. Try again.");
		
		Lexer string14_2 = new Lexer ("Well then \" shy why bye guy");
		assertEquals("Wrong character used. Try again.", string14_2.Lex().toString());
		
		var string14_3 = new Lexer("\"She said, \\”hello there\\” and then she left.\";)" );
		assertEquals("(STRINGLITERALS, \\\"She said, \\\\”hello there\\\\” and then she left.\\\";))", string14.Lex().get(0).toString());
	}
	
	@Rule 
	public ExpectedException exception5 = ExpectedException.none();
	
	@Test 
	public void HandlePatternSingleLineTest() throws Exception {
		//Testing Patterns and whether an exception will happen within certain conditions 
		Lexer string15 = new Lexer ("Amelia wanted the `ResNet` password");
		string15.Lex();
		assertEquals("(WORD, Amelia)", string15.Lex().get(0).toString());
		assertEquals("(PATTERN, `ResNet`)", string15.Lex().get(3).toString());
		
		Lexer string15_2 = new Lexer("The `Quadrilateral Information Office` at `Dutch Quad` is not bad to be");
		string15_2.Lex();
		assertEquals("(PATTERN, `Quadrilateral Information Office`)", string15_2.Lex().get(1).toString());
		assertEquals("(PATTERN, `Dutch Quad`)", string15_2.Lex().get(3).toString());
		
		exception5.expect(RuntimeException.class);
		exception5.expectMessage("Wrong character used. Try again.");
		
		Lexer string15_3 = new Lexer("The `Bank of America` at `Albany is not bad to be");
		string15_3.Lex();
		assertEquals("Wrong character used. Try again.", string15_3.Lex().toString());
	}
	
	
	@Test
	public void SymbolTokenSingleLineTest() throws Exception {
		//Testing respective SYMBOL tokens within their respective hashmaps
		Lexer string16 = new Lexer("The skeleton ! ++ had  >= skeletons of == own in {the closet.");
		string16.Lex();
		assertEquals("(NOT)", string16.Lex().get(2).toString());
		assertEquals("(INCREMENT)", string16.Lex().get(3).toString());
		assertEquals("(GREATER_EQUAL)", string16.Lex().get(5).toString());
		assertEquals("(EQUAL_TO)", string16.Lex().get(8).toString());
		assertEquals("(OPEN_CURLYBRACKET)", string16.Lex().get(11).toString());
	}
	
	
	@Test
	public void BasicAWKProgramTest() throws Exception {
	//Testing against a basic AWK Program
		Lexer string17 = new Lexer("BEGIN {print \"TESTING SAMPLE PROGRAM 1.\"; print \"\"}\r\n"
				                      + "    { \r\n"
				                      + "        for (i = 1;  i <= NF; i = i + 1) n = n + 1\r\n"
				                      + "    }\r\n"
				                      + "END {print n, \" words\"}\r\n"
				                      + "    ");
		string17.Lex();
		assertEquals("(BEGIN)", string17.Lex().get(0).toString());
		assertEquals("(STRINGLITERALS, \"\")", string17.Lex().get(6).toString());
		assertEquals("(OPEN_CURLYBRACKET)", string17.Lex().get(1).toString());
		assertEquals("(PRINT)", string17.Lex().get(2).toString());
		assertEquals("(STRINGLITERALS, \"TESTING SAMPLE PROGRAM 1.\")", string17.Lex().get(3).toString());
		assertEquals("(FOR)", string17.Lex().get(11).toString());
		assertEquals("(LESS_EQUAL)", string17.Lex().get(18).toString());
		assertEquals("(SEPERATOR)", string17.Lex().get(20).toString());
		assertEquals("(END)", string17.Lex().get(35).toString());
		
	}
	
	
	@Test
	public void BasicAWKProgromWithCommentsTest() throws Exception {
		//Testing against a basic AWK Program with comments included
		var string18 = new Lexer("BEGIN {FS = \",\"; print \"TESTING SAMPLE PROGRAM 2.\"; print \"\"}\r\n"
				                  + "#This is for the second sample program\n"
				                  +"	{sum = 0\r\n"
				                  + "	for (i = 1; i<= NF; i = i + 1) sum = sum + $i\r\n"
				                  + "		totalSum = totalSum + sum\r\n"
				                  + "		print \"Line\", NR \":\",sum\r\n"
				                  + "	}\r\n"
				                  + "END {print \"Grand Total:\", totalSum}");
		
		string18.Lex();
		assertEquals("(OPEN_CURLYBRACKET)", string18.Lex().get(13).toString());
	}
	
	

	@Rule 
	public ExpectedException exception6 = ExpectedException.none();
	
	@Test
	public void ExceptionTestWithAWKProgram() throws Exception {
	//Testing against two AWK Programs. One has no errors and the other does, in which the latter should cause an exception.
		var string19 = new Lexer("# This is an awk program that counts lines, words, and characters in a file\r\n"
								  + "# Usage: awk -f count.awk filename\r\n"
								  + "\r\n"
								  + "# Initialize the variables to zero\r\n"
								  + "BEGIN {\r\n"
								  + "  lines = 0\r\n"
								  + "  words = 0\r\n"
								  + "  chars = 0\r\n"
								  + "}\r\n"
								  + "\r\n"
								  + "# For each line in the file, increment the line count and add the number of words and characters in the line\r\n"
								  + "{\r\n"
								  + "  lines++\r\n"
								  + "  words += NF\r\n"
								  + "  chars += length($0) + 1 # Add one for the newline character\r\n"
								  + "}\r\n"
								  + "\r\n"
								  + "# At the end of the file, print the results\r\n"
								  + "END {\r\n"
								  + "  print \"Lines:\", lines\r\n"
								  + "  print \"Words:\", words\r\n"
								  + "  print \"Characters:\", chars\r\n"
								  + "}\r\n"
								  + "");
		
		assertEquals("(BEGIN)", string19.Lex().get(1).toString());
		assertEquals("(INCREMENT)", string19.Lex().get(22).toString());
		assertEquals("(DOLLAR)", string19.Lex().get(32).toString());
		assertEquals("(END)", string19.Lex().get(40).toString());
		assertEquals("(SEPERATOR)", string19.Lex().get(59).toString());

		exception6.expect(RuntimeException.class);
		exception6.expectMessage("Wrong character used. Try again.");
		
		
		var string19_2 = new Lexer("\"# This is an awk program that counts lines, words, and characters in a file\r\n"
									+ "	# Usage: awk -f count.awk filename\r\n"
									+ " \r\n"
									+ "	# Initialize the variables to zero\r\n"
									+ "	BEGIN {\r\n"
									+ " lines = 0\r\n"
									+ " words = 0\r\n"
									+ " chars = 0\r\n"
									+ "	}\r\n"
									+ "	\r\n"
									+ "	# For each line in the file, increment the line count and add the number of words and characters in the line\r\n"
									+ " { @@\r\n"
									+ " lines++\r\n"
									+ " words += NF\r\n"
									+ " chars += length($0) + 1 # Add one for the newline character\r\n"
									+ "}\r\n");
		
		assertEquals("Wrong character used. Try again.", string19_2.Lex().toString());
		
	}
	
	
}
