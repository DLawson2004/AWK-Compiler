import java.util.LinkedList;
import java.util.Optional;

public class TokenManager {
	private LinkedList <Token> tokenList;
	
	public TokenManager(LinkedList <Token> tokenList) {
		this.tokenList = tokenList;
	}
	
	public Optional <Token> Peek(int j) {
	//This method peek “j” tokens ahead and return the token if we aren’t past the end of the token list.
		
		if (MoreTokens() == false) {
			return Optional.empty();
		}
		
		if (j >= tokenList.size()) {
			return Optional.empty();
		}
		
		return Optional.of(tokenList.get(j));
	}
	
	public boolean MoreTokens() { //This method returns true if the token list is not empty
		if (tokenList.isEmpty()) {
			return false;
		}
		return true;
	}
	
	public void addHead(Token newHead) {	
		tokenList.add(0, newHead);	
	}
	
	public Optional <Token> MatchandRemove(TokenType t) {
	//This method checks to see if the head of the token list has the same token as the token within the parameter
		Token removedToken = new Token (t,0,0);
		String tString = "(" + t + ")";
		
		
		if (MoreTokens() == false) {
			return Optional.empty();
		}
		
		if (t.equals(TokenType.WORD) && tokenList.element().toString().substring(1, 5).equals("WORD")) {
		//Checks to see if the token type is word and if the head of the token list substring creates the string "WORD"
			removedToken = tokenList.remove();
			return Optional.of(removedToken);
		}
		
		else if (t.equals(TokenType.NUMBER) && tokenList.element().toString().substring(1, 7).equals("NUMBER")) {
		//Checks to see if the token type is word and if the head of the token list substring creates the string "NUMBER"
			removedToken = tokenList.remove();
			return Optional.of(removedToken);
		}
		
		else if (t.equals(TokenType.STRINGLITERALS) && tokenList.element().toString().substring(1, 15).equals("STRINGLITERALS")) {
		//Checks to see if the token type is string literal and if the head of the token list substring creates the string "STRINGLITERALS"
			removedToken = tokenList.remove();
			return Optional.of(removedToken);
		}
		
		else if (t.equals(TokenType.PATTERN) && tokenList.element().toString().substring(1, 8).equals("PATTERN")) {
		//Checks to see if the token type is pattern and if the head of the token list substring creates the string "PATTERN"
			removedToken = tokenList.remove();
			return Optional.of(removedToken);
		}
		
		else if ( tString.equals(tokenList.element().toString()) ) {
			removedToken = tokenList.remove();
			return Optional.of(removedToken);
		}
		
		else {
		return Optional.empty();
		}
	}

}
