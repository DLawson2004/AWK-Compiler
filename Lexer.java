import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.LinkedList;

public class Lexer {

	private TokenType tokentype; //Used to form the token in the LinkedList
	private int lineNumber, charPosition; //These integers are the line number and character position of the file
	private StringManager stringHandler; //File that is being read by the Lexer.
	private LinkedList <Token> tokenList; //A Linked List is created to get the tokens within the AWK file
	private boolean periodEntered = false; //Checking if a period was entered before in the file
	private HashMap <String, TokenType> tokenHash, oneSymbolHash, twoSymbolHash; //Hashmaps are created for different tokens withtin the AWK File
	
	public Lexer (String AWKfile) {
		this.stringHandler = new StringManager(AWKfile);
		lineNumber = 1; 
		charPosition = 0;
		tokenList = new LinkedList<Token>();
		tokenHash = new HashMap<String, TokenType>(); 
		oneSymbolHash = new HashMap<String, TokenType>();
		twoSymbolHash = new HashMap<String, TokenType>();
		populateTokenHash();
		populateOneSymbolHash();
		populateTwoSymbolHash();	
	}
	
	public LinkedList <Token> Lex() throws Exception{
	//This method is used to create a linked list of tokens by reading the characters throughout the file
		
		Token newToken;
		
		if (stringHandler.IsDone()) {
			return tokenList;
		}
		
		while (!stringHandler.IsDone()) {
			stringHandler.Peek(0);
			
			if (Character.isWhitespace(stringHandler.Peek(0))) {
				
				if (stringHandler.Peek(0) == ' ' || stringHandler.Peek(0) == '\t' || stringHandler.Peek(0) == '\r') {
				//If these whitespaces are in the file, they should be skipped
					stringHandler.GetChar();
					charPosition++;
					
					if (stringHandler.IsDone()) {
						break;
					}
				}
				
				else if (stringHandler.Peek(0) == '\n') {
					newToken = new Token(TokenType.SEPERATOR, lineNumber, charPosition);
					tokenList.add(newToken);
					stringHandler.GetChar();
					lineNumber++;
					charPosition = 0;
				
					if (stringHandler.IsDone()) {
						break;
					}		
				}		
			}
			
			else if (Character.isAlphabetic(stringHandler.Peek(0)) || stringHandler.Peek(0) =='_') {
				newToken = ProcessWORD();
				tokenList.add(newToken);
				
				if (stringHandler.IsDone()) {
					break;
				}	
			}
			
			else if (Character.isDigit(stringHandler.Peek(0)) || stringHandler.Peek(0) == '.') {
				newToken = ProcessNUMBER();
				tokenList.add(newToken);
				
				if (stringHandler.IsDone()) {
					break;
				}
				
				if (stringHandler.Peek(0) == '.') {
					
					if (periodEntered == false) {
						periodEntered = true;
					}
					
					else {
					//Throws exception if there's two periods ina a number
						throw new RuntimeException ("Wrong character used. Try again.");
					}
				}
				periodEntered = false;
			}
			
			else if (stringHandler.Peek(0) == '#') {
				while (stringHandler.Peek(0) != '\n') {
					stringHandler.GetChar();
					stringHandler.Peek(0);
				}
				stringHandler.GetChar();
				lineNumber++;
				charPosition = 0;
			}
			
			else if(stringHandler.Peek(0) == '"'){
				newToken = HandleStringLiteral();
				tokenList.add(newToken);
				 
				 if (stringHandler.IsDone()) {
						break;
					}
			}
			
			else if (stringHandler.Peek(0) == '`') {
				newToken = HandlePattern();
				tokenList.add(newToken);
				
				if (stringHandler.IsDone()) {
					break;
				}
			}
			
			else if (oneSymbolHash.containsKey(stringHandler.PeekString(1)) ||twoSymbolHash.containsKey(stringHandler.PeekString(2))) {
				newToken = processSymbol();
				tokenList.add(newToken);
				
				if (stringHandler.IsDone()) {
					break;
				}
			}
			
			else {
			//Throws an exception when a character that doesn't fall under any of the categories above is read.
				throw new RuntimeException ("Wrong character used. Try again."); 	
			}	
		}
		
		return tokenList;
	}
	
	public Token ProcessWORD() {
	//This method creates a WORD token and returns it to the Lex() method
		String word = "";
		
		while (Character.isAlphabetic(stringHandler.Peek(0)) || Character.isDigit(stringHandler.Peek(0)) 
			|| stringHandler.Peek(0) == '_') {
			
			if (Character.isAlphabetic(stringHandler.Peek(0))) {
				word += String.valueOf(stringHandler.GetChar());
			}
			
			else if (Character.isDigit(stringHandler.Peek(0))) {
				word += String.valueOf(stringHandler.GetChar());
			}
			
			else if ((stringHandler.Peek(0)) == '_') {
				word += String.valueOf(stringHandler.GetChar());
			}
			
			charPosition++;
			
			if (stringHandler.IsDone()) {
				break;
			}
			stringHandler.Peek(0);
		}
		
		if (tokenHash.containsKey(word.toLowerCase())) {
		//checks to see if the string created is in the hashmap
			Token newWORD = new Token(TokenType.valueOf(word.toUpperCase()),lineNumber, charPosition);
			return newWORD;
		}
		
		Token newWORD = new Token (TokenType.WORD, lineNumber, charPosition, word);
		return newWORD;	
	}
	
	public Token ProcessNUMBER() {
	//This method creates a NUMBER token and returns it to the Lex() method
		String number = "";
		
		while(Character.isDigit(stringHandler.Peek(0)) ||  stringHandler.Peek(0) == '.') {
			
			if (Character.isDigit(stringHandler.Peek(0))) {
				number += String.valueOf(stringHandler.Peek(0));
				stringHandler.GetChar();
				charPosition++;
				
				if (stringHandler.IsDone()) {
					break;
				}
				
				stringHandler.Peek(0);		
			}
			
			else if (stringHandler.Peek(0) == '.') {
				if (periodEntered == false) {
				//checks if a period was entered for the token being created
					periodEntered = true;
				}
				
				else { 
					break; 
				}
				
				number += String.valueOf(stringHandler.Peek(0));
				stringHandler.GetChar();
				charPosition++;
				
				if (stringHandler.IsDone()) {
					break;
				}
					
				stringHandler.Peek(0);
			}	
		}
		
		Token newNUMBER = new Token(TokenType.NUMBER, lineNumber, charPosition,number);	
		return newNUMBER;
	}
	
	public Token HandleStringLiteral() {
	//This method creates a STRING LITERAL token and returns it to the Lex() method
		String stringLiteral = "";
		stringLiteral += String.valueOf(stringHandler.GetChar());
		charPosition++;
	
		while (stringHandler.Peek(0) != '\"') {
			stringLiteral += String.valueOf(stringHandler.GetChar());
			charPosition++;	
			
			if (stringHandler.IsDone() && stringHandler.Peek(-1) != '\"') {
			//Throws an exception if a String Literal opened/started but was not closed/ended by the time the AWK file is completely read 
				throw new RuntimeException ("Wrong character used. Try again.");
			}
					
			if (stringHandler.IsDone()) {
				break;
			}
				
			stringHandler.Peek(0);	
		}
		
		stringLiteral += String.valueOf(stringHandler.GetChar());
		charPosition++;
		
		Token newSTRINGLITERAL = new Token(TokenType.STRINGLITERALS,lineNumber,charPosition,stringLiteral);
		return newSTRINGLITERAL;	
	}
	
	public Token HandlePattern() {
	//This method creates a PATTERN token and returns it to the Lex() method
		String stringPattern = "";	
		stringPattern = String.valueOf(stringHandler.GetChar());
		charPosition++;
		
		while (stringHandler.Peek(0) != '`') {
			stringPattern += String.valueOf(stringHandler.GetChar());
			charPosition++;
			
			if (stringHandler.IsDone() && stringHandler.Peek(-1) != '`') {
			//Throws an exception if a Pattern opened/started but was not closed/ended by the time the AWK file is completely read
				throw new RuntimeException ("Wrong character used. Try again.");
			}
			
			if (stringHandler.IsDone()) {	
				break;
			}
			
			stringHandler.Peek(0);
		}
		
		stringPattern += String.valueOf(stringHandler.GetChar());
		charPosition++;
		
		Token newSTRINGPATTERN = new Token(TokenType.PATTERN,lineNumber,charPosition,stringPattern);
		return newSTRINGPATTERN;	
	}
	
	public Token processSymbol() {
	//This method creates one of the many tokens within two different hashmaps and returns it to the Lex() method
		Token newSYMBOL = null;
		
		if (stringHandler.Remainder().equals(stringHandler.PeekString(1))) {
		//Checks to see if the last character in the file is a part of the one symbol hashmap
			newSYMBOL = new Token (oneSymbolHash.get(stringHandler.PeekString(1)) , lineNumber, charPosition);
			charPosition++;
			stringHandler.GetChar();
		}
		
		else if (twoSymbolHash.containsKey(stringHandler.PeekString(2))) {
		//Checks to see whether there are two symbols within the substring and whether they are apart of the two symbol hashmap
			newSYMBOL = new Token (twoSymbolHash.get(stringHandler.PeekString(2)) , lineNumber, charPosition);
			charPosition += 2;
			stringHandler.Swallow(2);	
		}
		
		else if (oneSymbolHash.containsKey(stringHandler.PeekString(1))) {
		//Checks to see whether there is symbol within the substring and whether it is apart of the one symbol hashmap
			newSYMBOL = new Token (TokenType.SEPERATOR , lineNumber, charPosition);
			newSYMBOL = new Token (oneSymbolHash.get(stringHandler.PeekString(1)) , lineNumber, charPosition);	
			charPosition++;
			stringHandler.GetChar();	
		}
		return newSYMBOL;
	}
	
	public void populateTokenHash() {
		tokenHash.put("while", tokentype.WHILE);
		tokenHash.put("if", tokentype.IF);
		tokenHash.put("do", tokentype.DO);
		tokenHash.put("for", tokentype.FOR);
		tokenHash.put("break", tokentype.BREAK);
		tokenHash.put("continue", tokentype.CONTINUE);
		tokenHash.put("else", tokentype.ELSE);
		tokenHash.put("return", tokentype.RETURN);
		tokenHash.put("begin", tokentype.BEGIN);
		tokenHash.put("end", tokentype.END);
		tokenHash.put("print", tokentype.PRINT);
		tokenHash.put("printf", tokentype.PRINTF);
		tokenHash.put("next", tokentype.NEXT);
		tokenHash.put("in", tokentype.IN);
		tokenHash.put("delete", tokentype.DELETE);
		tokenHash.put("getline", tokentype.GETLINE);
		tokenHash.put("exit", tokentype.EXIT);
		tokenHash.put("nextfile", tokentype.NEXTFILE);
		tokenHash.put("function", tokentype.FUNCTION);		
	}
	
	public void populateTwoSymbolHash() {
		twoSymbolHash.put(">=", tokentype.GREATER_EQUAL);
		twoSymbolHash.put("++", tokentype.INCREMENT);
		twoSymbolHash.put("--", tokentype.DECREMENT);
		twoSymbolHash.put("<=", tokentype.LESS_EQUAL);
		twoSymbolHash.put("==", tokentype.EQUAL_TO);
		twoSymbolHash.put("!=", tokentype.NOT_EQUAL_TO);
		twoSymbolHash.put("^=", tokentype.EXP_ASSIGN);
		twoSymbolHash.put("%=", tokentype.MOD_ASSIGN);
		twoSymbolHash.put("*=", tokentype.MULT_ASSIGN);
		twoSymbolHash.put("/=", tokentype.DIV_ASSIGN);
		twoSymbolHash.put("+=", tokentype.ADD_ASSIGN);
		twoSymbolHash.put("-=", tokentype.SUB_ASSIGN);
		twoSymbolHash.put("!~", tokentype.DOES_NOT_MATCH);
		twoSymbolHash.put("&&", tokentype.AND);
		twoSymbolHash.put(">>", tokentype.APPEND);
		twoSymbolHash.put("||", tokentype.OR);
	}

	public void populateOneSymbolHash() {
		oneSymbolHash.put("{", tokentype.OPEN_CURLYBRACKET);
		oneSymbolHash.put("}", tokentype.CLOSED_CURLYBRACKET);
		oneSymbolHash.put("[", tokentype.OPEN_BRACKET);
		oneSymbolHash.put("]", tokentype.CLOSED_BRACKET);
		oneSymbolHash.put("(", tokentype.OPEN_PARENTHESIS);
		oneSymbolHash.put(")", tokentype.CLOSED_PARENTHESIS);
		oneSymbolHash.put("$", tokentype.DOLLAR);
		oneSymbolHash.put("~", tokentype.MATCH);
		oneSymbolHash.put("=", tokentype.ASSIGNMENT);
		oneSymbolHash.put("<", tokentype.LESS_THAN);
		oneSymbolHash.put(">", tokentype.GREATER_THAN);
		oneSymbolHash.put("!", tokentype.NOT);
		oneSymbolHash.put("+", tokentype.ADDITION);
		oneSymbolHash.put("^", tokentype.EXPONENT);
		oneSymbolHash.put("-", tokentype.SUBTRACTION);
		oneSymbolHash.put("?", tokentype.QUESTION);
		oneSymbolHash.put(":", tokentype.ELSE);
		oneSymbolHash.put("*", tokentype.MULTIPLICATION);
		oneSymbolHash.put("/", tokentype.DIVISION);
		oneSymbolHash.put("%", tokentype.MODULUS);
		oneSymbolHash.put(";", tokentype.SEPERATOR);
		oneSymbolHash.put("\n", tokentype.SEPERATOR);
		oneSymbolHash.put("|", tokentype.VERTICAL_LINE);
		oneSymbolHash.put(",", tokentype.COMMA);
	}	
}
