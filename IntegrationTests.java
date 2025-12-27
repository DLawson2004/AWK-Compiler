import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedList;

import org.junit.Test;

public class IntegrationTests {
	
	
	
	@Test
	public void HelloWorldTest() throws Exception { 
		var Lexer1 = new Lexer("BEGIN {\n" + "    print \"Hello World\"\n" + "}\n" + "\n" + "END {\n"
							  + "    print \"Bye World\" \n" + "    print  1 + 1\n" + "    print  2 + 2\n"
							  + "}");
		
		var Parser1 = new Parser(Lexer1.Lex());
		var Pnode1 = Parser1.Parse();
		
		Path path1 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\PrintFile.awk");
		
		var Interpreter1 = new Interpreter(Pnode1, path1);
		Interpreter1.InterpretProgram(Pnode1);
	}
	
	@Test
	public void MathOperationsAndUserFunctionsTest() throws Exception{
		var Lexer2 = new Lexer("BEGIN {\r\n" + "a = 5\r\n" + "b = 10\r\n" + "\r\n"
				+ "printf (\"The amount of oranges are: %d\\n\", b)\r\n"
				+ "printf (\"The price of each orange is $%d\\n\", a)\r\n"
				+ "}\r\n" + "\r\n" + "function newStock (w, x, y, z) {\r\n"
				+ "y = y * z\r\n" + "w = w - x/z\r\n" + "\r\n"
				+ "printf \"\\n\"\r\n"
				+ "printf \"The new stock of oranges is: %d\\n\", y\r\n"
				+ "printf \"The new cost of oranges is $%d\\n\", w \r\n"
				+ "printf \"\\n\"\r\n" + "printf \"\\n\"\r\n"
				+ "\r\n"
				+ "ty = y\r\n"
				+ "y = y ^ z * x\r\n"
				+ "w = w + ty - w/z\r\n"
				+ "\r\n"
				+ "printf \"The new stock of oranges in the next 3 years is: %d\\n\", y\r\n"
				+ "printf \"The new cost of oranges in the next 3 year is $%d\\n\", w \r\n"
				+ "}\r\n"
				+ "\r\n"
				+ "END {\r\n"
				+ "w = 5; x = 4\r\n"
				+ "y = 10; z = 2\r\n"
				+ "\r\n"
				+ "newStock(w,x,y,z)\r\n"
				+ "}");

		var Parser2 = new Parser(Lexer2.Lex());
		var Pnode2 = Parser2.Parse();

		Path path2 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\OrangeShop.awk");

		var Interpreter2 = new Interpreter(Pnode2, path2);
		Interpreter2.InterpretProgram(Pnode2);
	}
	
	
	@Test 
	public void LoopsandConditionalBlocksTest() throws Exception {
		var Lexer3 = new Lexer("BEGIN {count = 0;\r\n"
				+ "while (count < 10) {\r\n"
				+ "print \"This was fun\"\r\n"
				+ "count++;\r\n"
				+ "}\r\n"
				+ "}\r\n"
				+ "\r\n"
				+ "\r\n"
				+ "END {\r\n"
				+ "print \r\n"
				+ "sum = 0;\r\n"
				+ "for (i = 0; i <= 20; i+=2) {\r\n"
				+ "\r\n"
				+ "sum += i;\r\n"
				+ "print sum\r\n"
				+ "}\r\n"
				+ "\r\n"
				+ "}");
		var Parser1 = new Parser(Lexer3.Lex());
		var Pnode1 = Parser1.Parse();
		
		Path path1 = Paths.get("C:\\Users\\dlaws\\eclipse-workspace\\DeAndre Lawson - ICSI 311\\src\\PrintFile.awk");
		
		var Interpreter1 = new Interpreter(Pnode1, path1);
		Interpreter1.InterpretProgram(Pnode1);
	}
	
	
	
}
