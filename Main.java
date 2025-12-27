import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedList;

public class Main {

	public static void main (String[] args) throws Exception{
		
		for (int i = 0; i < args.length;i++) {
		//Loops until the count is equal to the arguments within the commamd line. 
			Path myfile = Paths.get(args[i]); 
			String fileContent = new String(Files.readAllBytes(myfile));
			
			Lexer myLex = new Lexer (fileContent);
			LinkedList<Token> tokenLinkedList = myLex.Lex();

			System.out.println(tokenLinkedList);
			System.out.println();
			
			Parser parser = new Parser(tokenLinkedList);
			var ParseNode = parser.Parse();
			
			System.out.println(ParseNode.toString());
			System.out.println();
			
			
			Interpreter interpreter = new Interpreter(ParseNode, myfile);
			interpreter.InterpretProgram(ParseNode);
		}
	}
}
