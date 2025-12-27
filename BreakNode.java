
public class BreakNode extends StatementNode{
	private TokenType token;
	
	public BreakNode() {
		token = TokenType.BREAK;
	}
	
	@Override
	public String toString() {
		return token + "\n";
	}
}
