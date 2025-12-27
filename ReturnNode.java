
public class ReturnNode extends StatementNode{
	private TokenType token;
	private Node parameter;
	
	public ReturnNode(Node parameter) {
		token = TokenType.RETURN;
		this.parameter = parameter;
	}
	
	public Node getParameter() {
		return parameter;
	}
	
	@Override
	public String toString() {
		return token + " (" + parameter + ")\n";
	}
}
