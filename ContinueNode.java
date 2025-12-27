
public class ContinueNode extends StatementNode{
	private TokenType token;
	
	public ContinueNode() {
		token = TokenType.CONTINUE;
	}
	
	@Override
	public String toString() {
		return token + "\n";
	}
}