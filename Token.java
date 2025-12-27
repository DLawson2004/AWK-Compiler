
enum TokenType {WORD, NUMBER, SEPERATOR, WHILE, IF, DO, FOR, BREAK, CONTINUE, ELSE, RETURN, BEGIN, END, 
				PRINT, PRINTF, NEXT, IN, DELETE, GETLINE, EXIT, NEXTFILE, FUNCTION, STRINGLITERALS, PATTERN, 
				GREATER_EQUAL, INCREMENT, DECREMENT, LESS_EQUAL, EQUAL_TO, NOT_EQUAL_TO, EXP_ASSIGN, MOD_ASSIGN,
				MULT_ASSIGN, DIV_ASSIGN, ADD_ASSIGN, SUB_ASSIGN, EXPONENT, MODULUS, MULTIPLICATION, DIVISION, 
				ADDITION, SUBTRACTION, DOES_NOT_MATCH, AND, APPEND, OR, OPEN_CURLYBRACKET, CLOSED_CURLYBRACKET, 
			   OPEN_BRACKET, CLOSED_BRACKET, OPEN_PARENTHESIS, CLOSED_PARENTHESIS, DOLLAR, MATCH, ASSIGNMENT, 
			   LESS_THAN, GREATER_THAN, NOT, QUESTION, VERTICAL_LINE, COMMA}

public class Token {
	
	private TokenType tokentype;
	private String value;
	private int lineNumber;
	private int charPosition;
	
	public Token (TokenType tokentype, int lineNumber, int charPosition) {
	//Constructor that does not include the value of the token
		this.tokentype = tokentype;
		this.lineNumber = lineNumber;
		this.charPosition = charPosition;	
	}
	
	public Token(TokenType tokentype, int lineNumber, int charPosition, String value) { 
	//Constructor that includes the value of the token
		this.tokentype = tokentype;
		this.lineNumber = lineNumber;
		this.charPosition = charPosition;
		this.value = value;
	}
	
	
	public TokenType getTokenType () {
		return tokentype;
	}
	
	public String getValue() {
		if (value == null) {
			return getTokenType().toString();
		}
		return value;
	}
	
	public String toString() {
		if (value == null) {
			return "(" + tokentype + ")";
		}
		else {
			return "(" + tokentype + ", " + value + ")"; 
		}
	}
		
}
